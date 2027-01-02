package com.shadowis.shoverlay;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShOverlayLangSyncTest {
    private static final Path LANG_DIR = Path.of("src/main/resources/assets/shoverlay/lang");
    private static final Pattern KEY_PATTERN = Pattern.compile("^\\s*\"([^\"]+)\"\\s*:", Pattern.MULTILINE);

    private static Set<String> keys(String fileName) throws IOException {
        String json = Files.readString(LANG_DIR.resolve(fileName), StandardCharsets.UTF_8);
        Set<String> keys = new TreeSet<>();
        Matcher matcher = KEY_PATTERN.matcher(json);
        while (matcher.find()) {
            keys.add(matcher.group(1));
        }
        return keys;
    }

    @Test
    void russianAndEnglishLocalizationsHaveIdenticalKeys() throws IOException {
        Set<String> ru = keys("ru_ru.json");
        Set<String> en = keys("en_us.json");
        assertTrue(ru.size() > 100);
        assertEquals(en, ru);
    }

    @Test
    void newTwoColumnSettingsKeysExistInBothLocales() throws IOException {
        Set<String> ru = keys("ru_ru.json");
        Set<String> en = keys("en_us.json");
        String[] required = {
                "shoverlay.tab.widgets",
                "shoverlay.tab.appearance",
                "shoverlay.tab.graphics",
                "shoverlay.tab.main_menu",
                "shoverlay.tab.integrations",
                "shoverlay.tab.about",
                "shoverlay.config.editHud",
                "shoverlay.option.layout_profile",
                "shoverlay.about.versionLabel",
                "shoverlay.about.authorLabel",
                "shoverlay.option.compact_labels",
                "shoverlay.option.compact_labels.tooltip",
                "shoverlay.option.hide_hud_on_ok_zoomer",
                "shoverlay.option.hide_hud_on_ok_zoomer.tooltip",
                "shoverlay.option.hide_hud_on_zoomify",
                "shoverlay.option.hide_hud_on_zoomify.tooltip",
                "shoverlay.option.night_vision",
                "shoverlay.option.night_vision.tooltip"
        };
        for (String key : required) {
            assertTrue(ru.contains(key), "ru_ru.json is missing " + key);
            assertTrue(en.contains(key), "en_us.json is missing " + key);
        }
    }

    @Test
    void compactLabelsTranslationsArePresentAndNonEmptyInBothLocales() throws IOException {
        String[][] keys = {
                {"shoverlay.option.compact_labels", "Компактные подписи", "Compact labels"},
                {"shoverlay.option.compact_labels.tooltip", "приглушённым серым", "muted gray"}
        };
        for (String[] entry : keys) {
            String ru = Files.readString(LANG_DIR.resolve("ru_ru.json"), StandardCharsets.UTF_8);
            String en = Files.readString(LANG_DIR.resolve("en_us.json"), StandardCharsets.UTF_8);
            assertTrue(ru.contains("\"" + entry[0] + "\""), "ru_ru.json is missing " + entry[0]);
            assertTrue(en.contains("\"" + entry[0] + "\""), "en_us.json is missing " + entry[0]);
            assertTrue(ru.contains(entry[1]), "ru_ru.json should contain " + entry[1]);
            assertTrue(en.contains(entry[2]), "en_us.json should contain " + entry[2]);
        }
    }

    @Test
    void mainMenuTranslationsArePresentInBothLocales() throws IOException {
        Set<String> ru = keys("ru_ru.json");
        Set<String> en = keys("en_us.json");
        String[] required = {
                "shoverlay.option.main_menu_enabled",
                "shoverlay.option.main_menu_enabled.tooltip",
                "shoverlay.option.main_menu_left_align_buttons",
                "shoverlay.option.main_menu_left_align_buttons.tooltip",
                "shoverlay.option.main_menu_hide_logo",
                "shoverlay.option.main_menu_hide_logo.tooltip",
                "shoverlay.option.main_menu_hide_splash",
                "shoverlay.option.main_menu_hide_splash.tooltip",
                "shoverlay.option.main_menu_hide_version",
                "shoverlay.option.main_menu_hide_version.tooltip",
                "shoverlay.option.main_menu_hide_copyright",
                "shoverlay.option.main_menu_hide_copyright.tooltip",
                "shoverlay.option.main_menu_hide_realms",
                "shoverlay.option.main_menu_hide_realms.tooltip",
                "shoverlay.option.main_menu_block_background",
                "shoverlay.option.main_menu_block_background.tooltip",
                "shoverlay.main_menu.block.random",
                "shoverlay.main_menu.block.dirt",
                "shoverlay.main_menu.block.cobblestone",
                "shoverlay.main_menu.block.end_stone",
                "shoverlay.main_menu.block.netherrack",
                "shoverlay.main_menu.block.vanilla"
        };
        for (String key : required) {
            assertTrue(ru.contains(key), "ru_ru.json is missing " + key);
            assertTrue(en.contains(key), "en_us.json is missing " + key);
        }
        String ruText = Files.readString(LANG_DIR.resolve("ru_ru.json"), StandardCharsets.UTF_8);
        String enText = Files.readString(LANG_DIR.resolve("en_us.json"), StandardCharsets.UTF_8);
        assertTrue(ruText.contains("Настройка главного меню"));
        assertTrue(enText.contains("Main menu customization"));
        assertTrue(ruText.contains("Ванильная панорама"));
        assertTrue(enText.contains("Vanilla panorama"));
        assertTrue(ruText.contains("Скрыть сплэш"));
        assertTrue(enText.contains("Hide splash"));
        assertTrue(ruText.contains("Скрыть версию и загрузчик"));
        assertTrue(enText.contains("Hide version and loader"));
        assertTrue(ruText.contains("Скрыть уведомление об авторских правах"));
        assertTrue(enText.contains("Hide copyright notice"));
        assertTrue(ruText.contains("Скрыть кнопку Realms"));
        assertTrue(enText.contains("Hide Realms button"));
    }

    @Test
    void aboutTabNoLongerHasIntegrationListAndReadmeKeepsIt() throws IOException {
        Set<String> ru = keys("ru_ru.json");
        Set<String> en = keys("en_us.json");
        String[] removed = {
                "shoverlay.about.description",
                "shoverlay.about.integrations",
                "shoverlay.about.status.installed",
                "shoverlay.about.status.missing",
                "shoverlay.about.integration.installed",
                "shoverlay.about.integration.missing"
        };
        for (String key : removed) {
            assertFalse(ru.contains(key), "ru_ru.json should not contain " + key);
            assertFalse(en.contains(key), "en_us.json should not contain " + key);
        }

        String[] mods = {
                "Sodium", "Lithium", "FerriteCore", "EntityCulling", "ZakoOpt",
                "ImmediatelyFast", "Mod Menu", "Placeholder API", "Ok Zoomer",
                "Zoomify", "AppleSkin", "Iris Shaders", "Xaero's Minimap",
                "Resourcify", "Just Enough Items", "MezzConfig", "Fabric Language Kotlin"
        };
        String ruReadme = Files.readString(Path.of("README.md"), StandardCharsets.UTF_8);
        String enReadme = Files.readString(Path.of("README.en.md"), StandardCharsets.UTF_8);
        for (String mod : mods) {
            assertTrue(ruReadme.contains(mod), "README.md should list " + mod);
            assertTrue(enReadme.contains(mod), "README.en.md should list " + mod);
        }
    }

    @Test
    void nightVisionTranslationsArePresentAndNonEmptyInBothLocales() throws IOException {
        String[][] keys = {
                {"shoverlay.option.night_vision",
                        "Ночное зрение (клиентское)",
                        "Client-side night vision"},
                {"shoverlay.option.night_vision.tooltip",
                        "без изменения гаммы",
                        "without changing gamma"}
        };
        for (String[] entry : keys) {
            String ru = Files.readString(LANG_DIR.resolve("ru_ru.json"), StandardCharsets.UTF_8);
            String en = Files.readString(LANG_DIR.resolve("en_us.json"), StandardCharsets.UTF_8);
            assertTrue(ru.contains("\"" + entry[0] + "\""), "ru_ru.json is missing " + entry[0]);
            assertTrue(en.contains("\"" + entry[0] + "\""), "en_us.json is missing " + entry[0]);
            assertTrue(ru.contains(entry[1]), "ru_ru.json should contain " + entry[1]);
            assertTrue(en.contains(entry[2]), "en_us.json should contain " + entry[2]);
        }
    }

    @Test
    void toggleHudKeyTranslationIsPresentInBothLocales() throws IOException {
        String ru = Files.readString(LANG_DIR.resolve("ru_ru.json"), StandardCharsets.UTF_8);
        String en = Files.readString(LANG_DIR.resolve("en_us.json"), StandardCharsets.UTF_8);
        String key = "key.shoverlay.toggle_hud";
        assertTrue(ru.contains("\"" + key + "\""), "ru_ru.json is missing " + key);
        assertTrue(en.contains("\"" + key + "\""), "en_us.json is missing " + key);
        assertTrue(ru.contains("Скрыть или показать HUD ShOverlay"));
        assertTrue(en.contains("Hide or show the ShOverlay HUD"));
    }

    @Test
    void okZoomerTranslationsArePresentAndNonEmptyInBothLocales() throws IOException {
        String[][] keys = {
                {"shoverlay.option.hide_hud_on_ok_zoomer",
                        "Скрывать HUD при зуме (Ok Zoomer)",
                        "Hide HUD while zooming (Ok Zoomer)"},
                {"shoverlay.option.hide_hud_on_ok_zoomer.tooltip",
                        "безопасной рефлексией",
                        "safe cached reflection"}
        };
        for (String[] entry : keys) {
            String ru = Files.readString(LANG_DIR.resolve("ru_ru.json"), StandardCharsets.UTF_8);
            String en = Files.readString(LANG_DIR.resolve("en_us.json"), StandardCharsets.UTF_8);
            assertTrue(ru.contains("\"" + entry[0] + "\""), "ru_ru.json is missing " + entry[0]);
            assertTrue(en.contains("\"" + entry[0] + "\""), "en_us.json is missing " + entry[0]);
            assertTrue(ru.contains(entry[1]), "ru_ru.json should contain " + entry[1]);
            assertTrue(en.contains(entry[2]), "en_us.json should contain " + entry[2]);
        }
    }

    @Test
    void integrationTranslationsArePresentInBothLocales() throws IOException {
        Set<String> ru = keys("ru_ru.json");
        Set<String> en = keys("en_us.json");
        String[] required = {
                "shoverlay.page.main_menu",
                "shoverlay.page.integrations",
                "shoverlay.integration.iris",
                "shoverlay.integration.not_installed",
                "shoverlay.integration.iris_applied",
                "shoverlay.integration.iris_applied_restart",
                "shoverlay.integration.iris_failed",
                "shoverlay.integration.iris_not_installed",
                "shoverlay.option.iris_auto_apply",
                "shoverlay.option.iris_auto_apply.tooltip",
                "shoverlay.option.iris_shaders_enabled",
                "shoverlay.option.iris_shaders_enabled.tooltip",
                "shoverlay.option.iris_shader_pack",
                "shoverlay.option.iris_shader_pack.tooltip",
                "shoverlay.option.iris_apply",
                "shoverlay.option.iris_apply.tooltip",
                "shoverlay.option.integrations_open_settings",
                "shoverlay.option.integrations_open_settings.tooltip",
                "shoverlay.option.shader_pack_unchanged",
                "shoverlay.config.result"
        };
        for (String key : required) {
            assertTrue(ru.contains(key), "ru_ru.json is missing " + key);
            assertTrue(en.contains(key), "en_us.json is missing " + key);
        }
        String[] removed = {
                "shoverlay.integration.xaero",
                "shoverlay.integration.xaero_applied",
                "shoverlay.integration.xaero_failed",
                "shoverlay.integration.xaero_not_installed",
                "shoverlay.option.xaero_apply_preset",
                "shoverlay.option.xaero_apply_preset.tooltip",
                "shoverlay.page.experimental",
                "shoverlay.config.profileButton"
        };
        for (String key : removed) {
            assertFalse(ru.contains(key), "ru_ru.json should not contain " + key);
            assertFalse(en.contains(key), "en_us.json should not contain " + key);
        }
    }

    @Test
    void interfaceTweaksTranslationsArePresentInBothLocales() throws IOException {
        Set<String> ru = keys("ru_ru.json");
        Set<String> en = keys("en_us.json");
        String[] required = {
                "shoverlay.option.hide_options_extra_buttons",
                "shoverlay.option.hide_options_extra_buttons.tooltip",
                "shoverlay.option.skip_world_backup_prompt",
                "shoverlay.option.skip_world_backup_prompt.tooltip",
                "shoverlay.option.hide_builtin_resource_packs",
                "shoverlay.option.hide_builtin_resource_packs.tooltip",
                "shoverlay.option.hide_incompatible_pack_highlight",
                "shoverlay.option.hide_incompatible_pack_highlight.tooltip",
                "shoverlay.option.remove_narrator",
                "shoverlay.option.remove_narrator.tooltip"
        };
        for (String key : required) {
            assertTrue(ru.contains(key), "ru_ru.json is missing " + key);
            assertTrue(en.contains(key), "en_us.json is missing " + key);
        }
        String ruText = Files.readString(LANG_DIR.resolve("ru_ru.json"), StandardCharsets.UTF_8);
        String enText = Files.readString(LANG_DIR.resolve("en_us.json"), StandardCharsets.UTF_8);
        assertTrue(ruText.contains("Пропускать меню бэкапа при входе в мир"));
        assertTrue(enText.contains("Skip backup prompt when joining a world"));
        assertTrue(ruText.contains("Скрыть встроенные ресурспаки"));
        assertTrue(enText.contains("Hide built-in resource packs"));
        assertTrue(ruText.contains("Скрыть предупреждения несовместимых паков"));
        assertTrue(enText.contains("Hide warnings for incompatible packs"));
        assertTrue(ruText.contains("Полностью отключить диктора"));
        assertTrue(enText.contains("Completely remove Narrator"));
    }

    @Test
    void newItemCounterTranslationsArePresentInBothLocales() throws IOException {
        Set<String> ru = keys("ru_ru.json");
        Set<String> en = keys("en_us.json");
        String[] required = {
                "shoverlay.counter.enderPearls",
                "shoverlay.counter.fireworks",
                "shoverlay.counter.goldenCarrots"
        };
        for (String key : required) {
            assertTrue(ru.contains(key), "ru_ru.json is missing " + key);
            assertTrue(en.contains(key), "en_us.json is missing " + key);
        }
        String ruText = Files.readString(LANG_DIR.resolve("ru_ru.json"), StandardCharsets.UTF_8);
        String enText = Files.readString(LANG_DIR.resolve("en_us.json"), StandardCharsets.UTF_8);
        assertTrue(ruText.contains("Эндер-жемчуг"));
        assertTrue(ruText.contains("Фейерверки"));
        assertTrue(ruText.contains("Золотые морковки"));
        assertTrue(enText.contains("Ender pearls"));
        assertTrue(enText.contains("Fireworks"));
        assertTrue(enText.contains("Golden carrots"));
    }

    @Test
    void referenceOverlayTranslationsArePresentInBothLocales() throws IOException {
        Set<String> ru = keys("ru_ru.json");
        Set<String> en = keys("en_us.json");
        String[] required = {
                "shoverlay.tab.reference",
                "shoverlay.tab.experimental",
                "key.shoverlay.toggle_reference",
                "shoverlay.option.reference_enabled",
                "shoverlay.option.reference_source",
                "shoverlay.option.reference_status",
                "shoverlay.option.reference_dimensions",
                "shoverlay.option.reference_scale",
                "shoverlay.option.reference_opacity",
                "shoverlay.option.reference_mirror",
                "shoverlay.option.reference_video_paused",
                "shoverlay.option.reference_video_loop",
                "shoverlay.option.reference_video_position",
                "shoverlay.option.reference_reset_position",
                "shoverlay.reference.source.title",
                "shoverlay.reference.source.subtitle",
                "shoverlay.reference.source.hint",
                "shoverlay.reference.source.apply",
                "shoverlay.reference.source.clear",
                "shoverlay.reference.source.none",
                "shoverlay.reference.source.help1",
                "shoverlay.reference.source.help2",
                "shoverlay.reference.source.help3",
                "shoverlay.reference.formats",
                "shoverlay.reference.formats_hint",
                "shoverlay.reference.drop_hint",
                "shoverlay.reference.drop_hint_value",
                "shoverlay.experimental.source.title",
                "shoverlay.experimental.source.subtitle",
                "shoverlay.experimental.source.hint",
                "shoverlay.experimental.source.help1",
                "shoverlay.experimental.source.help2",
                "shoverlay.experimental.source.help3",
                "shoverlay.experimental.formats_label",
                "shoverlay.experimental.formats_value",
                "shoverlay.experimental.volume_label",
                "shoverlay.experimental.volume_value",
                "shoverlay.experimental.settings_label",
                "shoverlay.experimental.settings_value",
                "shoverlay.experimental.drop_hint_value",
                "shoverlay.reference.status.idle",
                "shoverlay.reference.status.loading",
                "shoverlay.reference.status.ready_image",
                "shoverlay.reference.status.ready_gif",
                "shoverlay.reference.status.ready_video",
                "shoverlay.reference.error.unsupported",
                "shoverlay.reference.error.image_only",
                "shoverlay.reference.error.image_required",
                "shoverlay.experimental.error.video_only",
                "shoverlay.experimental.error.video_required",
                "shoverlay.reference.error.webp",
                "shoverlay.reference.error.video_url",
                "shoverlay.reference.error.not_found",
                "shoverlay.reference.error.io",
                "shoverlay.reference.error.http",
                "shoverlay.reference.error.invalid_image",
                "shoverlay.reference.error.no_image",
                "shoverlay.reference.error.gif_too_large",
                "shoverlay.reference.error.too_large",
                "shoverlay.reference.error.video_codec",
                "shoverlay.reference.error.video"
        };
        for (String key : required) {
            assertTrue(ru.contains(key), "ru_ru.json is missing " + key);
            assertTrue(en.contains(key), "en_us.json is missing " + key);
        }
        String enText = Files.readString(LANG_DIR.resolve("en_us.json"), StandardCharsets.UTF_8);
        assertTrue(enText.contains("MP4 (H.264)"));
        assertTrue(enText.contains("WebP is not supported"));
        assertTrue(enText.contains("Show or hide the reference overlay"));
    }

    @Test
    void zoomifyTranslationsArePresentAndNonEmptyInBothLocales() throws IOException {
        String[][] keys = {
                {"shoverlay.option.hide_hud_on_zoomify",
                        "Скрывать HUD при зуме (Zoomify)",
                        "Hide HUD while zooming (Zoomify)"},
                {"shoverlay.option.hide_hud_on_zoomify.tooltip",
                        "основной или дополнительный зум Zoomify",
                        "Zoomify's primary or secondary zoom"}
        };
        for (String[] entry : keys) {
            String ru = Files.readString(LANG_DIR.resolve("ru_ru.json"), StandardCharsets.UTF_8);
            String en = Files.readString(LANG_DIR.resolve("en_us.json"), StandardCharsets.UTF_8);
            assertTrue(ru.contains("\"" + entry[0] + "\""), "ru_ru.json is missing " + entry[0]);
            assertTrue(en.contains("\"" + entry[0] + "\""), "en_us.json is missing " + entry[0]);
            assertTrue(ru.contains(entry[1]), "ru_ru.json should contain " + entry[1]);
            assertTrue(en.contains(entry[2]), "en_us.json should contain " + entry[2]);
        }

        String ru = Files.readString(LANG_DIR.resolve("ru_ru.json"), StandardCharsets.UTF_8);
        String en = Files.readString(LANG_DIR.resolve("en_us.json"), StandardCharsets.UTF_8);
        assertTrue(ru.contains("Xaero's Minimap"), "ru_ru.json zoom tooltips should mention Xaero's Minimap");
        assertTrue(en.contains("Xaero's Minimap"), "en_us.json zoom tooltips should mention Xaero's Minimap");
    }
}
