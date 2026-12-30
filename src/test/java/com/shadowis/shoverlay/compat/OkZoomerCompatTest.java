package com.shadowis.shoverlay.compat;

import com.shadowis.shoverlay.ShOverlayConfig;
import com.shadowis.shoverlay.compat.fixture.LegacyOkZoomerZoom;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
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
        assertTrue(ZakoOptCompat.satisfiesMinimumVersion("16.0.0-beta.4", OkZoomerCompat.MINIMUM_OKZOOMER_VERSION));
        assertTrue(ZakoOptCompat.satisfiesMinimumVersion("16.0.0", OkZoomerCompat.MINIMUM_OKZOOMER_VERSION));
        assertTrue(ZakoOptCompat.satisfiesMinimumVersion("16.1.0", OkZoomerCompat.MINIMUM_OKZOOMER_VERSION));
        assertFalse(ZakoOptCompat.satisfiesMinimumVersion("10.0.0-beta.15", OkZoomerCompat.MINIMUM_OKZOOMER_VERSION));
        assertFalse(ZakoOptCompat.satisfiesMinimumVersion("15.9.9", OkZoomerCompat.MINIMUM_OKZOOMER_VERSION));
    }

    @Test
    void fallbackClassLookupFindsZoomClassInAnotherPackage() {
        Class<?> found = OkZoomerCompat.findFallbackZoomClass(
                OkZoomerCompat.class.getClassLoader(),
                List.of("missing.package.Zoom", LegacyOkZoomerZoom.class.getName()));
        assertSame(LegacyOkZoomerZoom.class, found);
        assertNull(OkZoomerCompat.findFallbackZoomClass(
                OkZoomerCompat.class.getClassLoader(),
                List.of("missing.package.Zoom")));
        assertTrue(OkZoomerCompat.ZOOM_CLASS_CANDIDATES.contains("page.langeweile.ok_zoomer.zoom.Zoom"));
    }
}
