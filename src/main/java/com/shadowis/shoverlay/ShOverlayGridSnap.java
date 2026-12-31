package com.shadowis.shoverlay;

import java.util.ArrayList;
import java.util.List;

/**
 * Чистая математика магнитной привязки к сетке и направляющих выравнивания
 * для перетаскивания HUD-виджетов на экране настроек.
 * Не зависит от Minecraft и покрывается JUnit 5-тестами.
 */
public final class ShOverlayGridSnap {
    public static final int DEFAULT_GRID_STEP = 8;
    public static final int[] GRID_STEP_VALUES = {4, 8, 16};

    private ShOverlayGridSnap() {
    }

    public record Guide(boolean vertical, double position) {
    }

    public record Rect(double x, double y, double width, double height) {
        public double centerX() {
            return x + width / 2.0;
        }

        public double centerY() {
            return y + height / 2.0;
        }

        public double right() {
            return x + width;
        }

        public double bottom() {
            return y + height;
        }
    }

    public record Result(double x, double y, List<Guide> guides) {
        public Result {
            guides = List.copyOf(guides);
        }
    }

    public static List<Integer> gridStepOptions() {
        List<Integer> options = new ArrayList<>();
        for (int value : GRID_STEP_VALUES) {
            options.add(value);
        }
        return options;
    }

    /** Приводит шаг сетки к ближайшему допустимому значению (4, 8 или 16). */
    public static int normalizeStep(int step) {
        if (step <= GRID_STEP_VALUES[0]) {
            return GRID_STEP_VALUES[0];
        }
        int last = GRID_STEP_VALUES[GRID_STEP_VALUES.length - 1];
        if (step >= last) {
            return last;
        }
        int best = DEFAULT_GRID_STEP;
        long bestDistance = Long.MAX_VALUE;
        for (int value : GRID_STEP_VALUES) {
            long distance = Math.abs((long) step - value);
            if (distance < bestDistance) {
                best = value;
                bestDistance = distance;
            }
        }
        return best;
    }

    public static double snapToGrid(double value, int step) {
        if (!Double.isFinite(value) || step <= 0) {
            return value;
        }
        return Math.round(value / step) * (double) step;
    }

    /**
     * Привязывает левый верхний угол виджета к сетке (если {@code snapEnabled}) и магнитным
     * направляющим: центру экрана и краям/центрам других виджетов. Возвращает итоговую позицию
     * в пределах экрана и список тонких направляющих для отрисовки.
     */
    public static Result snap(double x, double y, double width, double height,
                              int guiWidth, int guiHeight, int gridStep,
                              boolean snapEnabled, List<Rect> others, double threshold) {
        double safeX = Double.isFinite(x) ? x : 0.0;
        double safeY = Double.isFinite(y) ? y : 0.0;
        double safeWidth = Math.max(0.0, Double.isFinite(width) ? width : 0.0);
        double safeHeight = Math.max(0.0, Double.isFinite(height) ? height : 0.0);
        int step = gridStep > 0 ? gridStep : DEFAULT_GRID_STEP;
        double limit = Math.max(0.0, Double.isFinite(threshold) ? threshold : 0.0);

        double resultX = safeX;
        double resultY = safeY;
        if (snapEnabled) {
            resultX = snapToGrid(safeX, step);
            resultY = snapToGrid(safeY, step);
            resultX = alignX(resultX, safeWidth, guiWidth, others, limit);
            resultY = alignY(resultY, safeHeight, guiHeight, others, limit);
        }

        resultX = clamp(resultX, 0.0, Math.max(0.0, guiWidth - safeWidth));
        resultY = clamp(resultY, 0.0, Math.max(0.0, guiHeight - safeHeight));

        if (!snapEnabled) {
            return new Result(resultX, resultY, List.of());
        }
        List<Guide> guides = collectGuides(resultX, resultY, safeWidth, safeHeight, guiWidth, guiHeight, others);
        return new Result(resultX, resultY, guides);
    }

    private static double alignX(double x, double width, int guiWidth, List<Rect> others, double threshold) {
        double[] own = {x, x + width / 2.0, x + width};
        double bestDelta = Double.NaN;
        double bestAbs = threshold + 1.0;

        double screenCenter = guiWidth / 2.0;
        for (double feature : own) {
            double delta = screenCenter - feature;
            if (Math.abs(delta) <= threshold && Math.abs(delta) < bestAbs) {
                bestAbs = Math.abs(delta);
                bestDelta = delta;
            }
        }
        if (others != null) {
            for (Rect rect : others) {
                if (rect == null) {
                    continue;
                }
                double[] targets = {rect.x(), rect.centerX(), rect.right()};
                for (double target : targets) {
                    for (double feature : own) {
                        double delta = target - feature;
                        if (Math.abs(delta) <= threshold && Math.abs(delta) < bestAbs) {
                            bestAbs = Math.abs(delta);
                            bestDelta = delta;
                        }
                    }
                }
            }
        }
        return Double.isNaN(bestDelta) ? x : x + bestDelta;
    }

    private static double alignY(double y, double height, int guiHeight, List<Rect> others, double threshold) {
        double[] own = {y, y + height / 2.0, y + height};
        double bestDelta = Double.NaN;
        double bestAbs = threshold + 1.0;

        double screenCenter = guiHeight / 2.0;
        for (double feature : own) {
            double delta = screenCenter - feature;
            if (Math.abs(delta) <= threshold && Math.abs(delta) < bestAbs) {
                bestAbs = Math.abs(delta);
                bestDelta = delta;
            }
        }
        if (others != null) {
            for (Rect rect : others) {
                if (rect == null) {
                    continue;
                }
                double[] targets = {rect.y(), rect.centerY(), rect.bottom()};
                for (double target : targets) {
                    for (double feature : own) {
                        double delta = target - feature;
                        if (Math.abs(delta) <= threshold && Math.abs(delta) < bestAbs) {
                            bestAbs = Math.abs(delta);
                            bestDelta = delta;
                        }
                    }
                }
            }
        }
        return Double.isNaN(bestDelta) ? y : y + bestDelta;
    }

    private static List<Guide> collectGuides(double x, double y, double width, double height,
                                             int guiWidth, int guiHeight, List<Rect> others) {
        List<Guide> guides = new ArrayList<>();
        List<Double> verticalTargets = new ArrayList<>();
        List<Double> horizontalTargets = new ArrayList<>();
        verticalTargets.add(guiWidth / 2.0);
        horizontalTargets.add(guiHeight / 2.0);
        if (others != null) {
            for (Rect rect : others) {
                if (rect == null) {
                    continue;
                }
                verticalTargets.add(rect.x());
                verticalTargets.add(rect.centerX());
                verticalTargets.add(rect.right());
                horizontalTargets.add(rect.y());
                horizontalTargets.add(rect.centerY());
                horizontalTargets.add(rect.bottom());
            }
        }

        double[] ownX = {x, x + width / 2.0, x + width};
        for (double target : verticalTargets) {
            if (matchesAny(ownX, target) && !hasGuide(guides, true, target)) {
                guides.add(new Guide(true, target));
            }
        }
        double[] ownY = {y, y + height / 2.0, y + height};
        for (double target : horizontalTargets) {
            if (matchesAny(ownY, target) && !hasGuide(guides, false, target)) {
                guides.add(new Guide(false, target));
            }
        }
        return guides;
    }

    private static boolean matchesAny(double[] values, double target) {
        for (double value : values) {
            if (Math.abs(value - target) <= 0.5) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasGuide(List<Guide> guides, boolean vertical, double position) {
        for (Guide guide : guides) {
            if (guide.vertical() == vertical && Math.abs(guide.position() - position) <= 0.001) {
                return true;
            }
        }
        return false;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
