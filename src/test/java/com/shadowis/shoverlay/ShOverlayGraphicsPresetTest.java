package com.shadowis.shoverlay;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShOverlayGraphicsPresetTest {
    @Test
    void minimalPresetMatchesSpecification() {
        ShOverlayGraphicsPreset preset = ShOverlayGraphicsPreset.MINIMAL;

        assertEquals(2, preset.renderDistance());
        assertEquals(5, preset.simulationDistance());
        assertEquals(ShOverlayGraphicsPreset.GraphicsMode.FAST, preset.graphicsMode());
        assertFalse(preset.ambientOcclusion());
        assertFalse(preset.cloudsEnabled());
        assertEquals(ShOverlayGraphicsPreset.ParticleMode.MINIMAL, preset.particles());
        assertFalse(preset.entityShadows());
        assertEquals(0, preset.biomeBlendRadius());
        assertEquals(1, preset.biomeBlendSize());
        assertEquals(Boolean.FALSE, preset.enableVsync());
        assertEquals(260, preset.framerateLimit());
        assertEquals(0, preset.mipmapLevels());
    }

    @Test
    void lowPresetMatchesSpecification() {
        ShOverlayGraphicsPreset preset = ShOverlayGraphicsPreset.LOW;

        assertEquals(6, preset.renderDistance());
        assertEquals(5, preset.simulationDistance());
        assertEquals(ShOverlayGraphicsPreset.GraphicsMode.FAST, preset.graphicsMode());
        assertFalse(preset.ambientOcclusion());
        assertFalse(preset.cloudsEnabled());
        assertEquals(ShOverlayGraphicsPreset.ParticleMode.MINIMAL, preset.particles());
        assertFalse(preset.entityShadows());
        assertEquals(1, preset.biomeBlendRadius());
        assertEquals(3, preset.biomeBlendSize());
        assertEquals(Boolean.FALSE, preset.enableVsync());
        assertEquals(260, preset.framerateLimit());
        assertEquals(1, preset.mipmapLevels());
    }

    @Test
    void mediumPresetMatchesSpecification() {
        ShOverlayGraphicsPreset preset = ShOverlayGraphicsPreset.MEDIUM;

        assertEquals(12, preset.renderDistance());
        assertEquals(8, preset.simulationDistance());
        assertEquals(ShOverlayGraphicsPreset.GraphicsMode.FANCY, preset.graphicsMode());
        assertTrue(preset.ambientOcclusion());
        assertFalse(preset.cloudsEnabled());
        assertEquals(ShOverlayGraphicsPreset.ParticleMode.DECREASED, preset.particles());
        assertTrue(preset.entityShadows());
        assertEquals(2, preset.biomeBlendRadius());
        assertEquals(5, preset.biomeBlendSize());
        assertEquals(Boolean.FALSE, preset.enableVsync());
        assertEquals(260, preset.framerateLimit());
        assertEquals(2, preset.mipmapLevels());
    }

    @Test
    void highPresetMatchesSpecification() {
        ShOverlayGraphicsPreset preset = ShOverlayGraphicsPreset.HIGH;

        assertEquals(16, preset.renderDistance());
        assertEquals(10, preset.simulationDistance());
        assertEquals(ShOverlayGraphicsPreset.GraphicsMode.FANCY, preset.graphicsMode());
        assertTrue(preset.ambientOcclusion());
        assertFalse(preset.cloudsEnabled());
        assertEquals(ShOverlayGraphicsPreset.ParticleMode.ALL, preset.particles());
        assertTrue(preset.entityShadows());
        assertEquals(4, preset.biomeBlendRadius());
        assertEquals(9, preset.biomeBlendSize());
        assertEquals(Boolean.FALSE, preset.enableVsync());
        assertEquals(260, preset.framerateLimit());
        assertEquals(3, preset.mipmapLevels());
    }

    @Test
    void maxPresetMatchesSpecification() {
        ShOverlayGraphicsPreset preset = ShOverlayGraphicsPreset.MAX;

        assertEquals(24, preset.renderDistance());
        assertEquals(16, preset.simulationDistance());
        assertEquals(ShOverlayGraphicsPreset.GraphicsMode.FABULOUS, preset.graphicsMode());
        assertTrue(preset.ambientOcclusion());
        assertFalse(preset.cloudsEnabled());
        assertEquals(ShOverlayGraphicsPreset.ParticleMode.ALL, preset.particles());
        assertTrue(preset.entityShadows());
        assertEquals(7, preset.biomeBlendRadius());
        assertEquals(15, preset.biomeBlendSize());
        assertEquals(Boolean.FALSE, preset.enableVsync());
        assertEquals(260, preset.framerateLimit());
        assertEquals(4, preset.mipmapLevels());
    }

    @Test
    void hasFivePresetsFromMinimumToMaximum() {
        ShOverlayGraphicsPreset[] presets = ShOverlayGraphicsPreset.values();
        assertEquals(5, presets.length);
        assertEquals(ShOverlayGraphicsPreset.MINIMAL, presets[0]);
        assertEquals(ShOverlayGraphicsPreset.LOW, presets[1]);
        assertEquals(ShOverlayGraphicsPreset.MEDIUM, presets[2]);
        assertEquals(ShOverlayGraphicsPreset.HIGH, presets[3]);
        assertEquals(ShOverlayGraphicsPreset.MAX, presets[4]);
    }

    @Test
    void presetsAreOrderedByRenderDistanceAndMipmaps() {
        ShOverlayGraphicsPreset[] presets = ShOverlayGraphicsPreset.values();
        for (int i = 1; i < presets.length; i++) {
            assertTrue(presets[i].renderDistance() > presets[i - 1].renderDistance());
            assertTrue(presets[i].simulationDistance() >= presets[i - 1].simulationDistance());
            assertTrue(presets[i].biomeBlendRadius() >= presets[i - 1].biomeBlendRadius());
            assertTrue(presets[i].mipmapLevels() >= presets[i - 1].mipmapLevels());
        }
    }

    @Test
    void cloudsAndVsyncAndFramerateAreFixedInEveryPreset() {
        for (ShOverlayGraphicsPreset preset : ShOverlayGraphicsPreset.values()) {
            assertFalse(preset.cloudsEnabled(), preset.name());
            assertEquals(Boolean.FALSE, preset.enableVsync(), preset.name());
            assertEquals(260, preset.framerateLimit(), preset.name());
        }
    }

    @Test
    void matchesCoreRequiresAllDirectParametersToMatch() {
        ShOverlayGraphicsPreset preset = ShOverlayGraphicsPreset.MEDIUM;
        assertTrue(preset.matchesCore(12, 8, true, true,
                ShOverlayGraphicsPreset.ParticleMode.DECREASED, true, 2, 2, true, true));

        assertFalse(preset.matchesCore(10, 8, true, true,
                ShOverlayGraphicsPreset.ParticleMode.DECREASED, true, 2, 2, true, true));
        assertFalse(preset.matchesCore(12, 8, true, false,
                ShOverlayGraphicsPreset.ParticleMode.DECREASED, true, 2, 2, true, true));
        assertFalse(preset.matchesCore(12, 8, true, true,
                ShOverlayGraphicsPreset.ParticleMode.ALL, true, 2, 2, true, true));
        assertFalse(preset.matchesCore(12, 8, true, true,
                ShOverlayGraphicsPreset.ParticleMode.DECREASED, true, 2, 2, true, false));
        assertFalse(preset.matchesCore(12, 8, true, true,
                ShOverlayGraphicsPreset.ParticleMode.DECREASED, true, 2, 2, false, true));
    }

    @Test
    void translationKeysAreUniqueAndPrefixed() {
        for (ShOverlayGraphicsPreset preset : ShOverlayGraphicsPreset.values()) {
            assertTrue(preset.translationKey().startsWith("shoverlay.graphics.preset."));
            assertTrue(preset.descriptionKey().startsWith("shoverlay.graphics.preset."));
            assertTrue(preset.descriptionKey().endsWith(".desc"));
            assertFalse(preset.translationKey().equals(preset.descriptionKey()));
        }
    }
}
