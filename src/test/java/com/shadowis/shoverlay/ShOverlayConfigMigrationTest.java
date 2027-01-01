package com.shadowis.shoverlay;

import com.google.gson.Gson;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShOverlayConfigMigrationTest {
    private static final Gson GSON = new Gson();

    @BeforeAll
    static void bootstrapMinecraftRegistries() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void legacyFpsSettingsMigrateIntoPvpProfile() {
        String json = "{\"enabled\":false,\"posX\":0.2,\"posY\":0.3,\"shadow\":false,"
                + "\"background\":true,\"showLabel\":false,\"color\":\"GREEN\",\"scalePercent\":150}";
        ShOverlayConfig.LegacyConfig legacy = GSON.fromJson(json, ShOverlayConfig.LegacyConfig.class);
        assertNotNull(legacy);

        ShOverlayConfig config = ShOverlayConfig.createFromLegacy(legacy);

        assertFalse(config.enabled);
        assertEquals(0.2, config.posX, 1e-9);
        assertEquals(0.3, config.posY, 1e-9);
        assertFalse(config.shadow);
        assertTrue(config.background);
        assertFalse(config.showLabel);
        assertEquals(ShOverlayColor.GREEN, config.color);
        assertEquals(150, config.scalePercent);

        assertEquals(ShOverlayProfile.PVP.id, config.activeProfile);
        assertNotNull(config.profiles);
        assertNotNull(config.profiles.pvp);
        assertEquals(config.enabled, config.profiles.pvp.enabled);
        assertEquals(config.posX, config.profiles.pvp.posX, 1e-9);
        assertEquals(config.posY, config.profiles.pvp.posY, 1e-9);
        assertEquals(config.shadow, config.profiles.pvp.shadow);
        assertEquals(config.background, config.profiles.pvp.background);
        assertEquals(config.showLabel, config.profiles.pvp.showLabel);
        assertEquals(config.color, config.profiles.pvp.color);
        assertEquals(config.scalePercent, config.profiles.pvp.scalePercent);
        assertNotNull(config.profiles.building);
        assertNotNull(config.profiles.minimal);
    }

    @Test
    void legacyMigrationClampsOutOfRangeValuesAndKeepsProfileInSync() {
        ShOverlayConfig.LegacyConfig legacy = GSON.fromJson(
                "{\"posX\":5.0,\"scalePercent\":999}", ShOverlayConfig.LegacyConfig.class);
        assertNotNull(legacy);

        ShOverlayConfig config = ShOverlayConfig.createFromLegacy(legacy);

        assertEquals(1.0, config.posX, 1e-9);
        assertEquals(200, config.scalePercent);
        assertEquals(1.0, config.profiles.pvp.posX, 1e-9);
        assertEquals(200, config.profiles.pvp.scalePercent);
    }

    @Test
    void oldConfigWithoutProfilesKeepsCurrentHudInPvpProfile() {
        String json = "{\"enabled\":false,\"posX\":0.2,\"posY\":0.3,\"shadow\":false,"
                + "\"background\":true,\"showLabel\":false,\"compactLabels\":false,"
                + "\"color\":\"CYAN\",\"scalePercent\":150,\"activeProfile\":\"pvp\","
                + "\"itemCounters\":{\"arrowsEnabled\":false,\"arrowsPosX\":0.4,\"arrowsPosY\":0.55},"
                + "\"cps\":{\"enabled\":false,\"posX\":0.3,\"posY\":0.4},"
                + "\"coordinates\":{\"enabled\":true,\"posX\":0.1,\"posY\":0.2}}";
        ShOverlayConfig config = GSON.fromJson(json, ShOverlayConfig.class);
        assertNotNull(config);

        assertTrue(config.migrateLegacyProfiles());
        assertFalse(config.migrateLegacyProfiles());
        config.clamp();

        assertNotNull(config.profiles);
        assertNotNull(config.profiles.pvp);
        assertNotNull(config.profiles.building);
        assertNotNull(config.profiles.minimal);
        assertEquals(ShOverlayProfile.PVP.id, config.activeProfile);
        assertEquals(config.enabled, config.profiles.pvp.enabled);
        assertEquals(config.posX, config.profiles.pvp.posX, 1e-9);
        assertEquals(config.posY, config.profiles.pvp.posY, 1e-9);
        assertEquals(config.shadow, config.profiles.pvp.shadow);
        assertEquals(config.background, config.profiles.pvp.background);
        assertEquals(config.showLabel, config.profiles.pvp.showLabel);
        assertEquals(config.compactLabels, config.profiles.pvp.compactLabels);
        assertEquals(config.color, config.profiles.pvp.color);
        assertEquals(config.scalePercent, config.profiles.pvp.scalePercent);
        assertFalse(config.profiles.pvp.itemCounters.arrowsEnabled);
        assertEquals(0.4, config.profiles.pvp.itemCounters.arrowsPosX, 1e-9);
        assertFalse(config.profiles.pvp.cps.enabled);
        assertTrue(config.profiles.pvp.coordinates.enabled);
    }

    @Test
    void oldConfigWithoutInterfaceTweaksGetsDisabledDefaults() {
        String json = "{\"enabled\":true,\"activeProfile\":\"pvp\","
                + "\"mainMenu\":{\"enabled\":true},"
                + "\"irisShaders\":{\"autoApply\":true}}";
        ShOverlayConfig config = GSON.fromJson(json, ShOverlayConfig.class);
        assertNotNull(config);

        assertTrue(config.migrateLegacyProfiles());
        assertFalse(config.migrateLegacyProfiles());
        config.clamp();

        assertNotNull(config.interfaceTweaks);
        assertFalse(config.interfaceTweaks.hideOptionsExtraButtons);
        assertFalse(config.interfaceTweaks.skipWorldBackupPrompt);
        assertFalse(config.interfaceTweaks.hideBuiltInResourcePacks);
        assertFalse(config.interfaceTweaks.hideIncompatiblePackHighlight);
        assertFalse(config.interfaceTweaks.removeNarrator);
    }

    @Test
    void oldConfigWithInterfaceTweaksWithoutRemoveNarratorDefaultsToFalse() {
        String json = "{\"enabled\":true,\"activeProfile\":\"pvp\","
                + "\"interfaceTweaks\":{\"hideOptionsExtraButtons\":true,"
                + "\"skipWorldBackupPrompt\":true,\"hideBuiltInResourcePacks\":true,"
                + "\"hideIncompatiblePackHighlight\":true}}";
        ShOverlayConfig config = GSON.fromJson(json, ShOverlayConfig.class);
        assertNotNull(config);

        config.migrateLegacyProfiles();
        config.clamp();

        assertNotNull(config.interfaceTweaks);
        assertTrue(config.interfaceTweaks.hideOptionsExtraButtons);
        assertTrue(config.interfaceTweaks.skipWorldBackupPrompt);
        assertTrue(config.interfaceTweaks.hideBuiltInResourcePacks);
        assertTrue(config.interfaceTweaks.hideIncompatiblePackHighlight);
        assertFalse(config.interfaceTweaks.removeNarrator);
    }

    @Test
    void resetToDefaultsRestoresAllFieldsAndProfiles() {
        ShOverlayConfig config = ShOverlayConfig.createFromLegacy(GSON.fromJson(
                "{\"enabled\":false,\"posX\":0.1,\"scalePercent\":50,\"color\":\"RED\"}",
                ShOverlayConfig.LegacyConfig.class));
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

        ShOverlayConfig expected = ShOverlayConfig.createFromLegacy(null);
        assertEquals(GSON.toJson(expected), GSON.toJson(config));
    }
}
