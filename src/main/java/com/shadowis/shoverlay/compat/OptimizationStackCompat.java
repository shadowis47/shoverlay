package com.shadowis.shoverlay.compat;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;

import java.util.List;
import java.util.Optional;

/**
 * Список проверенного стека оптимизаций и опциональных интеграций.
 * Наличие модов определяется только через {@link FabricLoader}; прямых ссылок на их классы нет,
 * поэтому отсутствие, удаление или обновление любого мода не ломает ShOverlay.
 */
public final class OptimizationStackCompat {
    public record Integration(String displayName, String modId, String minimumVersion) {
    }

    public static final List<Integration> INTEGRATIONS = List.of(
            new Integration("Sodium", "sodium", "0.8.15"),
            new Integration("Lithium", "lithium", "0.21.4"),
            new Integration("FerriteCore", "ferritecore", "8.2.0"),
            new Integration("EntityCulling", "entityculling", "1.12.3"),
            new Integration("ZakoOpt", "zakoopt", "2.1.12"),
            new Integration("ImmediatelyFast", "immediatelyfast", "1.14.5"),
            new Integration("Mod Menu", "modmenu", "17.1.0"),
            new Integration("Placeholder API", "placeholder-api", "2.8.2"),
            new Integration("Ok Zoomer", "ok_zoomer", "16.0.0"),
            new Integration("Zoomify", "zoomify", "2.15.2"),
            new Integration("AppleSkin", "appleskin", "3.0.8"),
            new Integration("Iris Shaders", "iris", "1.10.8"),
            new Integration("Xaero's Minimap", "xaerominimap", "26.6.2"),
            new Integration("Resourcify", "resourcify", "*"),
            new Integration("Just Enough Items", "jei", "27.55.0.122"),
            new Integration("MezzConfig", "mezzconfig", "*"),
            new Integration("Fabric Language Kotlin", "fabric-language-kotlin", "*")
    );

    private OptimizationStackCompat() {
    }

    /** Версия установленного мода по его id (пусто, если мод не установлен). */
    public static Optional<String> version(String modId) {
        return FabricLoader.getInstance()
                .getModContainer(modId)
                .map(container -> container.getMetadata().getVersion().getFriendlyString());
    }

    /** Пишет в лог обнаруженные моды стека; отсутствующие моды просто пропускаются. */
    public static void logStatus(Logger logger) {
        for (Integration integration : INTEGRATIONS) {
            version(integration.modId()).ifPresent(version -> {
                if ("*".equals(integration.minimumVersion())) {
                    logger.info("{} {} detected: compatible (any version).",
                            integration.displayName(), version);
                    return;
                }
                boolean tested = ZakoOptCompat.satisfiesMinimumVersion(version, integration.minimumVersion());
                logger.info("{} {} detected: {} (tested {}+).",
                        integration.displayName(),
                        version,
                        tested ? "compatible" : "older than tested minimum",
                        integration.minimumVersion());
            });
        }
    }
}
