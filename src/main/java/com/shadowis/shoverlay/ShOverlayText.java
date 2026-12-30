package com.shadowis.shoverlay;

import java.util.ArrayList;
import java.util.List;

/**
 * Чистое форматирование текста HUD-виджетов ShOverlay.
 * <p>
 * Каждая строка состоит из сегментов двух типов: метка ({@link Style#LABEL}) рисуется
 * приглушённым серым, а значение ({@link Style#VALUE}) — выбранным ярким цветом виджета.
 * При включённых компактных подписях ({@code compactLabels = true}, по умолчанию) метка
 * отделяется от значения пробелом («FPS 120», «CPS 12 | 8», «Ping 24 ms», «XYZ 120, 64, -340»,
 * «Facing N»), иначе используется классический формат с двоеточием («FPS: 120»).
 * Класс не зависит от Minecraft/Fabric и покрывается JUnit 5-тестами.
 */
public final class ShOverlayText {
    /** RGB приглушённого серого для меток FPS, CPS, Ping, XYZ и Facing. */
    public static final int LABEL_RGB = 0xA0A0A0;

    public enum Style {
        LABEL,
        VALUE
    }

    public record Segment(String text, Style style) {
        public Segment {
            if (text == null) {
                text = "";
            }
            if (style == null) {
                style = Style.VALUE;
            }
        }
    }

    public record Line(List<Segment> segments) {
        public Line {
            segments = segments == null ? List.of() : List.copyOf(segments);
        }

        /** Обычный текст строки без разметки цветом. */
        public String plainText() {
            StringBuilder builder = new StringBuilder();
            for (Segment segment : segments) {
                builder.append(segment.text());
            }
            return builder.toString();
        }

        /** Есть ли в строке хотя бы одна метка (FPS, CPS, Ping, XYZ, Facing). */
        public boolean hasLabel() {
            for (Segment segment : segments) {
                if (segment.style() == Style.LABEL && !segment.text().isBlank()) {
                    return true;
                }
            }
            return false;
        }
    }

    private ShOverlayText() {
    }

    /** Приглушённый серый для метки с сохранением альфы выбранного цвета (для тусклого превью). */
    public static int labelColor(int baseColor) {
        return (baseColor & 0xFF000000) | LABEL_RGB;
    }

    private static Segment label(String text) {
        return new Segment(text, Style.LABEL);
    }

    private static Segment value(String text) {
        return new Segment(text, Style.VALUE);
    }

    private static String separator(boolean compactLabels) {
        return compactLabels ? " " : ": ";
    }

    private static void appendLabel(List<Segment> out, String label, boolean compactLabels, boolean withPipe) {
        if (withPipe) {
            out.add(label(" | "));
        }
        out.add(label(label));
        out.add(label(separator(compactLabels)));
    }

    private static Line labeledLine(String label, String value, boolean compactLabels) {
        List<Segment> segments = new ArrayList<>();
        appendLabel(segments, label, compactLabels, false);
        segments.add(value(value));
        return new Line(segments);
    }

    /** Строка FPS: без подписи — только число, иначе «FPS 120» / «FPS: 120». */
    public static List<Line> fps(int fps, boolean showLabel, boolean compactLabels) {
        List<Segment> segments = new ArrayList<>();
        if (showLabel) {
            appendLabel(segments, "FPS", compactLabels, false);
        }
        segments.add(value(Integer.toString(fps)));
        return List.of(new Line(segments));
    }

    /** Строка CPS: «CPS 12 | 8» или «CPS 12» (при выключенной ПКМ). */
    public static List<Line> cps(int leftCps, int rightCps, boolean showRightButton, boolean compactLabels) {
        List<Segment> segments = new ArrayList<>();
        appendLabel(segments, "CPS", compactLabels, false);
        segments.add(value(Integer.toString(leftCps)));
        if (showRightButton) {
            segments.add(label(" | "));
            segments.add(value(Integer.toString(rightCps)));
        }
        return List.of(new Line(segments));
    }

    /** Строка пинга: «Ping 24 ms» / «Ping: 24 ms»; отрицательный пинг ограничивается нулём. */
    public static List<Line> ping(int pingMillis, boolean compactLabels) {
        return List.of(labeledLine("Ping", Math.max(0, pingMillis) + " ms", compactLabels));
    }

    /** Строка координат XYZ: «XYZ 120, 64, -340» / «XYZ: 120, 64, -340». */
    public static Line xyzLine(int x, int y, int z, boolean compactLabels) {
        return labeledLine("XYZ", x + ", " + y + ", " + z, compactLabels);
    }

    /** Строка направления взгляда: «Facing N» / «Facing: N». */
    public static Line facingLine(double yaw, boolean eightDirections, boolean compactLabels) {
        return labeledLine("Facing", ShOverlayDirection.direction(yaw, eightDirections), compactLabels);
    }

    /** Строка направления взгляда по уже вычисленной стороне света. */
    public static Line facingLine(String direction, boolean compactLabels) {
        return labeledLine("Facing", direction == null ? "" : direction, compactLabels);
    }

    /**
     * Строки виджета координат с учётом показа направления, количества сторон,
     * формата в одну/две строки и компактных подписей.
     */
    public static List<Line> coordinates(int x, int y, int z, double yaw,
                                         boolean showFacing, boolean eightDirections, boolean twoLines,
                                         boolean compactLabels) {
        Line xyz = xyzLine(x, y, z, compactLabels);
        if (!showFacing) {
            return List.of(xyz);
        }
        Line facing = facingLine(yaw, eightDirections, compactLabels);
        if (twoLines) {
            return List.of(xyz, facing);
        }
        List<Segment> combined = new ArrayList<>(xyz.segments());
        combined.add(label(" | "));
        combined.addAll(facing.segments());
        return List.of(new Line(combined));
    }

    /** Текст всех строк через перевод строки (для отладочных/строковых API). */
    public static String plainText(List<Line> lines) {
        if (lines == null || lines.isEmpty()) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) {
                builder.append('\n');
            }
            builder.append(lines.get(i).plainText());
        }
        return builder.toString();
    }
}
