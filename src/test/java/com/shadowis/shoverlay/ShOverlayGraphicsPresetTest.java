package com.shadowis.shoverlay;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShOverlayGraphicsPresetTest {
    @Test
    void maxFpsPresetMatchesSpecification() {
        ShOverlayGraphicsPreset preset = ShOverlayGraphicsPreset.MAX_FPS;

        assertEquals(6, preset.renderDistance());
        assertEquals(5, preset.simulationDistance());
        assertEquals(ShOverlayGraphicsPreset.GraphicsMode.FAST, preset.graphicsMode());
        assertFalse(preset.ambientOcclusion());
        assertFalse(preset.cloudsEnabled());
        assertEquals(ShOverlayGraphicsPreset.ParticleMode.MINIMAL, preset.particles());
        assertFalse(preset.entityShadows());
        assertEquals(0, preset.biomeBlendRadius());
        assertEquals(Boolean.FALSE, preset.enableVsync());
        assertEquals(260, preset.framerateLimit());
        assertEquals(0, preset.mipmapLevels());
    }

    @Test
    void balancedPresetMatchesSpecification() {
        ShOverlayGraphicsPreset preset = ShOverlayGraphicsPreset.BALANCED;

        assertEquals(12, preset.renderDistance());
        assertEquals(8, preset.simulationDistance());
        assertEquals(ShOverlayGraphicsPreset.GraphicsMode.FANCY, preset.graphicsMode());
        assertTrue(preset.ambientOcclusion());
        assertFalse(preset.cloudsEnabled());
        assertEquals(ShOverlayGraphicsPreset.ParticleMode.DECREASED, preset.particles());
        assertTrue(preset.entityShadows());
        assertEquals(2, preset.biomeBlendRadius());
        assertNull(preset.enableVsync());
        assertNull(preset.framerateLimit());
        assertEquals(2, preset.mipmapLevels());
    }

    @Test
    void ultraPresetMatchesSpecification() {
        ShOverlayGraphicsPreset preset = ShOverlayGraphicsPreset.ULTRA;

        assertEquals(20, preset.renderDistance());
        assertEquals(12, preset.simulationDistance());
        assertEquals(ShOverlayGraphicsPreset.GraphicsMode.FABULOUS, preset.graphicsMode());
        assertTrue(preset.ambientOcclusion());
        assertFalse(preset.cloudsEnabled());
        assertEquals(ShOverlayGraphicsPreset.ParticleMode.ALL, preset.particles());
        assertTrue(preset.entityShadows());
        assertEquals(7, preset.biomeBlendRadius());
        assertNull(preset.enableVsync());
        assertNull(preset.framerateLimit());
        assertEquals(4, preset.mipmapLevels());
    }

    @Test
    void cloudsAreDisabledInEveryPreset() {
        for (ShOverlayGraphicsPreset preset : ShOverlayGraphicsPreset.values()) {
            assertFalse(preset.cloudsEnabled(), preset.name());
        }
    }

    @Test
    void biomeBlendSizeEqualsRadiusTimesTwoPlusOne() {
        assertEquals(1, ShOverlayGraphicsPreset.MAX_FPS.biomeBlendSize());
        assertEquals(5, ShOverlayGraphicsPreset.BALANCED.biomeBlendSize());
        assertEquals(15, ShOverlayGraphicsPreset.ULTRA.biomeBlendSize());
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
