package com.shadowis.shoverlay;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShOverlayInterfaceTweaksTest {
    @Test
    void hidesOnlyTelemetryAndCreditsButtons() {
        assertTrue(ShOverlayInterfaceTweaks.shouldHideOptionsButton("options.telemetry"));
        assertTrue(ShOverlayInterfaceTweaks.shouldHideOptionsButton("options.credits_and_attribution"));

        assertFalse(ShOverlayInterfaceTweaks.shouldHideOptionsButton("options.video"));
        assertFalse(ShOverlayInterfaceTweaks.shouldHideOptionsButton("options.resourcepack"));
        assertFalse(ShOverlayInterfaceTweaks.shouldHideOptionsButton(""));
        assertFalse(ShOverlayInterfaceTweaks.shouldHideOptionsButton(null));
    }

    @Test
    void hidesOnlyHighContrastAndProgrammerArtBuiltInPacks() {
        assertTrue(ShOverlayInterfaceTweaks.isHiddenBuiltInPack("high_contrast"));
        assertTrue(ShOverlayInterfaceTweaks.isHiddenBuiltInPack("programmer_art"));

        assertFalse(ShOverlayInterfaceTweaks.isHiddenBuiltInPack("vanilla"));
        assertFalse(ShOverlayInterfaceTweaks.isHiddenBuiltInPack("fabric"));
        assertFalse(ShOverlayInterfaceTweaks.isHiddenBuiltInPack("NewGlowingOres[DV-1.1].zip"));
        assertFalse(ShOverlayInterfaceTweaks.isHiddenBuiltInPack(null));
    }

    @Test
    void recognizesVanillaIncompatiblePackHighlightColorOnly() {
        assertTrue(ShOverlayInterfaceTweaks.isIncompatiblePackHighlight(-8978432));

        assertFalse(ShOverlayInterfaceTweaks.isIncompatiblePackHighlight(0));
        assertFalse(ShOverlayInterfaceTweaks.isIncompatiblePackHighlight(-1601138544));
        assertFalse(ShOverlayInterfaceTweaks.isIncompatiblePackHighlight(0xFFFF0000));
    }

    @Test
    void skipsIncompatiblePackConfirmationOnlyWhenOptionEnabledAndPackIncompatible() {
        assertTrue(ShOverlayInterfaceTweaks.shouldSkipIncompatiblePackConfirmation(true, false));

        assertFalse(ShOverlayInterfaceTweaks.shouldSkipIncompatiblePackConfirmation(false, false));
        assertFalse(ShOverlayInterfaceTweaks.shouldSkipIncompatiblePackConfirmation(true, true));
        assertFalse(ShOverlayInterfaceTweaks.shouldSkipIncompatiblePackConfirmation(false, true));
    }
}
