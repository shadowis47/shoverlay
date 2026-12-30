package com.shadowis.shoverlay;

import java.util.Locale;

/**
 * Чистая логика переключения языка игры между русским ({@code ru_ru}) и английским ({@code en_us}).
 * Без зависимостей от Minecraft/Fabric, чтобы её можно было проверить JUnit 5-тестами.
 */
public final class ShOverlayLanguage {
    public static final String RUSSIAN_CODE = "ru_ru";
    public static final String ENGLISH_CODE = "en_us";

    /** Поддерживаемые языки переключателя и ключи их локализованных названий. */
    public enum Option {
        RUSSIAN(RUSSIAN_CODE, "shoverlay.language.russian"),
        ENGLISH(ENGLISH_CODE, "shoverlay.language.english");

        private final String code;
        private final String translationKey;

        Option(String code, String translationKey) {
            this.code = code;
            this.translationKey = translationKey;
        }

        public String code() {
            return this.code;
        }

        public String translationKey() {
            return this.translationKey;
        }

        public static Option fromCode(String languageCode) {
            return ShOverlayLanguage.isRussian(languageCode) ? RUSSIAN : ENGLISH;
        }
    }

    private ShOverlayLanguage() {
    }

    /** Определяет, является ли код языка русским (включая региональные варианты вроде {@code ru_by}). */
    public static boolean isRussian(String languageCode) {
        if (languageCode == null || languageCode.isBlank()) {
            return false;
        }
        String normalized = languageCode.trim().toLowerCase(Locale.ROOT);
        return normalized.equals(RUSSIAN_CODE)
                || normalized.equals("ru")
                || normalized.startsWith("ru_")
                || normalized.startsWith("ru-");
    }

    /** Приводит код языка к одному из поддерживаемых переключателем: {@code ru_ru} или {@code en_us}. */
    public static String normalizeLanguageCode(String languageCode) {
        return isRussian(languageCode) ? RUSSIAN_CODE : ENGLISH_CODE;
    }

    /**
     * Возвращает следующий язык переключателя: {@code ru_ru} -> {@code en_us}, {@code en_us} -> {@code ru_ru}.
     * Для отсутствующего или неизвестного кода возвращается {@code ru_ru}.
     */
    public static String toggleLanguageCode(String currentCode) {
        return isRussian(currentCode) ? ENGLISH_CODE : RUSSIAN_CODE;
    }
}
