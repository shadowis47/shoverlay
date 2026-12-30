package com.shadowis.shoverlay;

import java.util.ArrayList;
import java.util.List;

/**
 * Чистая математика HUD ShOverlay: размеры, позиции и ограничение экраном.
 * Не зависит от классов Minecraft и Fabric, поэтому покрывается обычными JUnit-тестами.
 */
public final class ShOverlayLayout {
    public static final int MIN_SCALE_PERCENT = 50;
    public static final int MAX_SCALE_PERCENT = 200;
    public static final int SCALE_STEP = 25;

    public static final double DEFAULT_POS_X = 0.5;
    public static final double DEFAULT_POS_Y = 0.0;
    public static final double DEFAULT_COUNTER_POS_X = 0.03;

    public static final double DEFAULT_CPS_POS_X = 0.08;
    public static final double DEFAULT_CPS_POS_Y = 0.04;
    public static final double DEFAULT_PING_POS_X = 0.92;
    public static final double DEFAULT_PING_POS_Y = 0.04;
    public static final double DEFAULT_COORDINATES_POS_X = 0.14;
    public static final double DEFAULT_COORDINATES_POS_Y = 0.86;

    public static final double DEFAULT_MINIMAL_FPS_POS_X = 0.05;
    public static final double DEFAULT_MINIMAL_FPS_POS_Y = 0.02;

    public static final int MIN_PADDING_X = 2;
    public static final int MIN_PADDING_Y = 1;

    private ShOverlayLayout() {
    }

    /** Прямоугольник подложки виджета (x, y, ширина, высота). */
    public record PaddedRect(int x, int y, int width, int height) {
        public int right() {
            return x + width;
        }

        public int bottom() {
            return y + height;
        }
    }

    /** Округляет размер к ближайшему допустимому значению (50..200, шаг 25). */
    public static int snapScale(int percent) {
        int steps = Math.round((percent - MIN_SCALE_PERCENT) / (float) SCALE_STEP);
        int snapped = MIN_SCALE_PERCENT + steps * SCALE_STEP;
        return Math.max(MIN_SCALE_PERCENT, Math.min(MAX_SCALE_PERCENT, snapped));
    }

    /** Доступные значения размера для кнопки-переключателя. */
    public static List<Integer> scaleOptions() {
        List<Integer> options = new ArrayList<>();
        for (int value = MIN_SCALE_PERCENT; value <= MAX_SCALE_PERCENT; value += SCALE_STEP) {
            options.add(value);
        }
        return options;
    }

    /** Ограничивает долю диапазоном 0..1; нечисловое значение заменяет на fallback. */
    public static double clampFraction(double value, double fallback) {
        return Double.isFinite(value) ? Math.max(0.0, Math.min(1.0, value)) : fallback;
    }

    /** Единый горизонтальный отступ внутри фона для FPS, счётчиков, CPS, пинга и координат. */
    public static int paddingX(float scale) {
        float safeScale = Float.isFinite(scale) ? Math.max(0.0f, scale) : 0.0f;
        return Math.max(MIN_PADDING_X, Math.round(3.0f * safeScale));
    }

    /** Единый вертикальный отступ внутри фона для FPS, счётчиков, CPS, пинга и координат. */
    public static int paddingY(float scale) {
        float safeScale = Float.isFinite(scale) ? Math.max(0.0f, scale) : 0.0f;
        return Math.max(MIN_PADDING_Y, Math.round(2.0f * safeScale));
    }

    /**
     * Подложка виджета с одинаковым padding со всех сторон: фон расширяется наружу
     * от области контента, поэтому текст/иконки остаются на месте при включении фона.
     */
    public static PaddedRect paddedBounds(int x, int y, int contentWidth, int contentHeight, float scale) {
        int width = Math.max(0, contentWidth);
        int height = Math.max(0, contentHeight);
        int padX = paddingX(scale);
        int padY = paddingY(scale);
        return new PaddedRect(x - padX, y - padY, width + padX * 2, height + padY * 2);
    }

    /** X-координата левого края по доле центра (0..1) с ограничением экраном. */
    public static int positionX(double posX, int guiWidth, int width) {
        if (guiWidth <= 0) {
            return 0;
        }
        double half = Math.min(width / 2.0 / guiWidth, 0.5);
        double cx = clamp(Double.isFinite(posX) ? posX : DEFAULT_POS_X, half, 1.0 - half);
        return (int) Math.round(cx * guiWidth - width / 2.0);
    }

    /** Y-координата верхнего края по доле (0..1) с ограничением экраном. */
    public static int positionY(double posY, int guiHeight, int height) {
        if (guiHeight <= 0) {
            return 0;
        }
        double maxY = guiHeight <= height ? 0.0 : (guiHeight - height) / (double) guiHeight;
        double cy = clamp(Double.isFinite(posY) ? posY : DEFAULT_POS_Y, 0.0, maxY);
        return (int) Math.round(cy * guiHeight);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
