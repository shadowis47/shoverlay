package com.shadowis.shoverlay;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ShOverlayProfileTest {
    @Test
    void profileIdsResolveCaseInsensitively() {
        assertEquals(ShOverlayProfile.PVP, ShOverlayProfile.fromId("pvp"));
        assertEquals(ShOverlayProfile.BUILDING, ShOverlayProfile.fromId(" BUILDING "));
        assertEquals(ShOverlayProfile.MINIMAL, ShOverlayProfile.fromId("Minimal"));
        assertNull(ShOverlayProfile.fromId("unknown"));
        assertNull(ShOverlayProfile.fromId(null));
    }

    @Test
    void profileTranslationKeysAreUnique() {
        assertEquals(3, ShOverlayProfile.values().length);
        for (ShOverlayProfile profile : ShOverlayProfile.values()) {
            assertEquals("shoverlay.profile." + profile.id, profile.translationKey);
        }
    }
}
