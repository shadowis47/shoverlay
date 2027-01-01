package com.shadowis.shoverlay;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShOverlayXaeroZoomTest {
    @Test
    void hidesMinimapWhenAnyEnabledZoomIsActive() {
        assertTrue(ShOverlayXaeroZoom.shouldHideMinimap(true, true, true, false));
        assertTrue(ShOverlayXaeroZoom.shouldHideMinimap(true, false, true, true));
        assertTrue(ShOverlayXaeroZoom.shouldHideMinimap(true, true, true, true));
    }

    @Test
    void respectsIndependentZoomOptions() {
        assertFalse(ShOverlayXaeroZoom.shouldHideMinimap(false, true, false, true));
        assertTrue(ShOverlayXaeroZoom.shouldHideMinimap(true, true, false, true));
        assertTrue(ShOverlayXaeroZoom.shouldHideMinimap(false, true, true, true));
        assertFalse(ShOverlayXaeroZoom.shouldHideMinimap(true, false, true, false));
    }

    @Test
    void doesNotHideWithoutActiveZoom() {
        assertFalse(ShOverlayXaeroZoom.shouldHideMinimap(true, false, true, false));
        assertFalse(ShOverlayXaeroZoom.shouldHideMinimap(false, false, false, false));
        assertFalse(ShOverlayXaeroZoom.shouldHideMinimap(true, false, false, false));
        assertFalse(ShOverlayXaeroZoom.shouldHideMinimap(false, false, true, false));
    }
}
