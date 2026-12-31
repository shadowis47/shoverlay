package com.shadowis.shoverlay;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShOverlayNightVisionTest {
    @Test
    void disabledOptionNeverOverridesAnything() {
        assertFalse(ShOverlayNightVision.shouldOverride(false, true));
        assertFalse(ShOverlayNightVision.shouldOverride(false, false));
        assertFalse(ShOverlayNightVision.overridesHasEffect(false, true, true));
        assertEquals(0.42F, ShOverlayNightVision.nightVisionScale(false, true, 0.42F));
    }

    @Test
    void enabledOptionOverridesOnlyLocalPlayer() {
        assertTrue(ShOverlayNightVision.shouldOverride(true, true));
        assertFalse(ShOverlayNightVision.shouldOverride(true, false));
        assertTrue(ShOverlayNightVision.overridesHasEffect(true, true, true));
        assertFalse(ShOverlayNightVision.overridesHasEffect(true, true, false));
        assertFalse(ShOverlayNightVision.overridesHasEffect(true, false, true));
    }

    @Test
    void enabledOptionReturnsFullNightVisionScaleForLocalPlayer() {
        assertEquals(ShOverlayNightVision.FULL_SCALE,
                ShOverlayNightVision.nightVisionScale(true, true, 0.25F));
        assertEquals(0.25F, ShOverlayNightVision.nightVisionScale(true, false, 0.25F));
    }
}
