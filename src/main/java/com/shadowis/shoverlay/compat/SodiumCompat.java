package com.shadowis.shoverlay.compat;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;

import java.util.Optional;

/**
 * Опциональная совместимость с Sodium (id {@code sodium}).
 * <p>
 * ShOverlay рисует счётчик FPS через Fabric API ({@code HudElementRegistry}) и не использует
 * внутренние классы рендера Minecraft/Sodium, поэтому одинаково работает и с Sodium, и без него.
 * Класс не ссылается на классы Sodium напрямую — Sodium не обязателен для запуска.
 * Настройки на экране Sodium подключает отдельный класс {@link SodiumConfigIntegration}.
 */
public final class SodiumCompat {
    public static final String MOD_ID = "sodium";

    private SodiumCompat() {
    }

    /** Установлен ли Sodium в данный момент. */
    public static boolean isLoaded() {
        return FabricLoader.getInstance().isModLoaded(MOD_ID);
    }

    /** Версия установленного Sodium (пусто, если Sodium нет). */
    public static Optional<String> version() {
        return FabricLoader.getInstance()
                .getModContainer(MOD_ID)
                .map(container -> container.getMetadata().getVersion().getFriendlyString());
    }

    /** Пишет в лог, обнаружен ли Sodium. Без Sodium ничего не пишет. */
    public static void logStatus(Logger logger) {
        version().ifPresent(version -> logger.info(
                "Sodium {} detected: FPS HUD stays compatible; ShOverlay settings are registered via Sodium's config API.",
                version));
    }
}
