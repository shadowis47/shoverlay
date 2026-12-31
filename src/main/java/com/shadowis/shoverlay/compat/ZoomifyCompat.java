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
 * Опциональная совместимость с Zoomify (id {@code zoomify}).
 * <p>
 * Мод не ссылается на классы Zoomify напрямую: наличие определяется через
 * {@link FabricLoader#isModLoaded(String)}, а состояние зума проверяется через кэшированную
 * рефлексию ({@code dev.isxander.zoomify.Zoomify}: Kotlin-объект {@code INSTANCE} с методами
 * {@code getZooming()}/{@code getSecondaryZooming()} и резервными полями
 * {@code zooming}/{@code secondaryZooming}). Если Zoomify сменит пакет или внутренние классы,
 * выполняется безопасный fallback-поиск класса {@code Zoomify} в файлах мода с последующим
 * кэшированием результата. При отсутствии мода или API интеграция просто отключается без
 * исключений и падений.
 * <p>
 * Класс не нарушает LGPL-3.0 лицензию Zoomify: код Zoomify не копируется и не линкуется.
 */
public final class ZoomifyCompat {
    public static final String MOD_ID = "zoomify";
    public static final String MINIMUM_ZOOMIFY_VERSION = "2.15.2";

    /** Класс Zoomify; имена хранятся строками, без жёстких ссылок. */
    static final List<String> ZOOMIFY_CLASS_CANDIDATES = List.of(
            "dev.isxander.zoomify.Zoomify"
    );
    private static final String ZOOMIFY_CLASS_SIMPLE_NAME = "Zoomify.class";
    private static final String INSTANCE_FIELD = "INSTANCE";
    private static final String PRIMARY_METHOD = "getZooming";
    private static final String SECONDARY_METHOD = "getSecondaryZooming";
    private static final String PRIMARY_FIELD = "zooming";
    private static final String SECONDARY_FIELD = "secondaryZooming";

    private static final Object REFLECTION_LOCK = new Object();
    private static volatile boolean reflectionProbed;
    private static volatile boolean reflectionErrorLogged;
    private static volatile Binding binding;
    private static volatile Logger logger;

    /** Кэш найденных элементов доступа Zoomify (без жёстких ссылок на классы мода). */
    record Binding(Field instanceField, Method primaryMethod, Method secondaryMethod,
                   Field primaryField, Field secondaryField) {
    }

    private ZoomifyCompat() {
    }

    /** Установлен ли Zoomify в данный момент. */
    public static boolean isLoaded() {
        return FabricLoader.getInstance().isModLoaded(MOD_ID);
    }

    /** Версия установленного Zoomify (пусто, если Zoomify нет). */
    public static Optional<String> version() {
        return FabricLoader.getInstance()
                .getModContainer(MOD_ID)
                .map(container -> container.getMetadata().getVersion().getFriendlyString());
    }

    /**
     * Решает, нужно ли скрыть весь HUD ShOverlay на время зума Zoomify.
     * Чистая функция без зависимостей от Minecraft/Fabric.
     */
    public static boolean shouldHideHud(boolean hideHudOnZoomEnabled, boolean zoomifyZooming) {
        return hideHudOnZoomEnabled && zoomifyZooming;
    }

    /** Скрывать ли HUD сейчас с учётом настройки и активного зума Zoomify. */
    public static boolean isHudHidden(boolean hideHudOnZoomEnabled) {
        return shouldHideHud(hideHudOnZoomEnabled, isZooming());
    }

    /**
     * Кэширует класс и элементы доступа Zoomify один раз за запуск.
     * Любые ошибки поиска/доступа подавляются, чтобы мод работал без Zoomify и после его обновлений.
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
                ClassLoader loader = ZoomifyCompat.class.getClassLoader();
                Binding found = null;
                for (String candidate : ZOOMIFY_CLASS_CANDIDATES) {
                    found = probeBinding(loader, candidate);
                    if (found != null) {
                        break;
                    }
                }
                if (found == null) {
                    for (String candidate : discoverZoomifyClassNames()) {
                        found = probeBinding(loader, candidate);
                        if (found != null) {
                            break;
                        }
                    }
                }
                binding = found;
            } catch (Throwable ignored) {
                // Zoomify отсутствует или внутренний класс переименован.
            } finally {
                reflectionProbed = true;
            }
        }
    }

    /**
     * Пробует загрузить конкретный класс Zoomify и найти {@code getZooming()}/{@code getSecondaryZooming()}
     * или резервные поля {@code zooming}/{@code secondaryZooming}. Возвращает {@code null}, если API нет.
     */
    static Binding probeBinding(ClassLoader loader, String className) {
        try {
            Class<?> clazz = Class.forName(className, false, loader);
            Field instanceField = null;
            try {
                Field candidate = clazz.getDeclaredField(INSTANCE_FIELD);
                if (Modifier.isStatic(candidate.getModifiers())) {
                    candidate.setAccessible(true);
                    instanceField = candidate;
                }
            } catch (Throwable ignored) {
                // Не Kotlin object или другое имя — поля-состояния могут быть статическими.
            }

            Method primaryMethod = findBooleanMethod(clazz, PRIMARY_METHOD, instanceField);
            Method secondaryMethod = findBooleanMethod(clazz, SECONDARY_METHOD, instanceField);
            Field primaryField = findBooleanField(clazz, PRIMARY_FIELD, instanceField);
            Field secondaryField = findBooleanField(clazz, SECONDARY_FIELD, instanceField);

            if (primaryMethod == null && secondaryMethod == null
                    && primaryField == null && secondaryField == null) {
                return null;
            }
            return new Binding(instanceField, primaryMethod, secondaryMethod, primaryField, secondaryField);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Method findBooleanMethod(Class<?> clazz, String name, Field instanceField) {
        try {
            Method candidate = clazz.getDeclaredMethod(name);
            if (candidate.getParameterCount() != 0) {
                return null;
            }
            Class<?> returnType = candidate.getReturnType();
            if (returnType != boolean.class && returnType != Boolean.class) {
                return null;
            }
            if (!Modifier.isStatic(candidate.getModifiers()) && instanceField == null) {
                return null;
            }
            candidate.setAccessible(true);
            return candidate;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Field findBooleanField(Class<?> clazz, String name, Field instanceField) {
        try {
            Field candidate = clazz.getDeclaredField(name);
            Class<?> type = candidate.getType();
            if (type != boolean.class && type != Boolean.class) {
                return null;
            }
            if (!Modifier.isStatic(candidate.getModifiers()) && instanceField == null) {
                return null;
            }
            candidate.setAccessible(true);
            return candidate;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Безопасный fallback: ищет класс {@code Zoomify.class} в файлах мода {@code zoomify}
     * независимо от пакета. Все ошибки подавляются.
     */
    static List<String> discoverZoomifyClassNames() {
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
                            collectZoomifyClassNamesFromJar(jar, names);
                        }
                    } else if (Files.isDirectory(root)) {
                        try (Stream<Path> stream = Files.walk(root)) {
                            stream.filter(path -> path.getFileName().toString().equals(ZOOMIFY_CLASS_SIMPLE_NAME))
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

    private static void collectZoomifyClassNamesFromJar(JarFile jar, List<String> names) {
        Enumeration<JarEntry> entries = jar.entries();
        while (entries.hasMoreElements()) {
            String entryName = entries.nextElement().getName();
            if (entryName.equals(ZOOMIFY_CLASS_SIMPLE_NAME) || entryName.endsWith("/" + ZOOMIFY_CLASS_SIMPLE_NAME)) {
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

    /** Удалось ли найти безопасный API Zoomify для проверки состояния зума. */
    public static boolean isZoomApiAvailable() {
        prepareReflection();
        return binding != null;
    }

    /**
     * Активен ли сейчас зум Zoomify (основной или вторичный).
     * Все ошибки рефлексии перехватываются; при сбое возвращается {@code false}.
     */
    public static boolean isZooming() {
        prepareReflection();
        Binding current = binding;
        if (current == null) {
            return false;
        }
        try {
            return readZoomingState(current);
        } catch (Throwable throwable) {
            disableReflectionAfterError(throwable);
            return false;
        }
    }

    /** Чистая проверка состояния зума по найденному binding (ошибки возвращают {@code false}). */
    static boolean readZooming(Binding binding) {
        if (binding == null) {
            return false;
        }
        try {
            return readZoomingState(binding);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean readZoomingState(Binding binding) throws Exception {
        Object instance = binding.instanceField() != null ? binding.instanceField().get(null) : null;
        return readBoolean(binding.primaryMethod(), binding.primaryField(), instance)
                || readBoolean(binding.secondaryMethod(), binding.secondaryField(), instance);
    }

    private static boolean readBoolean(Method method, Field field, Object instance) throws Exception {
        if (method != null) {
            if (Modifier.isStatic(method.getModifiers())) {
                return Boolean.TRUE.equals(method.invoke(null));
            }
            return instance != null && Boolean.TRUE.equals(method.invoke(instance));
        }
        if (field != null) {
            if (Modifier.isStatic(field.getModifiers())) {
                return Boolean.TRUE.equals(field.get(null));
            }
            return instance != null && Boolean.TRUE.equals(field.get(instance));
        }
        return false;
    }

    private static void disableReflectionAfterError(Throwable throwable) {
        synchronized (REFLECTION_LOCK) {
            binding = null;
            if (!reflectionErrorLogged) {
                reflectionErrorLogged = true;
                Logger activeLogger = logger;
                if (activeLogger != null) {
                    activeLogger.warn("Zoomify zoom detection failed and was disabled: {}", throwable.toString());
                }
            }
        }
    }

    /**
     * Пишет в лог обнаруженную версию Zoomify и заранее готовит рефлексию.
     * Без этого мода ничего не пишет и не падает.
     */
    public static void logStatus(Logger logger) {
        ZoomifyCompat.logger = logger;
        prepareReflection();

        version().ifPresent(version -> {
            String support = ZakoOptCompat.satisfiesMinimumVersion(version, MINIMUM_ZOOMIFY_VERSION)
                    ? "supported (" + MINIMUM_ZOOMIFY_VERSION + "+)"
                    : "older than " + MINIMUM_ZOOMIFY_VERSION + ", integration stays optional";
            String zoom = isZoomApiAvailable()
                    ? "zoom HUD hiding ready"
                    : "zoom API not found, HUD hiding disabled";
            logger.info("Zoomify {} detected: {}; {}.", version, support, zoom);
        });
    }
}
