package com.shadowis.shoverlay.compat;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

/**
 * Опциональная совместимость с Ok Zoomer (id {@code ok_zoomer}).
 * <p>
 * Мод не ссылается на классы Ok Zoomer напрямую: наличие определяется через
 * {@link FabricLoader#isModLoaded(String)}, а состояние зума проверяется через кэшированную
 * рефлексию ({@code page.langeweile.ok_zoomer.zoom.Zoom#isZooming()}) в полной
 * {@code try-catch} обёртке. Если Ok Zoomer обновит внутренние классы или отсутствует,
 * интеграция просто отключается без исключений и падений.
 * <p>
 * Класс не нарушает лицензию Ok Zoomer: код Ok Zoomer не копируется и не линкуется.
 */
public final class OkZoomerCompat {
    public static final String MOD_ID = "ok_zoomer";
    public static final String MINIMUM_OKZOOMER_VERSION = "10.0.0-beta.11";

    /** Внутренний класс Ok Zoomer с состоянием зума; имя хранится строкой, без жёсткой ссылки. */
    private static final String ZOOM_CLASS = "page.langeweile.ok_zoomer.zoom.Zoom";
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
                Class<?> clazz = Class.forName(ZOOM_CLASS, false, OkZoomerCompat.class.getClassLoader());
                zoomClass = clazz;

                try {
                    Method method = clazz.getDeclaredMethod(ZOOMING_METHOD);
                    if (Modifier.isStatic(method.getModifiers()) && method.getParameterCount() == 0) {
                        method.setAccessible(true);
                        zoomingMethod = method;
                    }
                } catch (Throwable ignored) {
                    // Метод мог быть переименован в новой версии — пробуем поле ниже.
                }

                if (zoomingMethod == null) {
                    try {
                        Field field = clazz.getDeclaredField(ZOOMING_FIELD);
                        if (Modifier.isStatic(field.getModifiers())) {
                            field.setAccessible(true);
                            zoomingField = field;
                        }
                    } catch (Throwable ignored) {
                        // Ни метода, ни поля нет — скрытие HUD при зуме безопасно отключается.
                    }
                }
            } catch (Throwable ignored) {
                // Ok Zoomer отсутствует или внутренний класс переименован.
            } finally {
                reflectionProbed = true;
            }
        }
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
