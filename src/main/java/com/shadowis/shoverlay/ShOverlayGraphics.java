package com.shadowis.shoverlay;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsPreset;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.TextureFilteringMethod;
import net.minecraft.server.level.ParticleStatus;

/**
 * Применение пресетов графики ShOverlay к стандартным настройкам Minecraft
 * ({@link Minecraft#options}), без обращения к внутренним классам Sodium.
 * После изменения настроек они сохраняются в options.txt, а чанки перестраиваются.
 */
public final class ShOverlayGraphics {
    private ShOverlayGraphics() {
    }

    /** Применяет пресет к стандартным настройкам клиента и сохраняет их. */
    public static void apply(Minecraft client, ShOverlayGraphicsPreset preset) {
        if (client == null || preset == null || client.options == null) {
            return;
        }
        Options options = client.options;
        int oldMipmaps = options.mipmapLevels().get();
        int oldAnisotropyBit = options.maxAnisotropyBit().get();
        TextureFilteringMethod oldFiltering = options.textureFiltering().get();

        // Сначала применяем встроенный пресет Minecraft (он задаёт и дополнительные параметры,
        // например дальность сущностей, листву и прозрачность), затем перезаписываем параметры ShOverlay.
        GraphicsPreset basePreset = toGraphicsPreset(preset.graphicsMode());
        if (options.graphicsPreset().get() == basePreset) {
            // OptionInstance.set не вызывает обработчик, если значение не изменилось.
            options.applyGraphicsPreset(basePreset);
        } else {
            options.graphicsPreset().set(basePreset);
        }
        options.renderDistance().set(preset.renderDistance());
        options.simulationDistance().set(preset.simulationDistance());
        options.ambientOcclusion().set(preset.ambientOcclusion());
        options.particles().set(toParticleStatus(preset.particles()));
        options.entityShadows().set(preset.entityShadows());
        options.biomeBlendRadius().set(preset.biomeBlendRadius());
        options.mipmapLevels().set(preset.mipmapLevels());
        if (preset.enableVsync() != null) {
            options.enableVsync().set(preset.enableVsync());
        }
        if (preset.framerateLimit() != null) {
            options.framerateLimit().set(preset.framerateLimit());
        }
        // Облака строго выключены во всех пресетах — ставим последними, чтобы ни один пресет Minecraft их не включил.
        options.cloudStatus().set(CloudStatus.OFF);

        options.save();

        // Как и экран настроек графики Minecraft, обновляем mipmap/фильтрацию текстур при их изменении.
        boolean textureSettingsChanged = oldMipmaps != options.mipmapLevels().get()
                || oldAnisotropyBit != options.maxAnisotropyBit().get()
                || oldFiltering != options.textureFiltering().get();
        if (textureSettingsChanged) {
            client.updateMaxMipLevel(options.mipmapLevels().get());
            client.delayTextureReload();
        }
        if (client.levelRenderer != null) {
            client.levelRenderer.allChanged();
        }
        ShOverlay.LOGGER.info(
                "Applied graphics preset {}: render distance {}, simulation {}, base graphics {}, clouds OFF",
                preset.id(), preset.renderDistance(), preset.simulationDistance(), preset.graphicsMode());
    }

    /** Текущий пресет по настройкам Minecraft (точное совпадение или ближайший по дальности прорисовки). */
    public static ShOverlayGraphicsPreset currentPreset(Minecraft client) {
        if (client != null && client.options != null) {
            Options options = client.options;
            for (ShOverlayGraphicsPreset preset : ShOverlayGraphicsPreset.values()) {
                if (matches(options, preset)) {
                    return preset;
                }
            }
            int renderDistance = options.renderDistance().get();
            for (ShOverlayGraphicsPreset preset : ShOverlayGraphicsPreset.values()) {
                if (renderDistance <= preset.renderDistance()) {
                    return preset;
                }
            }
            return ShOverlayGraphicsPreset.MAX;
        }
        return ShOverlayGraphicsPreset.MEDIUM;
    }

    private static boolean matches(Options options, ShOverlayGraphicsPreset preset) {
        return options.renderDistance().get() == preset.renderDistance()
                && options.simulationDistance().get() == preset.simulationDistance()
                && options.ambientOcclusion().get() == preset.ambientOcclusion()
                && options.cloudStatus().get() == CloudStatus.OFF
                && options.particles().get() == toParticleStatus(preset.particles())
                && options.entityShadows().get() == preset.entityShadows()
                && options.biomeBlendRadius().get() == preset.biomeBlendRadius()
                && options.mipmapLevels().get() == preset.mipmapLevels()
                && (preset.enableVsync() == null || options.enableVsync().get() == preset.enableVsync())
                && (preset.framerateLimit() == null || options.framerateLimit().get() == preset.framerateLimit());
    }

    private static GraphicsPreset toGraphicsPreset(ShOverlayGraphicsPreset.GraphicsMode mode) {
        return switch (mode) {
            case FAST -> GraphicsPreset.FAST;
            case FANCY -> GraphicsPreset.FANCY;
            case FABULOUS -> GraphicsPreset.FABULOUS;
        };
    }

    private static ParticleStatus toParticleStatus(ShOverlayGraphicsPreset.ParticleMode mode) {
        return switch (mode) {
            case MINIMAL -> ParticleStatus.MINIMAL;
            case DECREASED -> ParticleStatus.DECREASED;
            case ALL -> ParticleStatus.ALL;
        };
    }
}
