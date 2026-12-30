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
                "shoverlay.tab.about",
                "shoverlay.config.editHud",
                "shoverlay.config.profileButton",
                "shoverlay.about.versionLabel",
                "shoverlay.about.status.missing"
        };
        for (String key : required) {
            assertTrue(ru.contains(key), "ru_ru.json is missing " + key);
            assertTrue(en.contains(key), "en_us.json is missing " + key);
        }
    }
}
