package com.shadowis.shoverlay.compat;

import com.shadowis.shoverlay.ShOverlayConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OkZoomerCompatTest {
    @Test
    void hidesHudOnlyWhenZoomHidingIsEnabledAndZoomerIsZooming() {
        assertTrue(OkZoomerCompat.shouldHideHud(true, true));
        assertFalse(OkZoomerCompat.shouldHideHud(false, true));
        assertFalse(OkZoomerCompat.shouldHideHud(true, false));
        assertFalse(OkZoomerCompat.shouldHideHud(false, false));
    }

    @Test
    void reflectionDetectionIsSafeWhenOkZoomerIsAbsent() {
        assertFalse(OkZoomerCompat.isZoomApiAvailable());
        assertFalse(OkZoomerCompat.isZooming());
        assertFalse(OkZoomerCompat.isHudHidden(true));
        assertFalse(OkZoomerCompat.isHudHidden(false));
    }

    @Test
    void configDefaultsToHidingHudOnOkZoomer() {
        assertTrue(new ShOverlayConfig().hideHudOnOkZoomer);
    }

    @Test
    void modIdMatchesOkZoomerMetadata() {
        assertEquals("ok_zoomer", OkZoomerCompat.MOD_ID);
        assertTrue(ZakoOptCompat.satisfiesMinimumVersion("10.0.0-beta.15", OkZoomerCompat.MINIMUM_OKZOOMER_VERSION));
        assertTrue(ZakoOptCompat.satisfiesMinimumVersion("10.0.0-beta.11", OkZoomerCompat.MINIMUM_OKZOOMER_VERSION));
        assertFalse(ZakoOptCompat.satisfiesMinimumVersion("10.0.0-beta.9", OkZoomerCompat.MINIMUM_OKZOOMER_VERSION));
        assertFalse(ZakoOptCompat.satisfiesMinimumVersion("9.9.9", OkZoomerCompat.MINIMUM_OKZOOMER_VERSION));
    }
}
