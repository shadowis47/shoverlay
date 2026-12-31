package com.shadowis.shoverlay;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShOverlayMainMenuTest {
    private static final Gson GSON = new Gson();

    private static final class TestWidget implements ShOverlayMainMenu.Widget {
        int x;
        int y;
        final int width;
        final int height;

        TestWidget(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        @Override
        public int getX() {
            return x;
        }

        @Override
        public int getY() {
            return y;
        }

        @Override
        public int getWidth() {
            return width;
        }

        @Override
        public int getHeight() {
            return height;
        }

        @Override
        public void setX(int x) {
            this.x = x;
        }

        @Override
        public void setY(int y) {
            this.y = y;
        }
    }

    @Test
    void mainMenuDefaultsMatchRequirements() {
        ShOverlayConfig.MainMenu menu = new ShOverlayConfig().mainMenu();
        assertNotNull(menu);
        assertFalse(menu.enabled);
        assertTrue(menu.leftAlignButtons);
        assertTrue(menu.hideLogo);
        assertTrue(menu.hideSplash);
        assertTrue(menu.hideVersion);
        assertTrue(menu.hideCopyright);
        assertTrue(menu.hideRealms);
        assertEquals(ShOverlayMainMenuBackground.RANDOM, menu.blockBackground);
    }

    @Test
    void legacyConfigWithoutMainMenuGetsSafeDefaults() {
        String legacy = "{\"enabled\":false,\"posX\":0.25,\"profiles\":null}";
        ShOverlayConfig config = GSON.fromJson(legacy, ShOverlayConfig.class);
        assertNotNull(config);
        assertFalse(config.enabled);
        assertEquals(0.25, config.posX, 0.0001);
        assertNotNull(config.mainMenu());
        assertFalse(config.mainMenu().enabled);
        assertTrue(config.mainMenu().leftAlignButtons);
        assertTrue(config.mainMenu().hideLogo);
        assertTrue(config.mainMenu().hideSplash);
        assertTrue(config.mainMenu().hideVersion);
        assertTrue(config.mainMenu().hideCopyright);
        assertTrue(config.mainMenu().hideRealms);
        assertEquals(ShOverlayMainMenuBackground.RANDOM, config.mainMenu().blockBackground);
    }

    @Test
    void oldConfigFileMigrationDetectsMissingBlockAndAddsDefaults(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("shoverlay.json");
        Files.writeString(file, "{\"enabled\":false,\"posX\":0.25,\"activeProfile\":\"pvp\"}", StandardCharsets.UTF_8);

        ShOverlayConfig config = ShOverlayConfig.readConfig(file);
        assertNotNull(config);
        assertTrue(config.ensureMainMenuMigrated());
        assertFalse(config.ensureMainMenuMigrated());
        assertNotNull(config.mainMenu());
        assertFalse(config.mainMenu().enabled);
        assertTrue(config.mainMenu().leftAlignButtons);
        assertTrue(config.mainMenu().hideLogo);
        assertTrue(config.mainMenu().hideSplash);
        assertTrue(config.mainMenu().hideVersion);
        assertTrue(config.mainMenu().hideCopyright);
        assertTrue(config.mainMenu().hideRealms);
        assertEquals(ShOverlayMainMenuBackground.RANDOM, config.mainMenu().blockBackground);
        assertFalse(config.enabled);
        assertEquals(0.25, config.posX, 0.0001);

        Path current = dir.resolve("current.json");
        Files.writeString(current, GSON.toJson(new ShOverlayConfig()), StandardCharsets.UTF_8);
        ShOverlayConfig currentConfig = ShOverlayConfig.readConfig(current);
        assertNotNull(currentConfig);
        assertFalse(currentConfig.ensureMainMenuMigrated());
    }

    @Test
    void nullOrPartialMainMenuIsRepairedByClamp() {
        ShOverlayConfig nullMenu = GSON.fromJson("{\"mainMenu\":null}", ShOverlayConfig.class);
        assertNotNull(nullMenu);
        nullMenu.clamp();
        assertFalse(nullMenu.mainMenu().enabled);
        assertEquals(ShOverlayMainMenuBackground.RANDOM, nullMenu.mainMenu().blockBackground);

        ShOverlayConfig partial = GSON.fromJson(
                "{\"mainMenu\":{\"enabled\":false,\"blockBackground\":null}}", ShOverlayConfig.class);
        assertNotNull(partial);
        partial.clamp();
        assertFalse(partial.mainMenu().enabled);
        assertTrue(partial.mainMenu().leftAlignButtons);
        assertTrue(partial.mainMenu().hideLogo);
        assertTrue(partial.mainMenu().hideSplash);
        assertTrue(partial.mainMenu().hideVersion);
        assertTrue(partial.mainMenu().hideCopyright);
        assertTrue(partial.mainMenu().hideRealms);
        assertEquals(ShOverlayMainMenuBackground.RANDOM, partial.mainMenu().blockBackground);
    }

    @Test
    void configsFromBeforeHideVersionAndCopyrightDefaultToTrue() {
        ShOverlayConfig old = GSON.fromJson(
                "{\"mainMenu\":{\"enabled\":true,\"leftAlignButtons\":false,\"hideLogo\":false,"
                        + "\"hideSplash\":false,\"blockBackground\":\"DIRT\"}}",
                ShOverlayConfig.class);
        assertNotNull(old);
        old.clamp();
        assertTrue(old.mainMenu().enabled);
        assertFalse(old.mainMenu().hideLogo);
        assertFalse(old.mainMenu().hideSplash);
        assertTrue(old.mainMenu().hideVersion);
        assertTrue(old.mainMenu().hideCopyright);
        assertTrue(old.mainMenu().hideRealms);
        assertTrue(ShOverlayMainMenu.shouldHideVersion(old.mainMenu()));
        assertTrue(ShOverlayMainMenu.shouldHideCopyright(old.mainMenu()));
        assertTrue(ShOverlayMainMenu.shouldHideRealms(old.mainMenu()));
    }

    @Test
    void mainMenuSerializesAndDeserializesRoundTrip() {
        ShOverlayConfig config = new ShOverlayConfig();
        config.mainMenu().enabled = true;
        config.mainMenu().leftAlignButtons = false;
        config.mainMenu().hideLogo = false;
        config.mainMenu().hideSplash = false;
        config.mainMenu().hideVersion = false;
        config.mainMenu().hideCopyright = false;
        config.mainMenu().hideRealms = false;
        config.mainMenu().blockBackground = ShOverlayMainMenuBackground.END_STONE;

        String json = GSON.toJson(config);
        assertTrue(json.contains("\"mainMenu\""));
        assertTrue(json.contains("\"blockBackground\":\"END_STONE\""));

        ShOverlayConfig restored = GSON.fromJson(json, ShOverlayConfig.class);
        assertNotNull(restored);
        assertNotNull(restored.mainMenu());
        assertTrue(restored.mainMenu().enabled);
        assertFalse(restored.mainMenu().leftAlignButtons);
        assertFalse(restored.mainMenu().hideLogo);
        assertFalse(restored.mainMenu().hideSplash);
        assertFalse(restored.mainMenu().hideVersion);
        assertFalse(restored.mainMenu().hideCopyright);
        assertFalse(restored.mainMenu().hideRealms);
        assertEquals(ShOverlayMainMenuBackground.END_STONE, restored.mainMenu().blockBackground);

        for (ShOverlayMainMenuBackground mode : ShOverlayMainMenuBackground.values()) {
            ShOverlayConfig one = new ShOverlayConfig();
            one.mainMenu().blockBackground = mode;
            ShOverlayConfig roundTrip = GSON.fromJson(GSON.toJson(one), ShOverlayConfig.class);
            assertNotNull(roundTrip);
            assertEquals(mode, roundTrip.mainMenu().blockBackground);
        }
    }

    @Test
    void mainMenuCopyRestoresDefaultsAndCopiesAllFields() {
        ShOverlayConfig.MainMenu defaults = new ShOverlayConfig.MainMenu();
        assertFalse(defaults.enabled);
        assertTrue(defaults.leftAlignButtons);
        assertTrue(defaults.hideLogo);
        assertTrue(defaults.hideSplash);
        assertTrue(defaults.hideVersion);
        assertTrue(defaults.hideCopyright);
        assertTrue(defaults.hideRealms);
        assertEquals(ShOverlayMainMenuBackground.RANDOM, defaults.blockBackground);

        ShOverlayConfig.MainMenu custom = new ShOverlayConfig.MainMenu();
        custom.enabled = false;
        custom.leftAlignButtons = false;
        custom.hideLogo = false;
        custom.hideSplash = false;
        custom.hideVersion = false;
        custom.hideCopyright = false;
        custom.hideRealms = false;
        custom.blockBackground = ShOverlayMainMenuBackground.NETHERRACK;

        ShOverlayConfig.MainMenu copy = defaults.copy().copyFrom(custom);
        assertFalse(copy.enabled);
        assertFalse(copy.leftAlignButtons);
        assertFalse(copy.hideLogo);
        assertFalse(copy.hideSplash);
        assertFalse(copy.hideVersion);
        assertFalse(copy.hideCopyright);
        assertFalse(copy.hideRealms);
        assertEquals(ShOverlayMainMenuBackground.NETHERRACK, copy.blockBackground);
    }

    @Test
    void splashAndLogoAreHiddenIndependently() {
        ShOverlayConfig.MainMenu menu = new ShOverlayConfig.MainMenu();
        assertFalse(ShOverlayMainMenu.shouldHideLogo(menu));
        assertFalse(ShOverlayMainMenu.shouldHideSplash(menu));
        assertFalse(ShOverlayMainMenu.shouldHideLogo(null));
        assertFalse(ShOverlayMainMenu.shouldHideSplash(null));

        menu.enabled = true;
        assertTrue(ShOverlayMainMenu.shouldHideLogo(menu));
        assertTrue(ShOverlayMainMenu.shouldHideSplash(menu));

        menu.hideLogo = false;
        assertFalse(ShOverlayMainMenu.shouldHideLogo(menu));
        assertTrue(ShOverlayMainMenu.shouldHideSplash(menu));

        menu.hideLogo = true;
        menu.hideSplash = false;
        assertTrue(ShOverlayMainMenu.shouldHideLogo(menu));
        assertFalse(ShOverlayMainMenu.shouldHideSplash(menu));

        menu.enabled = false;
        menu.hideSplash = true;
        assertFalse(ShOverlayMainMenu.shouldHideLogo(menu));
        assertFalse(ShOverlayMainMenu.shouldHideSplash(menu));
    }

    @Test
    void versionAndCopyrightAreHiddenIndependentlyOnlyWhenEnabled() {
        ShOverlayConfig.MainMenu menu = new ShOverlayConfig.MainMenu();
        assertFalse(ShOverlayMainMenu.shouldHideVersion(menu));
        assertFalse(ShOverlayMainMenu.shouldHideCopyright(menu));
        assertFalse(ShOverlayMainMenu.shouldHideRealms(menu));
        assertFalse(ShOverlayMainMenu.shouldHideVersion(null));
        assertFalse(ShOverlayMainMenu.shouldHideCopyright(null));
        assertFalse(ShOverlayMainMenu.shouldHideRealms(null));

        menu.enabled = true;
        assertTrue(ShOverlayMainMenu.shouldHideVersion(menu));
        assertTrue(ShOverlayMainMenu.shouldHideCopyright(menu));
        assertTrue(ShOverlayMainMenu.shouldHideRealms(menu));

        menu.hideVersion = false;
        assertFalse(ShOverlayMainMenu.shouldHideVersion(menu));
        assertTrue(ShOverlayMainMenu.shouldHideCopyright(menu));
        assertTrue(ShOverlayMainMenu.shouldHideRealms(menu));

        menu.hideVersion = true;
        menu.hideCopyright = false;
        menu.hideRealms = false;
        assertTrue(ShOverlayMainMenu.shouldHideVersion(menu));
        assertFalse(ShOverlayMainMenu.shouldHideCopyright(menu));
        assertFalse(ShOverlayMainMenu.shouldHideRealms(menu));

        menu.hideRealms = true;
        menu.enabled = false;
        menu.hideCopyright = true;
        assertFalse(ShOverlayMainMenu.shouldHideVersion(menu));
        assertFalse(ShOverlayMainMenu.shouldHideCopyright(menu));
        assertFalse(ShOverlayMainMenu.shouldHideRealms(menu));
    }

    @Test
    void compactRowsAfterRealmsRemovalShiftsLowerRowsWithoutGap() {
        int y0 = 100;
        TestWidget single = new TestWidget(200, y0, 200, 20);
        TestWidget multi = new TestWidget(200, y0 + 24, 200, 20);
        TestWidget language = new TestWidget(176, y0 + 84, 20, 20);
        TestWidget options = new TestWidget(200, y0 + 84, 98, 20);
        TestWidget quit = new TestWidget(302, y0 + 84, 98, 20);
        TestWidget accessibility = new TestWidget(404, y0 + 84, 20, 20);
        List<TestWidget> widgets = List.of(single, multi, language, options, quit, accessibility);

        assertTrue(ShOverlayMainMenu.compactRowsAfterRemoval(new ArrayList<>(widgets), y0 + 48));
        assertEquals(y0, single.y);
        assertEquals(y0 + 24, multi.y);
        assertEquals(y0 + 48, language.y);
        assertEquals(y0 + 48, options.y);
        assertEquals(y0 + 48, quit.y);
        assertEquals(y0 + 48, accessibility.y);
        // Повторный вызов на уже сжатой сетке ничего не двигает.
        assertFalse(ShOverlayMainMenu.compactRowsAfterRemoval(new ArrayList<>(widgets), y0 + 48));
    }

    @Test
    void compactRowsDoesNotShiftWhenRealmsRowIsStillOccupiedOrEmptyBelow() {
        int y0 = 100;
        TestWidget single = new TestWidget(200, y0, 200, 20);
        TestWidget multi = new TestWidget(200, y0 + 24, 200, 20);
        TestWidget mods = new TestWidget(302, y0 + 48, 98, 20);
        TestWidget options = new TestWidget(200, y0 + 84, 98, 20);
        List<TestWidget> occupied = List.of(single, multi, mods, options);
        assertFalse(ShOverlayMainMenu.compactRowsAfterRemoval(new ArrayList<>(occupied), y0 + 48));
        assertEquals(y0 + 84, options.y);
        assertEquals(y0 + 48, mods.y);

        List<TestWidget> noRowsBelow = List.of(single, multi);
        assertFalse(ShOverlayMainMenu.compactRowsAfterRemoval(new ArrayList<>(noRowsBelow), y0 + 48));
        assertEquals(y0, single.y);
        assertEquals(y0 + 24, multi.y);
        assertFalse(ShOverlayMainMenu.compactRowsAfterRemoval(new ArrayList<>(), y0 + 48));
        assertFalse(ShOverlayMainMenu.compactRowsAfterRemoval(null, y0 + 48));
    }

    @Test
    void allBlockBackgroundModesAreSupportedWithExpectedTextures() {
        assertEquals(EnumSet.allOf(ShOverlayMainMenuBackground.class),
                EnumSet.of(ShOverlayMainMenuBackground.RANDOM,
                        ShOverlayMainMenuBackground.DIRT,
                        ShOverlayMainMenuBackground.COBBLESTONE,
                        ShOverlayMainMenuBackground.END_STONE,
                        ShOverlayMainMenuBackground.NETHERRACK,
                        ShOverlayMainMenuBackground.VANILLA));

        assertEquals("minecraft:textures/block/dirt.png",
                ShOverlayMainMenuBackground.DIRT.texturePath());
        assertEquals("minecraft:textures/block/cobblestone.png",
                ShOverlayMainMenuBackground.COBBLESTONE.texturePath());
        assertEquals("minecraft:textures/block/end_stone.png",
                ShOverlayMainMenuBackground.END_STONE.texturePath());
        assertEquals("minecraft:textures/block/netherrack.png",
                ShOverlayMainMenuBackground.NETHERRACK.texturePath());
        assertFalse(ShOverlayMainMenuBackground.RANDOM.hasBlockTexture());
        assertFalse(ShOverlayMainMenuBackground.VANILLA.hasBlockTexture());
        assertTrue(ShOverlayMainMenuBackground.DIRT.hasBlockTexture());

        Set<String> keys = java.util.Arrays.stream(ShOverlayMainMenuBackground.values())
                .map(ShOverlayMainMenuBackground::translationKey)
                .collect(java.util.stream.Collectors.toSet());
        assertEquals(ShOverlayMainMenuBackground.values().length, keys.size());
        for (ShOverlayMainMenuBackground mode : ShOverlayMainMenuBackground.values()) {
            assertTrue(mode.translationKey().startsWith("shoverlay.main_menu.block."));
            assertEquals(mode != ShOverlayMainMenuBackground.VANILLA, ShOverlayMainMenu.replacesPanorama(mode));
            if (mode != ShOverlayMainMenuBackground.RANDOM && mode != ShOverlayMainMenuBackground.VANILLA) {
                assertEquals(mode, ShOverlayMainMenu.resolveBackground(mode, null, 0));
            }
        }
        assertFalse(ShOverlayMainMenu.replacesPanorama(ShOverlayMainMenuBackground.VANILLA));
        assertTrue(ShOverlayMainMenu.replacesPanorama(ShOverlayMainMenuBackground.RANDOM));
        assertEquals(ShOverlayMainMenuBackground.VANILLA,
                ShOverlayMainMenu.resolveBackground(ShOverlayMainMenuBackground.VANILLA, null, 0));
    }

    @Test
    void randomModePicksBlockPredictablyAndNeverVanilla() {
        assertEquals(4, ShOverlayMainMenu.randomBlockCount());
        for (int i = -10; i < 20; i++) {
            ShOverlayMainMenuBackground block = ShOverlayMainMenu.randomBlock(i);
            assertTrue(block.hasBlockTexture());
            assertTrue(block != ShOverlayMainMenuBackground.VANILLA);
            assertTrue(block != ShOverlayMainMenuBackground.RANDOM);
        }
        assertEquals(ShOverlayMainMenu.randomBlock(0), ShOverlayMainMenu.randomBlock(4));
        assertEquals(ShOverlayMainMenu.randomBlock(0),
                ShOverlayMainMenu.resolveBackground(ShOverlayMainMenuBackground.RANDOM, null, 0));
        assertEquals(ShOverlayMainMenuBackground.END_STONE,
                ShOverlayMainMenu.resolveBackground(ShOverlayMainMenuBackground.RANDOM,
                        ShOverlayMainMenuBackground.END_STONE, 0));
        assertEquals(32, ShOverlayMainMenu.TILE_SIZE);
        assertEquals(0x80000000, ShOverlayMainMenu.BG_OVERLAY_COLOR);
    }

    @Test
    void vanillaLayoutIsLeftAlignedVerticallyCenteredAndIdempotent() {
        int width = 854;
        int height = 480;
        int centerX = width / 2;
        int y0 = height / 4 + 48;
        TestWidget single = new TestWidget(centerX - 100, y0, 200, 20);
        TestWidget multi = new TestWidget(centerX - 100, y0 + 24, 200, 20);
        TestWidget online = new TestWidget(centerX - 100, y0 + 48, 200, 20);
        TestWidget language = new TestWidget(centerX - 124, y0 + 84, 20, 20);
        TestWidget options = new TestWidget(centerX - 100, y0 + 84, 98, 20);
        TestWidget quit = new TestWidget(centerX + 2, y0 + 84, 98, 20);
        TestWidget accessibility = new TestWidget(centerX + 104, y0 + 84, 20, 20);
        List<TestWidget> widgets = List.of(single, multi, online, language, options, quit, accessibility);

        ShOverlayMainMenu.layoutLeftAligned(new ArrayList<>(widgets), height);

        assertTrue(single.x >= 24 && single.x <= 32);
        assertEquals(ShOverlayMainMenu.LEFT_MARGIN, single.x);
        assertEquals(single.x, multi.x);
        assertEquals(single.x, online.x);
        assertEquals(single.x, options.x);
        assertEquals(130, quit.x);
        assertEquals(4, language.x);
        assertEquals(232, accessibility.x);

        int blockHeight = 3 * ShOverlayMainMenu.ROW_SPACING + ShOverlayMainMenu.BUTTON_HEIGHT;
        int expectedTop = (height - blockHeight) / 2;
        assertEquals(expectedTop, single.y);
        assertEquals(expectedTop + 24, multi.y);
        assertEquals(expectedTop + 48, online.y);
        assertEquals(expectedTop + 72, language.y);
        assertEquals(language.y, options.y);
        assertEquals(language.y, quit.y);
        assertEquals(language.y, accessibility.y);

        assertNoOverlap(List.of(language, options, quit, accessibility));

        // Повторное применение на следующих кадрах не должно сдвигать кнопки.
        ShOverlayMainMenu.layoutLeftAligned(new ArrayList<>(widgets), height);
        assertEquals(ShOverlayMainMenu.LEFT_MARGIN, single.x);
        assertEquals(130, quit.x);
        assertEquals(4, language.x);
        assertEquals(232, accessibility.x);
        assertEquals(expectedTop, single.y);
    }

    @Test
    void modMenuClassicButtonFitsWithoutOverlap() {
        int width = 854;
        int height = 480;
        int centerX = width / 2;
        int y0 = height / 4 + 48;
        TestWidget single = new TestWidget(centerX - 100, y0 - 12, 200, 20);
        TestWidget multi = new TestWidget(centerX - 100, y0 + 12, 200, 20);
        TestWidget online = new TestWidget(centerX - 100, y0 + 36, 200, 20);
        TestWidget mods = new TestWidget(centerX - 100, y0 + 60, 200, 20);
        TestWidget language = new TestWidget(centerX - 124, y0 + 96, 20, 20);
        TestWidget options = new TestWidget(centerX - 100, y0 + 96, 98, 20);
        TestWidget quit = new TestWidget(centerX + 2, y0 + 96, 98, 20);
        TestWidget accessibility = new TestWidget(centerX + 104, y0 + 96, 20, 20);
        List<TestWidget> widgets = List.of(single, multi, online, mods, language, options, quit, accessibility);

        ShOverlayMainMenu.layoutLeftAligned(new ArrayList<>(widgets), height);

        int blockHeight = 4 * ShOverlayMainMenu.ROW_SPACING + ShOverlayMainMenu.BUTTON_HEIGHT;
        int expectedTop = (height - blockHeight) / 2;
        assertEquals(expectedTop, single.y);
        assertEquals(expectedTop + 24, multi.y);
        assertEquals(expectedTop + 48, online.y);
        assertEquals(expectedTop + 72, mods.y);
        assertEquals(expectedTop + 96, options.y);
        assertEquals(ShOverlayMainMenu.LEFT_MARGIN, single.x);
        assertEquals(ShOverlayMainMenu.LEFT_MARGIN, mods.x);
        assertNoOverlap(List.of(single, multi, online, mods, language, options, quit, accessibility));
    }

    @Test
    void modMenuShrinkPairsButtonsWithoutOverlap() {
        int width = 854;
        int height = 480;
        int centerX = width / 2;
        int y0 = height / 4 + 48;
        TestWidget single = new TestWidget(centerX - 100, y0, 200, 20);
        TestWidget multi = new TestWidget(centerX - 100, y0 + 24, 200, 20);
        TestWidget online = new TestWidget(centerX - 100, y0 + 48, 98, 20);
        TestWidget mods = new TestWidget(centerX + 2, y0 + 48, 98, 20);
        TestWidget language = new TestWidget(centerX - 124, y0 + 84, 20, 20);
        TestWidget options = new TestWidget(centerX - 100, y0 + 84, 98, 20);
        TestWidget quit = new TestWidget(centerX + 2, y0 + 84, 98, 20);
        TestWidget accessibility = new TestWidget(centerX + 104, y0 + 84, 20, 20);
        List<TestWidget> widgets = List.of(single, multi, online, mods, language, options, quit, accessibility);

        ShOverlayMainMenu.layoutLeftAligned(new ArrayList<>(widgets), height);

        assertEquals(ShOverlayMainMenu.LEFT_MARGIN, online.x);
        assertEquals(ShOverlayMainMenu.LEFT_MARGIN + 98 + 4, mods.x);
        assertEquals(online.y, mods.y);
        assertNoOverlap(List.of(single, multi, online, mods, language, options, quit, accessibility));
    }

    @Test
    void modMenuIconSitsRightOfOnlineButtonWithoutOverlap() {
        int width = 854;
        int height = 480;
        int centerX = width / 2;
        int y0 = height / 4 + 48;
        TestWidget single = new TestWidget(centerX - 100, y0, 200, 20);
        TestWidget multi = new TestWidget(centerX - 100, y0 + 24, 200, 20);
        TestWidget online = new TestWidget(centerX - 100, y0 + 48, 200, 20);
        TestWidget modsIcon = new TestWidget(centerX + 104, y0 + 48, 20, 20);
        TestWidget language = new TestWidget(centerX - 124, y0 + 84, 20, 20);
        TestWidget options = new TestWidget(centerX - 100, y0 + 84, 98, 20);
        TestWidget quit = new TestWidget(centerX + 2, y0 + 84, 98, 20);
        TestWidget accessibility = new TestWidget(centerX + 104, y0 + 84, 20, 20);
        List<TestWidget> widgets = List.of(single, multi, online, modsIcon, language, options, quit, accessibility);

        ShOverlayMainMenu.layoutLeftAligned(new ArrayList<>(widgets), height);

        assertEquals(ShOverlayMainMenu.LEFT_MARGIN, online.x);
        assertEquals(online.x + online.width + 8, modsIcon.x);
        assertEquals(online.y, modsIcon.y);
        assertNoOverlap(List.of(single, multi, online, modsIcon, language, options, quit, accessibility));
    }

    @Test
    void multipleFullButtonsAndSideSquaresDoNotOverlapAndStayIdempotent() {
        int height = 480;
        int y0 = 100;
        TestWidget full1 = new TestWidget(100, y0, 200, 20);
        TestWidget full2 = new TestWidget(100, y0, 200, 20);
        TestWidget left1 = new TestWidget(76, y0, 20, 20);
        TestWidget left2 = new TestWidget(76, y0, 20, 20);
        TestWidget right1 = new TestWidget(304, y0, 20, 20);
        TestWidget right2 = new TestWidget(304, y0, 20, 20);
        List<TestWidget> widgets = List.of(full1, full2, left1, left2, right1, right2);

        ShOverlayMainMenu.layoutLeftAligned(new ArrayList<>(widgets), height);
        assertNoOverlap(widgets);
        assertEquals(ShOverlayMainMenu.LEFT_MARGIN, full1.x);
        assertEquals(ShOverlayMainMenu.LEFT_MARGIN, full2.x);
        assertEquals(full1.y + ShOverlayMainMenu.ROW_SPACING, full2.y);
        assertTrue(right2.x > right1.x);

        int full1X = full1.x;
        int full1Y = full1.y;
        int full2X = full2.x;
        int full2Y = full2.y;
        int left1X = left1.x;
        int left1Y = left1.y;
        int left2X = left2.x;
        int left2Y = left2.y;
        int right1X = right1.x;
        int right1Y = right1.y;
        int right2X = right2.x;
        int right2Y = right2.y;

        ShOverlayMainMenu.layoutLeftAligned(new ArrayList<>(widgets), height);
        assertNoOverlap(widgets);
        assertEquals(full1X, full1.x);
        assertEquals(full1Y, full1.y);
        assertEquals(full2X, full2.x);
        assertEquals(full2Y, full2.y);
        assertEquals(left1X, left1.x);
        assertEquals(left1Y, left1.y);
        assertEquals(left2X, left2.x);
        assertEquals(left2Y, left2.y);
        assertEquals(right1X, right1.x);
        assertEquals(right1Y, right1.y);
        assertEquals(right2X, right2.x);
        assertEquals(right2Y, right2.y);
    }

    @Test
    void multipleSquareButtonsAroundHalfRowDoNotOverlapAndStayIdempotent() {
        int height = 480;
        int y0 = 100;
        TestWidget language1 = new TestWidget(76, y0, 20, 20);
        TestWidget language2 = new TestWidget(76, y0, 20, 20);
        TestWidget options = new TestWidget(100, y0, 98, 20);
        TestWidget quit = new TestWidget(202, y0, 98, 20);
        TestWidget accessibility1 = new TestWidget(304, y0, 20, 20);
        TestWidget accessibility2 = new TestWidget(304, y0, 20, 20);
        List<TestWidget> widgets = List.of(
                language1, language2, options, quit, accessibility1, accessibility2);

        ShOverlayMainMenu.layoutLeftAligned(new ArrayList<>(widgets), height);
        assertNoOverlap(widgets);
        assertTrue(accessibility2.x > accessibility1.x);
        assertEquals(ShOverlayMainMenu.LEFT_MARGIN, options.x);

        int[] before = widgets.stream()
                .flatMapToInt(w -> java.util.stream.IntStream.of(w.x, w.y))
                .toArray();
        ShOverlayMainMenu.layoutLeftAligned(new ArrayList<>(widgets), height);
        assertNoOverlap(widgets);
        int[] after = widgets.stream()
                .flatMapToInt(w -> java.util.stream.IntStream.of(w.x, w.y))
                .toArray();
        org.junit.jupiter.api.Assertions.assertArrayEquals(before, after);
    }

    private static void assertNoOverlap(List<? extends TestWidget> widgets) {
        for (int i = 0; i < widgets.size(); i++) {
            TestWidget a = widgets.get(i);
            for (int j = i + 1; j < widgets.size(); j++) {
                TestWidget b = widgets.get(j);
                boolean horizontalOverlap = a.x < b.x + b.width && b.x < a.x + a.width;
                boolean verticalOverlap = a.y < b.y + b.height && b.y < a.y + a.height;
                assertFalse(horizontalOverlap && verticalOverlap,
                        "Widgets overlap: " + a + " and " + b);
            }
        }
    }
}
