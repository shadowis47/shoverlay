package com.shadowis.shoverlay;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Чистая логика настройки профиля Xaero's Minimap в {@code config/xaero/minimap/client.cfg}:
 * заменяет строку {@code current_profile = ...} на нужный профиль, сохраняя остальные строки,
 * комментарии и переводы строк. Не зависит от Minecraft/Fabric и покрывается JUnit 5-тестами.
 */
public final class ShOverlayXaeroProfile {
    public static final String PROFILE_NAME = "shadowis";

    private static final Pattern CURRENT_PROFILE_LINE =
            Pattern.compile("^\\s*current_profile\\s*=.*$");

    private ShOverlayXaeroProfile() {
    }

    /**
     * Возвращает текст {@code client.cfg} с {@code current_profile = profileName}.
     * Если строка уже есть — заменяется (первое вхождение), если строки нет — добавляется в конец.
     * Перевод строк (LF/CRLF) и наличие завершающего перевода сохраняются.
     */
    public static String withCurrentProfile(String configText, String profileName) {
        String text = configText == null ? "" : configText;
        String name = profileName == null ? "" : profileName.trim();
        String replacement = "current_profile = " + name;
        String newline = detectNewline(text);
        boolean trailingNewline = endsWithNewline(text);
        List<String> lines = splitLines(text);

        boolean replaced = false;
        for (int i = 0; i < lines.size(); i++) {
            if (!replaced && CURRENT_PROFILE_LINE.matcher(lines.get(i)).matches()) {
                lines.set(i, replacement);
                replaced = true;
            }
        }
        if (!replaced) {
            lines.add(replacement);
        }
        if (text.isEmpty()) {
            trailingNewline = true;
        }
        return joinLines(lines, newline, trailingNewline);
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
