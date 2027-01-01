package com.shadowis.shoverlay;

import java.util.Set;

/**
 * Чистая логика скрытия элементов ванильного интерфейса: какие кнопки
 * экрана настроек убирать, какие встроенные ресурспаки скрывать из списка
 * «Доступные» и какую заливку несовместимого пака считать красной подсветкой.
 * Не зависит от Minecraft/Fabric, поэтому проверяется JUnit 5-тестами.
 */
public final class ShOverlayInterfaceTweaks {
    /** Цвет ванильной заливки несовместимого ресурспака в TransferableSelectionList.PackEntry. */
    public static final int INCOMPATIBLE_PACK_HIGHLIGHT_COLOR = -8978432;

    private static final Set<String> HIDDEN_OPTIONS_KEYS = Set.of(
            "options.telemetry",
            "options.credits_and_attribution"
    );

    private static final Set<String> HIDDEN_BUILTIN_PACK_IDS = Set.of(
            "high_contrast",
            "programmer_art"
    );

    private ShOverlayInterfaceTweaks() {
    }

    /** Убирать ли кнопку экрана настроек с указанным ключом перевода. */
    public static boolean shouldHideOptionsButton(String translationKey) {
        return translationKey != null && HIDDEN_OPTIONS_KEYS.contains(translationKey);
    }

    /** Скрывать ли встроенный ресурспак с указанным id из списка «Доступные». */
    public static boolean isHiddenBuiltInPack(String packId) {
        return packId != null && HIDDEN_BUILTIN_PACK_IDS.contains(packId);
    }

    /** Является ли цвет ванильной красной подсветкой несовместимого пака. */
    public static boolean isIncompatiblePackHighlight(int color) {
        return color == INCOMPATIBLE_PACK_HIGHLIGHT_COLOR;
    }

    /**
     * Пропускать ли ванильное подтверждение выбора несовместимого ресурспака.
     * Срабатывает только при включённой опции и только для несовместимых паков.
     */
    public static boolean shouldSkipIncompatiblePackConfirmation(boolean optionEnabled, boolean compatible) {
        return optionEnabled && !compatible;
    }
}
