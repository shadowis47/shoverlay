package com.shadowis.shoverlay.compat;

import com.shadowis.shoverlay.ShOverlay;
import com.shadowis.shoverlay.ShOverlayXaeroProfile;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

/**
 * Опциональная интеграция с Xaero's Minimap (id {@code xaerominimap}):
 * по явному нажатию кнопки в настройках ShOverlay раскладывает встроенный пресет
 * {@code shadowis} в {@code config/xaero/minimap/profiles/} и переключает активный профиль
 * на {@code shadowis} в {@code client.cfg}. Автоматически при запуске ничего не меняет.
 * <p>
 * Прямых ссылок на классы Xaero's Minimap нет — только файлы конфигурации, поэтому
 * отсутствие или обновление мода не ломает ShOverlay.
 */
public final class XaeroMinimapCompat {
    public static final String MOD_ID = "xaerominimap";

    private static final String RESOURCE_ROOT = "/assets/shoverlay/xaero/";

    private record PresetFile(String resource, String relativeTarget) {
    }

    private static final List<PresetFile> PRESET_FILES = List.of(
            new PresetFile(RESOURCE_ROOT + "shadowis.cfg", "profiles/shadowis.cfg"),
            new PresetFile(RESOURCE_ROOT + "entity_radar_categories/shadowis.cfg.json",
                    "profiles/entity_radar_categories/shadowis.cfg.json"),
            new PresetFile(RESOURCE_ROOT + "info_display_config/shadowis.cfg.txt",
                    "profiles/info_display_config/shadowis.cfg.txt")
    );

    private XaeroMinimapCompat() {
    }

    public static boolean isInstalled() {
        return FabricLoader.getInstance().isModLoaded(MOD_ID);
    }

    public static Optional<String> version() {
        return FabricLoader.getInstance()
                .getModContainer(MOD_ID)
                .map(container -> container.getMetadata().getVersion().getFriendlyString());
    }

    /**
     * Применяет встроенный пресет Xaero's Minimap: копирует файлы профиля (существующие
     * файлы предварительно сохраняются в резервную копию {@code *.shoverlay-backup-<время>})
     * и выставляет {@code current_profile = shadowis} в {@code client.cfg}.
     *
     * @return {@code true}, если все файлы успешно записаны
     */
    public static boolean applyPreset() {
        Path minimapDir = FabricLoader.getInstance().getConfigDir().resolve("xaero").resolve("minimap");
        long timestamp = System.currentTimeMillis();
        try {
            for (PresetFile file : PRESET_FILES) {
                Path target = minimapDir.resolve(file.relativeTarget());
                copyBundledFile(file.resource(), target, timestamp);
            }
            Path clientCfg = minimapDir.resolve("client.cfg");
            String existing = Files.exists(clientCfg)
                    ? Files.readString(clientCfg, StandardCharsets.UTF_8)
                    : "";
            String updated = ShOverlayXaeroProfile.withCurrentProfile(existing, ShOverlayXaeroProfile.PROFILE_NAME);
            writeAtomically(clientCfg, updated);
            ShOverlay.LOGGER.info("Applied bundled Xaero's Minimap preset '{}' in {}",
                    ShOverlayXaeroProfile.PROFILE_NAME, minimapDir);
            return true;
        } catch (IOException | RuntimeException e) {
            ShOverlay.LOGGER.warn("Failed to apply bundled Xaero's Minimap preset in {}", minimapDir, e);
            return false;
        }
    }

    private static void copyBundledFile(String resource, Path target, long timestamp) throws IOException {
        try (InputStream stream = XaeroMinimapCompat.class.getResourceAsStream(resource)) {
            if (stream == null) {
                throw new IOException("Missing bundled Xaero preset resource: " + resource);
            }
            Files.createDirectories(target.getParent());
            if (Files.exists(target)) {
                Path backup = target.resolveSibling(target.getFileName()
                        + ".shoverlay-backup-" + timestamp);
                Files.copy(target, backup, StandardCopyOption.REPLACE_EXISTING);
            }
            Files.copy(stream, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void writeAtomically(Path target, String text) throws IOException {
        Files.createDirectories(target.getParent());
        Path temp = target.resolveSibling(target.getFileName() + ".shoverlay.tmp");
        Files.writeString(temp, text, StandardCharsets.UTF_8);
        try {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
