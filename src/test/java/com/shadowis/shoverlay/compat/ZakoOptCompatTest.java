package com.shadowis.shoverlay.compat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ZakoOptCompatTest {
    @Test
    void hidesFpsOnlyWhenAutoHideAndZakoOptOverlayAreBothActive() {
        assertTrue(ZakoOptCompat.shouldHideFps(true, true));
        assertFalse(ZakoOptCompat.shouldHideFps(false, true));
        assertFalse(ZakoOptCompat.shouldHideFps(true, false));
        assertFalse(ZakoOptCompat.shouldHideFps(false, false));
    }

    @Test
    void rendersFpsRespectingEnabledFlagAndAutoHide() {
        assertTrue(ZakoOptCompat.shouldRenderFps(true, true, false));
        assertFalse(ZakoOptCompat.shouldRenderFps(true, true, true));
        assertTrue(ZakoOptCompat.shouldRenderFps(true, false, true));
        assertFalse(ZakoOptCompat.shouldRenderFps(false, false, false));
        assertFalse(ZakoOptCompat.shouldRenderFps(false, true, false));
    }

    @Test
    void compatibilityVersionCheckHandlesSuffixesAndComponentOrder() {
        assertTrue(ZakoOptCompat.satisfiesMinimumVersion("2.0.4", "2.0.4"));
        assertTrue(ZakoOptCompat.satisfiesMinimumVersion("2.0.10", "2.0.4"));
        assertTrue(ZakoOptCompat.satisfiesMinimumVersion("2.1.0+mc1.21.11", "2.0.4"));
        assertTrue(ZakoOptCompat.satisfiesMinimumVersion("2.1.12+1.21.11", ZakoOptCompat.MINIMUM_ZAKOOPT_VERSION));
        assertTrue(ZakoOptCompat.satisfiesMinimumVersion("2.1.13", ZakoOptCompat.MINIMUM_ZAKOOPT_VERSION));
        assertFalse(ZakoOptCompat.satisfiesMinimumVersion("2.1.11", ZakoOptCompat.MINIMUM_ZAKOOPT_VERSION));
        assertTrue(ZakoOptCompat.satisfiesMinimumVersion("1.14.5+1.21.11", "1.14.5"));
        assertTrue(ZakoOptCompat.satisfiesMinimumVersion("17.1.0-beta.2", "17.0.1"));
        assertFalse(ZakoOptCompat.satisfiesMinimumVersion("2.0.3", "2.0.4"));
        assertFalse(ZakoOptCompat.satisfiesMinimumVersion("1.14.4", "1.14.5"));
        assertFalse(ZakoOptCompat.satisfiesMinimumVersion("0.8.11", "0.8.12"));
        assertFalse(ZakoOptCompat.satisfiesMinimumVersion(null, "2.0.4"));
        assertFalse(ZakoOptCompat.satisfiesMinimumVersion("", "2.0.4"));
        assertFalse(ZakoOptCompat.satisfiesMinimumVersion("unknown", "2.0.4"));
    }

    @Test
    void reflectionDetectionIsSafeWhenZakoOptIsAbsent() {
        assertFalse(ZakoOptCompat.isMonitorOverlayApiAvailable());
        assertFalse(ZakoOptCompat.isMonitorOverlayActive());
    }
}
