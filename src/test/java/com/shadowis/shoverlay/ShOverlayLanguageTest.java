package com.shadowis.shoverlay;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShOverlayLanguageTest {
    @Test
    void togglesBetweenRussianAndEnglishCodes() {
        assertEquals("en_us", ShOverlayLanguage.toggleLanguageCode("ru_ru"));
        assertEquals("ru_ru", ShOverlayLanguage.toggleLanguageCode("en_us"));
        assertEquals("en_us", ShOverlayLanguage.toggleLanguageCode("RU_RU"));
        assertEquals("ru_ru", ShOverlayLanguage.toggleLanguageCode("EN_US"));
    }

    @Test
    void treatsRussianRegionalVariantsAsRussian() {
        assertTrue(ShOverlayLanguage.isRussian("ru_ru"));
        assertTrue(ShOverlayLanguage.isRussian("ru_by"));
        assertTrue(ShOverlayLanguage.isRussian("ru-RU"));
        assertEquals("en_us", ShOverlayLanguage.toggleLanguageCode("ru_by"));
        assertEquals("ru_ru", ShOverlayLanguage.normalizeLanguageCode("ru_by"));
    }

    @Test
    void handlesMissingAndOtherLanguagesSafely() {
        assertFalse(ShOverlayLanguage.isRussian(null));
        assertFalse(ShOverlayLanguage.isRussian(""));
        assertFalse(ShOverlayLanguage.isRussian("en_us"));
        assertFalse(ShOverlayLanguage.isRussian("de_de"));
        assertEquals("en_us", ShOverlayLanguage.normalizeLanguageCode(null));
        assertEquals("en_us", ShOverlayLanguage.normalizeLanguageCode("de_de"));
        assertEquals("ru_ru", ShOverlayLanguage.toggleLanguageCode(null));
        assertEquals("ru_ru", ShOverlayLanguage.toggleLanguageCode("de_de"));
    }

    @Test
    void mapsCodesToSupportedOptions() {
        assertEquals(ShOverlayLanguage.Option.RUSSIAN, ShOverlayLanguage.Option.fromCode("ru_ru"));
        assertEquals(ShOverlayLanguage.Option.RUSSIAN, ShOverlayLanguage.Option.fromCode("ru_ua"));
        assertEquals(ShOverlayLanguage.Option.ENGLISH, ShOverlayLanguage.Option.fromCode("en_us"));
        assertEquals(ShOverlayLanguage.Option.ENGLISH, ShOverlayLanguage.Option.fromCode("de_de"));
        assertEquals(ShOverlayLanguage.Option.ENGLISH, ShOverlayLanguage.Option.fromCode(null));
        assertEquals("ru_ru", ShOverlayLanguage.Option.RUSSIAN.code());
        assertEquals("en_us", ShOverlayLanguage.Option.ENGLISH.code());
    }
}
