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
        String newline = detectNewline(text);
        boolean trailingNewline = endsWithNewline(text);
        List<String> lines = splitLines(text);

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
        return joinLines(new ArrayList<>(lines), newline, trailingNewline);
    }

    static String detectNewline(String text) {
        int crlf = text.indexOf("\r\n");
        int lf = text.indexOf('\n');
        int cr = text.indexOf('\r');
        if (crlf >= 0 && (lf < 0 || crlf <= lf)) {
            return "\r\n";
        }
        if (lf >= 0) {
            return "\n";
        }
        if (cr >= 0) {
            return "\r";
        }
        return "\n";
    }

    static boolean endsWithNewline(String text) {
        return text.endsWith("\n") || text.endsWith("\r");
    }

    static List<String> splitLines(String text) {
        List<String> lines = new ArrayList<>();
        if (text.isEmpty()) {
            return lines;
        }
        String[] parts = text.split("\\r\\n|\\n|\\r", -1);
        int limit = parts.length;
        if (limit > 0 && parts[limit - 1].isEmpty()) {
            limit--;
        }
        for (int i = 0; i < limit; i++) {
            lines.add(parts[i]);
        }
        return lines;
    }

    static String joinLines(List<String> lines, String newline, boolean trailingNewline) {
        if (lines.isEmpty()) {
            return "";
        }
        String joined = String.join(newline, lines);
        return trailingNewline ? joined + newline : joined;
    }
}
