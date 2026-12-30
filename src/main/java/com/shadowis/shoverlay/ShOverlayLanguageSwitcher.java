package com.shadowis.shoverlay;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.resources.language.LanguageManager;

/**
 * Безопасное переключение языка Minecraft штатным механизмом, как в ванильном
 * {@code LanguageSelectScreen}: обновляются {@code options.languageCode} и
 * {@link LanguageManager#setSelected(String)}, настройки сохраняются через {@link Options#save()},
 * после чего запускается штатная перезагрузка ресурсов {@link Minecraft#reloadResourcePacks()}.
 * <p>
 * Никакие кэши модов (FerriteCore, ImmediatelyFast, Resourcify и др.) не изменяются напрямую —
 * они обновляются самими хуками этих модов во время стандартной перезагрузки ресурсов.
 * Resourcify перехватывает штатную перезагрузку ресурсов Minecraft, поэтому быстрый
 * переключатель языка RU / EN работает с ним без конфликтов и лишних перезапусков игры.
 */
public final class ShOverlayLanguageSwitcher {
    private ShOverlayLanguageSwitcher() {
    }

    /** Переключает язык между русским ({@code ru_ru}) и английским ({@code en_us}). */
    public static boolean toggle(Minecraft client) {
        if (client == null || client.options == null) {
            return false;
        }
        String current = currentLanguageCode(client);
        return setLanguage(client, ShOverlayLanguage.toggleLanguageCode(current));
    }

    /**
     * Устанавливает поддерживаемый язык ({@code ru_ru} или {@code en_us}) штатным механизмом Minecraft.
     * Если язык уже выбран, перезагрузка ресурсов не запускается.
     */
    public static boolean setLanguage(Minecraft client, String requestedCode) {
        if (client == null || client.options == null) {
            return false;
        }
        String target = ShOverlayLanguage.normalizeLanguageCode(requestedCode);
        Options options = client.options;
        LanguageManager languageManager = client.getLanguageManager();
        boolean alreadySelected = target.equals(options.languageCode)
                && (languageManager == null || target.equals(languageManager.getSelected()));
        if (alreadySelected) {
            return false;
        }

        if (languageManager != null) {
            languageManager.setSelected(target);
        }
        options.languageCode = target;
        options.save();
        client.reloadResourcePacks();
        ShOverlay.LOGGER.info("Switched Minecraft language to {} via standard resource reload.", target);
        return true;
    }

    /** Текущий код языка Minecraft с запасным значением {@code en_us}. */
    public static String currentLanguageCode(Minecraft client) {
        if (client == null) {
            return ShOverlayLanguage.ENGLISH_CODE;
        }
        LanguageManager languageManager = client.getLanguageManager();
        if (languageManager != null && languageManager.getSelected() != null) {
            return languageManager.getSelected();
        }
        if (client.options != null && client.options.languageCode != null) {
            return client.options.languageCode;
        }
        return ShOverlayLanguage.ENGLISH_CODE;
    }
}
