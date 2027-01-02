package com.shadowis.shoverlay;

import com.google.gson.Gson;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShOverlayConfigResetTest {
    private static final Gson GSON = new Gson();

    @BeforeAll
    static void bootstrapMinecraftRegistries() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void currentVersionRoundTripsAndIsReadBack(@TempDir Path dir) throws IOException {
        ShOverlayConfig config = ShOverlayConfig.createDefaults();
        config.enabled = false;
        config.posX = 0.25;
        config.color = ShOverlayColor.GREEN;
        config.hideHudOnOkZoomer = false;
        config.mainMenu().enabled = true;
        config.interfaceTweaks().removeNarrator = true;

        Path file = dir.resolve("shoverlay.json");
        Files.writeString(file, GSON.toJson(config), StandardCharsets.UTF_8);

        ShOverlayConfig restored = ShOverlayConfig.readConfig(file);
        assertNotNull(restored);
        assertEquals(ShOverlayConfig.CONFIG_VERSION, restored.configVersion);
        assertFalse(restored.enabled);
        assertEquals(0.25, restored.posX, 1e-9);
        assertEquals(ShOverlayColor.GREEN, restored.color);
        assertFalse(restored.hideHudOnOkZoomer);
        assertTrue(restored.mainMenu().enabled);
        assertTrue(restored.interfaceTweaks().removeNarrator);
    }

    @Test
    void configWithoutVersionIsRejectedForAutomaticReset(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("shoverlay.json");
        Files.writeString(file, "{\"enabled\":false,\"posX\":0.2,\"activeProfile\":\"pvp\"}",
                StandardCharsets.UTF_8);
        assertNull(ShOverlayConfig.readConfig(file));
    }

    @Test
    void configWithMismatchedVersionIsRejectedForAutomaticReset(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("shoverlay.json");
        Files.writeString(file, "{\"configVersion\":0,\"enabled\":false}", StandardCharsets.UTF_8);
        assertNull(ShOverlayConfig.readConfig(file));
        Files.writeString(file, "{\"configVersion\":" + (ShOverlayConfig.CONFIG_VERSION + 1) + "}",
                StandardCharsets.UTF_8);
        assertNull(ShOverlayConfig.readConfig(file));
    }

    @Test
    void corruptedOrNonObjectConfigIsRejectedForAutomaticReset(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("shoverlay.json");
        Files.writeString(file, "{not valid json", StandardCharsets.UTF_8);
        assertNull(ShOverlayConfig.readConfig(file));
        Files.writeString(file, "[]", StandardCharsets.UTF_8);
        assertNull(ShOverlayConfig.readConfig(file));
        Files.writeString(file, "{\"configVersion\":\"" + ShOverlayConfig.CONFIG_VERSION + "\"}",
                StandardCharsets.UTF_8);
        assertNull(ShOverlayConfig.readConfig(file));
    }

    @Test
    void defaultsIncludeCurrentVersionAndAllProfiles() {
        ShOverlayConfig config = ShOverlayConfig.createDefaults();
        assertEquals(ShOverlayConfig.CONFIG_VERSION, config.configVersion);
        assertNotNull(config.profiles);
        assertNotNull(config.profiles.pvp);
        assertNotNull(config.profiles.building);
        assertNotNull(config.profiles.minimal);
        assertEquals(ShOverlayProfile.PVP.id, config.activeProfile);
        assertNotNull(config.mainMenu());
        assertNotNull(config.irisShaders());
        assertNotNull(config.interfaceTweaks());
        assertTrue(config.enabled);
        assertTrue(config.hideHudOnOkZoomer);
        assertTrue(config.hideHudOnZoomify);
    }

    @Test
    void resetToDefaultsRestoresAllFieldsAndProfiles() {
        ShOverlayConfig config = ShOverlayConfig.createDefaults();
        config.enabled = false;
        config.posX = 0.1;
        config.scalePercent = 50;
        config.color = ShOverlayColor.RED;
        config.durabilityTooltip = false;
        config.autoHideFpsOnZakoOpt = false;
        config.hideHudOnOkZoomer = false;
        config.hideHudOnZoomify = false;
        config.nightVision = true;
        config.gridSnap = false;
        config.gridStep = 4;
        config.compactLabels = false;
        config.mainMenu().enabled = true;
        config.mainMenu().hideRealms = false;
        config.mainMenu().blockBackground = ShOverlayMainMenuBackground.DIRT;
        config.irisShaders().autoApply = true;
        config.irisShaders().shadersEnabled = false;
        config.irisShaders().shaderPack = "photon_v1.4.zip";
        config.interfaceTweaks().hideOptionsExtraButtons = true;
        config.interfaceTweaks().skipWorldBackupPrompt = true;
        config.interfaceTweaks().hideBuiltInResourcePacks = true;
        config.interfaceTweaks().hideIncompatiblePackHighlight = true;
        config.interfaceTweaks().removeNarrator = true;
        config.profiles.pvp.scalePercent = 50;

        config.resetToDefaults();

        ShOverlayConfig expected = ShOverlayConfig.createDefaults();
        assertEquals(GSON.toJson(expected), GSON.toJson(config));
    }
}
