package com.shadowis.shoverlay;

import com.mojang.blaze3d.GraphicsWorkarounds;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsPreset;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.PrioritizeChunkUpdates;
import net.minecraft.client.TextureFilteringMethod;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.util.Util;

import java.util.Optional;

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

    /**
     * Текущий пресет по настройкам Minecraft.
     * Возвращает пустой результат, если настройки не совпадают ни с одним пресетом ShOverlay
     * (пользовательский режим), чтобы UI не помечал пресет активным ошибочно.
     */
    public static Optional<ShOverlayGraphicsPreset> currentPreset(Minecraft client) {
        if (client != null && client.options != null) {
            Options options = client.options;
            for (ShOverlayGraphicsPreset preset : ShOverlayGraphicsPreset.values()) {
                if (matches(options, preset)) {
                    return Optional.of(preset);
                }
            }
        }
        return Optional.empty();
    }

    private static boolean matches(Options options, ShOverlayGraphicsPreset preset) {
        boolean vsyncMatches = preset.enableVsync() == null
                || options.enableVsync().get().equals(preset.enableVsync());
        boolean framerateLimitMatches = preset.framerateLimit() == null
                || options.framerateLimit().get().equals(preset.framerateLimit());
        boolean coreMatches = preset.matchesCore(
                options.renderDistance().get(),
                options.simulationDistance().get(),
                options.ambientOcclusion().get(),
                options.cloudStatus().get() == CloudStatus.OFF,
                toParticleMode(options.particles().get()),
                options.entityShadows().get(),
                options.biomeBlendRadius().get(),
                options.mipmapLevels().get(),
                vsyncMatches,
                framerateLimitMatches);
        return coreMatches && matchesBaseOptions(options, preset.graphicsMode());
    }

    /** Проверяет дополнительные параметры, которые выставляет встроенный пресет Minecraft. */
    private static boolean matchesBaseOptions(Options options, ShOverlayGraphicsPreset.GraphicsMode mode) {
        return switch (mode) {
            case FAST -> near(options.entityDistanceScaling().get(), 0.75)
                    && options.weatherRadius().get() == 5
                    && options.prioritizeChunkUpdates().get() == PrioritizeChunkUpdates.NONE
                    && !options.cutoutLeaves().get()
                    && options.cloudRange().get() == 32
                    && !options.improvedTransparency().get()
                    && options.maxAnisotropyBit().get() == 1
                    && options.textureFiltering().get() == TextureFilteringMethod.NONE
                    && options.menuBackgroundBlurriness().get() == 2;
            case FANCY -> near(options.entityDistanceScaling().get(), 1.0)
                    && options.weatherRadius().get() == 10
                    && options.prioritizeChunkUpdates().get() == PrioritizeChunkUpdates.PLAYER_AFFECTED
                    && options.cutoutLeaves().get()
                    && options.cloudRange().get() == 64
                    && !options.improvedTransparency().get()
                    && options.maxAnisotropyBit().get() == 1
                    && options.textureFiltering().get() == TextureFilteringMethod.RGSS
                    && options.menuBackgroundBlurriness().get() == 5;
            case FABULOUS -> near(options.entityDistanceScaling().get(), 1.25)
                    && options.weatherRadius().get() == 10
                    && options.prioritizeChunkUpdates().get() == PrioritizeChunkUpdates.PLAYER_AFFECTED
                    && options.cutoutLeaves().get()
                    && options.cloudRange().get() == 128
                    && options.improvedTransparency().get() == (Util.getPlatform() != Util.OS.OSX)
                    && options.maxAnisotropyBit().get() == 2
                    && options.textureFiltering().get() == expectedFabulousFiltering()
                    && options.menuBackgroundBlurriness().get() == 5;
        };
    }

    private static TextureFilteringMethod expectedFabulousFiltering() {
        var device = RenderSystem.getDevice();
        boolean amd = device != null && GraphicsWorkarounds.get(device).isAmd();
        return amd ? TextureFilteringMethod.RGSS : TextureFilteringMethod.ANISOTROPIC;
    }

    private static boolean near(double value, double expected) {
        return Math.abs(value - expected) < 1.0e-9;
    }

    private static ShOverlayGraphicsPreset.ParticleMode toParticleMode(ParticleStatus status) {
        return switch (status) {
            case MINIMAL -> ShOverlayGraphicsPreset.ParticleMode.MINIMAL;
            case DECREASED -> ShOverlayGraphicsPreset.ParticleMode.DECREASED;
            case ALL -> ShOverlayGraphicsPreset.ParticleMode.ALL;
        };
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
