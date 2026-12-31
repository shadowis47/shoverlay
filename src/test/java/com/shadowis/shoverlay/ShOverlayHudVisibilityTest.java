package com.shadowis.shoverlay;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShOverlayHudVisibilityTest {
    @BeforeEach
    @AfterEach
    void resetState() {
        ShOverlayHudVisibility.reset();
    }

    @Test
    void togglesHiddenState() {
        assertFalse(ShOverlayHudVisibility.isHidden());
        ShOverlayHudVisibility.toggle();
        assertTrue(ShOverlayHudVisibility.isHidden());
        ShOverlayHudVisibility.toggle();
        assertFalse(ShOverlayHudVisibility.isHidden());
    }

    @Test
    void resetShowsHudAgain() {
        ShOverlayHudVisibility.toggle();
        assertTrue(ShOverlayHudVisibility.isHidden());
        ShOverlayHudVisibility.reset();
        assertFalse(ShOverlayHudVisibility.isHidden());
    }

    @Test
    void manualToggleAndZoomAreIndependentReasonsToHideHud() {
        assertFalse(ShOverlayHudVisibility.shouldHide(false, false));
        assertTrue(ShOverlayHudVisibility.shouldHide(true, false));
        assertTrue(ShOverlayHudVisibility.shouldHide(false, true));
        assertTrue(ShOverlayHudVisibility.shouldHide(true, true));
    }
}
