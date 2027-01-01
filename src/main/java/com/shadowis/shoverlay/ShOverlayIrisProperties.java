package com.shadowis.shoverlay;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Чистая логика правки {@code config/iris.properties}: обновляет/добавляет ключи
 * {@code enableShaders} и {@code shaderPack}, сохраняя комментарии, остальные ключи,
 * порядок строк и переводы строк (LF/CRLF). Не зависит от Minecraft/Fabric,
 * покрывается JUnit 5-тестами.
 */
public final class ShOverlayIrisProperties {
    static final String ENABLE_SHADERS_KEY = "enableShaders";
    static final String SHADER_PACK_KEY = "shaderPack";

    private static final Pattern ENABLE_SHADERS_LINE =
            Pattern.compile("^\\s*enableShaders\\s*=.*$");
    private static final Pattern SHADER_PACK_LINE =
            Pattern.compile("^\\s*shaderPack\\s*=.*$");

    private ShOverlayIrisProperties() {
    }

    /**
     * Возвращает обновлённый текст {@code iris.properties}.
     * {@code enableShaders} выставляется всегда; {@code shaderPack} обновляется,
     * только если передан непустой пак (иначе текущее значение остаётся как есть).
     */
    public static String withSettings(String propertiesText, boolean shadersEnabled, String shaderPack) {
        String text = propertiesText == null ? "" : propertiesText;
        String newline = ShOverlayXaeroProfile.detectNewline(text);
        boolean trailingNewline = ShOverlayXaeroProfile.endsWithNewline(text);
        List<String> lines = ShOverlayXaeroProfile.splitLines(text);

        String enableLine = ENABLE_SHADERS_KEY + "=" + shadersEnabled;
        boolean enableFound = false;
        for (int i = 0; i < lines.size(); i++) {
            if (!enableFound && ENABLE_SHADERS_LINE.matcher(lines.get(i)).matches()) {
                lines.set(i, enableLine);
                enableFound = true;
            }
        }
        if (!enableFound) {
            lines.add(enableLine);
        }

        String pack = shaderPack == null ? "" : shaderPack.trim();
        if (!pack.isEmpty()) {
            String packLine = SHADER_PACK_KEY + "=" + pack;
            boolean packFound = false;
            for (int i = 0; i < lines.size(); i++) {
                if (!packFound && SHADER_PACK_LINE.matcher(lines.get(i)).matches()) {
                    lines.set(i, packLine);
                    packFound = true;
                }
            }
            if (!packFound) {
                lines.add(packLine);
            }
        }

        if (text.isEmpty()) {
            trailingNewline = true;
        }
        return ShOverlayXaeroProfile.joinLines(new ArrayList<>(lines), newline, trailingNewline);
    }
}
