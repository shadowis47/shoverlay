package com.shadowis.shoverlay.compat;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Optional;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Stream;

/**
 * Опциональная совместимость с Ok Zoomer (id {@code ok_zoomer}).
 * <p>
 * Мод не ссылается на классы Ok Zoomer напрямую: наличие определяется через
 * {@link FabricLoader#isModLoaded(String)}, а состояние зума проверяется через кэшированную
 * рефлексию ({@code page.langeweile.ok_zoomer.zoom.Zoom#isZooming()}) в полной
 * {@code try-catch} обёртке. Если Ok Zoomer сменит пакет или внутренние классы (ветки 10.x и 16.x
 * поддерживаются одновременно), выполняется безопасный fallback-поиск класса {@code Zoom}
 * в файлах мода с последующим кэшированием результата. При отсутствии мода или API интеграция
 * просто отключается без исключений и падений.
 * <p>
 * Класс не нарушает лицензию Ok Zoomer: код Ok Zoomer не копируется и не линкуется.
 */
public final class OkZoomerCompat {
    public static final String MOD_ID = "ok_zoomer";
    public static final String MINIMUM_OKZOOMER_VERSION = "16.0.0";

    /** Внутренний класс Ok Zoomer с состоянием зума; имена хранятся строками, без жёстких ссылок. */
    static final List<String> ZOOM_CLASS_CANDIDATES = List.of(
            "page.langeweile.ok_zoomer.zoom.Zoom",
            "net.isxander.okzoomer.zoom.Zoom"
    );
    private static final String ZOOM_CLASS_SIMPLE_NAME = "Zoom.class";
    private static final String ZOOMING_METHOD = "isZooming";
    private static final String ZOOMING_FIELD = "zooming";

    private static final Object REFLECTION_LOCK = new Object();
    private static volatile boolean reflectionProbed;
    private static volatile boolean reflectionErrorLogged;
    private static volatile Class<?> zoomClass;
    private static volatile Method zoomingMethod;
    private static volatile Field zoomingField;
    private static volatile Logger logger;

    private OkZoomerCompat() {
    }

    /** Установлен ли Ok Zoomer в данный момент. */
    public static boolean isLoaded() {
        return FabricLoader.getInstance().isModLoaded(MOD_ID);
    }

    /** Версия установленного Ok Zoomer (пусто, если Ok Zoomer нет). */
    public static Optional<String> version() {
        return FabricLoader.getInstance()
                .getModContainer(MOD_ID)
                .map(container -> container.getMetadata().getVersion().getFriendlyString());
    }

    /**
     * Решает, нужно ли скрыть весь HUD ShOverlay на время зума Ok Zoomer.
     * Чистая функция без зависимостей от Minecraft/Fabric.
     */
    public static boolean shouldHideHud(boolean hideHudOnZoomEnabled, boolean okZoomerZooming) {
        return hideHudOnZoomEnabled && okZoomerZooming;
    }

    /** Скрывать ли HUD сейчас с учётом настройки и активного зума Ok Zoomer. */
    public static boolean isHudHidden(boolean hideHudOnZoomEnabled) {
        return hideHudOnZoomEnabled && shouldHideHud(true, isZooming());
    }

    /**
     * Кэширует класс, метод и поле Ok Zoomer один раз за запуск.
     * Любые ошибки поиска/доступа подавляются, чтобы мод работал без Ok Zoomer и после его обновлений.
     */
    public static void prepareReflection() {
        if (reflectionProbed) {
            return;
        }
        synchronized (REFLECTION_LOCK) {
            if (reflectionProbed) {
                return;
            }
            try {
                ClassLoader loader = OkZoomerCompat.class.getClassLoader();
                boolean bound = false;
                for (String candidate : ZOOM_CLASS_CANDIDATES) {
                    if (tryBindZoomClass(loader, candidate)) {
                        bound = true;
                        break;
                    }
                }
                if (!bound) {
                    for (String candidate : discoverZoomClassNames()) {
                        if (tryBindZoomClass(loader, candidate)) {
                            break;
                        }
                    }
                }
            } catch (Throwable ignored) {
                // Ok Zoomer отсутствует или внутренний класс переименован.
            } finally {
                reflectionProbed = true;
            }
        }
    }

    /**
     * Пробует загрузить конкретный класс Ok Zoomer и найти статический метод {@code isZooming()}
     * или резервное поле {@code zooming}. Возвращает {@code true}, если API найден.
     */
    private static boolean tryBindZoomClass(ClassLoader loader, String className) {
        try {
            Class<?> clazz = Class.forName(className, false, loader);
            Method method = null;
            Field field = null;

            try {
                Method candidate = clazz.getDeclaredMethod(ZOOMING_METHOD);
                if (Modifier.isStatic(candidate.getModifiers()) && candidate.getParameterCount() == 0) {
                    candidate.setAccessible(true);
                    method = candidate;
                }
            } catch (Throwable ignored) {
                // Метод мог быть переименован в новой версии — пробуем поле ниже.
            }

            if (method == null) {
                try {
                    Field candidate = clazz.getDeclaredField(ZOOMING_FIELD);
                    if (Modifier.isStatic(candidate.getModifiers())) {
                        candidate.setAccessible(true);
                        field = candidate;
                    }
                } catch (Throwable ignored) {
                    // Ни метода, ни поля нет — этот кандидат не подходит.
                }
            }

            if (method == null && field == null) {
                return false;
            }
            zoomClass = clazz;
            zoomingMethod = method;
            zoomingField = field;
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Безопасный fallback: ищет класс {@code Zoom.class} в файлах мода {@code ok_zoomer}
     * независимо от пакета (например, если пакет изменился в ветке 16.x). Все ошибки подавляются.
     */
    static List<String> discoverZoomClassNames() {
        List<String> names = new ArrayList<>();
        try {
            var container = FabricLoader.getInstance().getModContainer(MOD_ID).orElse(null);
            if (container == null) {
                return names;
            }
            for (Path root : container.getRootPaths()) {
                try {
                    if (Files.isRegularFile(root)) {
                        try (JarFile jar = new JarFile(root.toFile())) {
                            collectZoomClassNamesFromJar(jar, names);
                        }
                    } else if (Files.isDirectory(root)) {
                        try (Stream<Path> stream = Files.walk(root)) {
                            stream.filter(path -> path.getFileName().toString().equals(ZOOM_CLASS_SIMPLE_NAME))
                                    .forEach(path -> names.add(toClassName(root.relativize(path).toString())));
                        }
                    }
                } catch (Throwable ignored) {
                    // Повреждённый/недоступный путь мода пропускаем.
                }
            }
        } catch (Throwable ignored) {
            // Fabric Loader или контейнер мода недоступен (например, в изолированном тесте).
        }
        return names;
    }

    private static void collectZoomClassNamesFromJar(JarFile jar, List<String> names) {
        Enumeration<JarEntry> entries = jar.entries();
        while (entries.hasMoreElements()) {
            String entryName = entries.nextElement().getName();
            if (entryName.equals(ZOOM_CLASS_SIMPLE_NAME) || entryName.endsWith("/" + ZOOM_CLASS_SIMPLE_NAME)) {
                names.add(toClassName(entryName));
            }
        }
    }

    private static String toClassName(String path) {
        String normalized = path.replace('/', '.').replace('\\', '.');
        return normalized.endsWith(".class")
                ? normalized.substring(0, normalized.length() - ".class".length())
                : normalized;
    }

    /**
     * Чистая проверка fallback-поиска класса: перебирает имена кандидатов через переданный
     * загрузчик классов и возвращает первый класс, у которого есть {@code isZooming}/{@code zooming}.
     */
    static Class<?> findFallbackZoomClass(ClassLoader loader, List<String> candidates) {
        for (String candidate : candidates) {
            try {
                Class<?> clazz = Class.forName(candidate, false, loader);
                boolean hasMethod = false;
                try {
                    Method method = clazz.getDeclaredMethod(ZOOMING_METHOD);
                    hasMethod = Modifier.isStatic(method.getModifiers()) && method.getParameterCount() == 0;
                } catch (Throwable ignored) {
                }
                boolean hasField = false;
                try {
                    Field field = clazz.getDeclaredField(ZOOMING_FIELD);
                    hasField = Modifier.isStatic(field.getModifiers());
                } catch (Throwable ignored) {
                }
                if (hasMethod || hasField) {
                    return clazz;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    /** Удалось ли найти безопасный API Ok Zoomer для проверки состояния зума. */
    public static boolean isZoomApiAvailable() {
        prepareReflection();
        return zoomClass != null && (zoomingMethod != null || zoomingField != null);
    }

    /**
     * Активен ли сейчас зум Ok Zoomer.
     * Все ошибки рефлексии перехватываются; при сбое возвращается {@code false}.
     */
    public static boolean isZooming() {
        prepareReflection();
        try {
            Method method = zoomingMethod;
            if (method != null) {
                return Boolean.TRUE.equals(method.invoke(null));
            }
            Field field = zoomingField;
            if (field != null) {
                return Boolean.TRUE.equals(field.get(null));
            }
        } catch (Throwable throwable) {
            disableReflectionAfterError(throwable);
        }
        return false;
    }

    private static void disableReflectionAfterError(Throwable throwable) {
        synchronized (REFLECTION_LOCK) {
            zoomClass = null;
            zoomingMethod = null;
            zoomingField = null;
            if (!reflectionErrorLogged) {
                reflectionErrorLogged = true;
                Logger activeLogger = logger;
                if (activeLogger != null) {
                    activeLogger.warn("Ok Zoomer zoom detection failed and was disabled: {}", throwable.toString());
                }
            }
        }
    }

    /**
     * Пишет в лог обнаруженную версию Ok Zoomer и заранее готовит рефлексию.
     * Без этого мода ничего не пишет и не падает.
     */
    public static void logStatus(Logger logger) {
        OkZoomerCompat.logger = logger;
        prepareReflection();

        version().ifPresent(version -> {
            String support = ZakoOptCompat.satisfiesMinimumVersion(version, MINIMUM_OKZOOMER_VERSION)
                    ? "supported (" + MINIMUM_OKZOOMER_VERSION + "+)"
                    : "older than " + MINIMUM_OKZOOMER_VERSION + ", integration stays optional";
            String zoom = isZoomApiAvailable()
                    ? "zoom HUD hiding ready"
                    : "zoom API not found, HUD hiding disabled";
            logger.info("Ok Zoomer {} detected: {}; {}.", version, support, zoom);
        });
    }
}
