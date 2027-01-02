package com.shadowis.shoverlay;

import com.google.gson.Gson;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.Items;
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
    void newCountersAreEnabledInNewConfigsAndProfilesMatchDefaults() {
        ShOverlayConfig config = ShOverlayConfig.createDefaults();
        for (ShOverlayItemCounter counter : ShOverlayItemCounter.values()) {
            assertTrue(config.isCounterEnabled(counter), "default config should enable " + counter.id);
        }
        assertTrue(config.profiles.pvp.itemCounters.enderPearlsEnabled);
        assertTrue(config.profiles.pvp.itemCounters.fireworksEnabled);
        assertTrue(config.profiles.pvp.itemCounters.goldenCarrotsEnabled);
        for (String profile : new String[]{"building", "minimal"}) {
            ShOverlayConfig.LayoutProfile layout = profile.equals("building")
                    ? config.profiles.building : config.profiles.minimal;
            assertFalse(layout.itemCounters.enderPearlsEnabled, profile + " should disable ender pearls");
            assertFalse(layout.itemCounters.fireworksEnabled, profile + " should disable fireworks");
            assertFalse(layout.itemCounters.goldenCarrotsEnabled, profile + " should disable golden carrots");
        }
        assertEquals(7, ShOverlayItemCounter.values().length);
        assertTrue(ShOverlayItemCounter.ENDER_PEARLS.matches(Items.ENDER_PEARL));
        assertTrue(ShOverlayItemCounter.FIREWORKS.matches(Items.FIREWORK_ROCKET));
        assertTrue(ShOverlayItemCounter.GOLDEN_CARROTS.matches(Items.GOLDEN_CARROT));
    }

    @Test
    void legacy010ConfigDisablesNewCountersAndKeepsExistingSettings(@TempDir Path dir) throws IOException {
        String legacyCounters = """
                {
                  "color": "WHITE",
                  "scalePercent": 100,
                  "shadow": true,
                  "background": false,
                  "arrowsEnabled": true,
                  "arrowsPosX": 0.03,
                  "arrowsPosY": 0.50,
                  "totemsEnabled": true,
                  "totemsPosX": 0.03,
                  "totemsPosY": 0.62,
                  "goldenApplesEnabled": true,
                  "goldenApplesPosX": 0.03,
                  "goldenApplesPosY": 0.75,
                  "enchantedGoldenApplesEnabled": true,
                  "enchantedGoldenApplesPosX": 0.03,
                  "enchantedGoldenApplesPosY": 0.87
                }
                """;
        String json = """
                {
                  "configVersion": 1,
                  "enabled": false,
                  "posX": 0.2,
                  "color": "GREEN",
                  "itemCounters": %s,
                  "activeProfile": "pvp",
                  "profiles": {
                    "pvp": {"itemCounters": %s},
                    "building": {"itemCounters": %s},
                    "minimal": {"itemCounters": %s}
                  }
                }
                """.formatted(legacyCounters, legacyCounters, legacyCounters, legacyCounters);
        Path file = dir.resolve("shoverlay.json");
        Files.writeString(file, json, StandardCharsets.UTF_8);

        ShOverlayConfig restored = ShOverlayConfig.readConfig(file);
        assertNotNull(restored);
        assertFalse(restored.enabled);
        assertEquals(ShOverlayColor.GREEN, restored.color);
        assertTrue(restored.counters().arrowsEnabled);
        assertTrue(restored.counters().goldenApplesEnabled);
        assertFalse(restored.counters().enderPearlsEnabled);
        assertFalse(restored.counters().fireworksEnabled);
        assertFalse(restored.counters().goldenCarrotsEnabled);
        assertFalse(restored.profiles.pvp.itemCounters.enderPearlsEnabled);
        assertFalse(restored.profiles.pvp.itemCounters.fireworksEnabled);
        assertFalse(restored.profiles.pvp.itemCounters.goldenCarrotsEnabled);
        assertFalse(restored.profiles.building.itemCounters.enderPearlsEnabled);
        assertFalse(restored.profiles.building.itemCounters.fireworksEnabled);
        assertFalse(restored.profiles.building.itemCounters.goldenCarrotsEnabled);
        assertFalse(restored.profiles.minimal.itemCounters.enderPearlsEnabled);
        assertFalse(restored.profiles.minimal.itemCounters.fireworksEnabled);
        assertFalse(restored.profiles.minimal.itemCounters.goldenCarrotsEnabled);
    }

    @Test
    void newCounterFieldsRoundTripAndStayEnabledWhenPresentInJson(@TempDir Path dir) throws IOException {
        ShOverlayConfig config = ShOverlayConfig.createDefaults();
        Path file = dir.resolve("shoverlay.json");
        Files.writeString(file, GSON.toJson(config), StandardCharsets.UTF_8);

        ShOverlayConfig restored = ShOverlayConfig.readConfig(file);
        assertNotNull(restored);
        assertTrue(restored.counters().enderPearlsEnabled);
        assertTrue(restored.counters().fireworksEnabled);
        assertTrue(restored.counters().goldenCarrotsEnabled);
        assertTrue(restored.profiles.pvp.itemCounters.enderPearlsEnabled);
        assertTrue(restored.profiles.pvp.itemCounters.fireworksEnabled);
        assertTrue(restored.profiles.pvp.itemCounters.goldenCarrotsEnabled);
        assertFalse(restored.profiles.building.itemCounters.enderPearlsEnabled);
        assertFalse(restored.profiles.minimal.itemCounters.fireworksEnabled);
    }

    @Test
    void clampLimitsNewCounterPositions() {
        ShOverlayConfig config = ShOverlayConfig.createDefaults();
        ShOverlayConfig.ItemCounters counters = config.counters();
        counters.enderPearlsPosX = -2.0;
        counters.enderPearlsPosY = 5.0;
        counters.fireworksPosX = 2.0;
        counters.fireworksPosY = -1.0;
        counters.goldenCarrotsPosX = Double.NaN;
        counters.goldenCarrotsPosY = Double.POSITIVE_INFINITY;

        config.clamp();

        assertEquals(0.0, counters.enderPearlsPosX, 1e-9);
        assertEquals(1.0, counters.enderPearlsPosY, 1e-9);
        assertEquals(1.0, counters.fireworksPosX, 1e-9);
        assertEquals(0.0, counters.fireworksPosY, 1e-9);
        assertEquals(ShOverlayConfig.DEFAULT_COUNTER_POS_X, counters.goldenCarrotsPosX, 1e-9);
        assertEquals(ShOverlayConfig.DEFAULT_GOLDEN_CARROTS_POS_Y, counters.goldenCarrotsPosY, 1e-9);
        assertEquals(ShOverlayConfig.DEFAULT_ENDER_PEARLS_POS_Y,
                ShOverlayConfig.defaultCounterPosY(ShOverlayItemCounter.ENDER_PEARLS), 1e-9);
        assertEquals(ShOverlayConfig.DEFAULT_FIREWORKS_POS_Y,
                ShOverlayConfig.defaultCounterPosY(ShOverlayItemCounter.FIREWORKS), 1e-9);
        assertEquals(ShOverlayConfig.DEFAULT_GOLDEN_CARROTS_POS_Y,
                ShOverlayConfig.defaultCounterPosY(ShOverlayItemCounter.GOLDEN_CARROTS), 1e-9);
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
