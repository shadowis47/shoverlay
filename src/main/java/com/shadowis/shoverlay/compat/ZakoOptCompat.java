package com.shadowis.shoverlay.compat;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Опциональная совместимость с ZakoOpt (id {@code zakoopt}) и ImmediatelyFast (id {@code immediatelyfast}).
 * <p>
 * Мод не ссылается на классы ZakoOpt/ImmediatelyFast напрямую: наличие определяется через
 * {@link FabricLoader#isModLoaded(String)}, а активность встроенного оверлея мониторинга ZakoOpt (F6)
 * проверяется через кэшированную рефлексию ({@code zako.opt.bench.MonitorScreen}) в полной
 * {@code try-catch} обёртке. Если ZakoOpt обновит внутренние классы или отсутствует, интеграция
 * просто отключается без исключений и падений.
 * <p>
 * Класс не нарушает LGPL-3.0 лицензию ZakoOpt: код ZakoOpt не копируется и не линкуется.
 */
public final class ZakoOptCompat {
    public static final String MOD_ID = "zakoopt";
    public static final String IMMEDIATELYFAST_MOD_ID = "immediatelyfast";

    public static final String MINIMUM_ZAKOOPT_VERSION = "2.1.12";
    public static final String MINIMUM_IMMEDIATELYFAST_VERSION = "1.14.5";

    /** Внутренний класс ZakoOpt с панелью мониторинга (F6); имя хранится строкой, без жёсткой ссылки. */
    private static final String MONITOR_SCREEN_CLASS = "zako.opt.bench.MonitorScreen";
    private static final String MONITOR_SHOWN_METHOD = "shown";
    private static final String MONITOR_SHOWN_FIELD = "shown";

    private static final Object REFLECTION_LOCK = new Object();
    private static volatile boolean reflectionProbed;
    private static volatile boolean reflectionErrorLogged;
    private static volatile Class<?> monitorScreenClass;
    private static volatile Method monitorShownMethod;
    private static volatile Field monitorShownField;
    private static volatile Logger logger;

    private ZakoOptCompat() {
    }

    /** Установлен ли ZakoOpt в данный момент. */
    public static boolean isLoaded() {
        return FabricLoader.getInstance().isModLoaded(MOD_ID);
    }

    /** Версия установленного ZakoOpt (пусто, если ZakoOpt нет). */
    public static Optional<String> version() {
        return FabricLoader.getInstance()
                .getModContainer(MOD_ID)
                .map(container -> container.getMetadata().getVersion().getFriendlyString());
    }

    /** Установлен ли ImmediatelyFast в данный момент. */
    public static boolean isImmediatelyFastLoaded() {
        return FabricLoader.getInstance().isModLoaded(IMMEDIATELYFAST_MOD_ID);
    }

    /** Версия установленного ImmediatelyFast (пусто, если его нет). */
    public static Optional<String> immediatelyFastVersion() {
        return FabricLoader.getInstance()
                .getModContainer(IMMEDIATELYFAST_MOD_ID)
                .map(container -> container.getMetadata().getVersion().getFriendlyString());
    }

    /**
     * Решает, нужно ли временно скрыть FPS-счётчик ShOverlay.
     * Чистая функция без зависимостей от Minecraft/Fabric.
     */
    public static boolean shouldHideFps(boolean autoHideEnabled, boolean zakoOptOverlayActive) {
        return autoHideEnabled && zakoOptOverlayActive;
    }

    /**
     * Решает, рисовать ли FPS-счётчик ShOverlay с учётом его включения и авто-скрытия.
     * Чистая функция без зависимостей от Minecraft/Fabric.
     */
    public static boolean shouldRenderFps(boolean fpsEnabled, boolean autoHideEnabled, boolean zakoOptOverlayActive) {
        return fpsEnabled && !shouldHideFps(autoHideEnabled, zakoOptOverlayActive);
    }

    /**
     * Сравнивает версии по числовым компонентам (суффиксы вроде {@code +1.21.11} игнорируются
     * после сравнения значимых частей). Нужна для проверки минимальных версий интеграций.
     */
    public static boolean satisfiesMinimumVersion(String detectedVersion, String minimumVersion) {
        int[] detected = parseVersion(detectedVersion);
        int[] minimum = parseVersion(minimumVersion);
        if (detected == null || minimum == null) {
            return false;
        }
        int length = Math.max(detected.length, minimum.length);
        for (int i = 0; i < length; i++) {
            int left = i < detected.length ? detected[i] : 0;
            int right = i < minimum.length ? minimum[i] : 0;
            if (left != right) {
                return left > right;
            }
        }
        return true;
    }

    private static int[] parseVersion(String version) {
        if (version == null || version.isBlank()) {
            return null;
        }
        List<Integer> parts = new ArrayList<>();
        int current = 0;
        boolean inNumber = false;
        for (int i = 0; i < version.length(); i++) {
            char c = version.charAt(i);
            if (Character.isDigit(c)) {
                current = current * 10 + (c - '0');
                inNumber = true;
            } else if (inNumber) {
                parts.add(current);
                current = 0;
                inNumber = false;
            }
        }
        if (inNumber) {
            parts.add(current);
        }
        if (parts.isEmpty()) {
            return null;
        }
        int[] result = new int[parts.size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = parts.get(i);
        }
        return result;
    }

    /**
     * Кэширует класс, метод и поле ZakoOpt один раз за запуск.
     * Любые ошибки поиска/доступа подавляются, чтобы мод работал без ZakoOpt и после его обновлений.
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
                Class<?> clazz = Class.forName(MONITOR_SCREEN_CLASS, false, ZakoOptCompat.class.getClassLoader());
                monitorScreenClass = clazz;

                try {
                    Method method = clazz.getDeclaredMethod(MONITOR_SHOWN_METHOD);
                    if (Modifier.isStatic(method.getModifiers()) && method.getParameterCount() == 0) {
                        method.setAccessible(true);
                        monitorShownMethod = method;
                    }
                } catch (Throwable ignored) {
                    // Метод мог быть переименован в новой версии — пробуем поле ниже.
                }

                if (monitorShownMethod == null) {
                    try {
                        Field field = clazz.getDeclaredField(MONITOR_SHOWN_FIELD);
                        if (Modifier.isStatic(field.getModifiers())) {
                            field.setAccessible(true);
                            monitorShownField = field;
                        }
                    } catch (Throwable ignored) {
                        // Ни метода, ни поля нет — авто-скрытие безопасно отключается.
                    }
                }
            } catch (Throwable ignored) {
                // ZakoOpt отсутствует или внутренний класс переименован.
            } finally {
                reflectionProbed = true;
            }
        }
    }

    /** Удалось ли найти безопасный API ZakoOpt для проверки оверлея F6. */
    public static boolean isMonitorOverlayApiAvailable() {
        prepareReflection();
        return monitorScreenClass != null && (monitorShownMethod != null || monitorShownField != null);
    }

    /**
     * Активен ли сейчас встроенный оверлей мониторинга ZakoOpt (включается клавишей F6).
     * Все ошибки рефлексии перехватываются; при сбое возвращается {@code false}.
     */
    public static boolean isMonitorOverlayActive() {
        prepareReflection();
        try {
            Method method = monitorShownMethod;
            if (method != null) {
                return method.invoke(null) != null;
            }
            Field field = monitorShownField;
            if (field != null) {
                return field.get(null) != null;
            }
        } catch (Throwable throwable) {
            disableReflectionAfterError(throwable);
        }
        return false;
    }

    private static void disableReflectionAfterError(Throwable throwable) {
        synchronized (REFLECTION_LOCK) {
            monitorScreenClass = null;
            monitorShownMethod = null;
            monitorShownField = null;
            if (!reflectionErrorLogged) {
                reflectionErrorLogged = true;
                Logger activeLogger = logger;
                if (activeLogger != null) {
                    activeLogger.warn("ZakoOpt overlay detection failed and was disabled: {}", throwable.toString());
                }
            }
        }
    }

    /**
     * Пишет в лог обнаруженные версии ZakoOpt и ImmediatelyFast и заранее готовит рефлексию.
     * Без этих модов ничего не пишет и не падает.
     */
    public static void logStatus(Logger logger) {
        ZakoOptCompat.logger = logger;
        prepareReflection();

        version().ifPresent(version -> {
            String support = satisfiesMinimumVersion(version, MINIMUM_ZAKOOPT_VERSION)
                    ? "supported (" + MINIMUM_ZAKOOPT_VERSION + "+)"
                    : "older than " + MINIMUM_ZAKOOPT_VERSION + ", integration stays optional";
            String overlay = isMonitorOverlayApiAvailable()
                    ? "F6 monitoring overlay auto-hide ready"
                    : "monitoring overlay API not found, auto-hide disabled";
            logger.info("ZakoOpt {} detected: HUD cache compatible; {}; {}.",
                    version, support, overlay);
        });

        immediatelyFastVersion().ifPresent(version -> logger.info(
                "ImmediatelyFast {} detected: HUD text and icon batching compatibility enabled (1.14.5+).",
                version));
    }
}
