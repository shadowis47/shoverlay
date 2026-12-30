package com.shadowis.shoverlay;

/**
 * Рантайм-трекер CPS ShOverlay: два независимых скользящих окна на 1000 мс
 * для левой и правой кнопок мыши. Чистая математика окна вынесена в
 * {@link ShOverlayCpsWindow}, а клики передаются из mixin MouseHandler.
 */
public final class ShOverlayCpsTracker {
    private static final ShOverlayCpsWindow LEFT = new ShOverlayCpsWindow();
    private static final ShOverlayCpsWindow RIGHT = new ShOverlayCpsWindow();

    private ShOverlayCpsTracker() {
    }

    public static void onLeftClick() {
        LEFT.record(System.currentTimeMillis());
    }

    public static void onRightClick() {
        RIGHT.record(System.currentTimeMillis());
    }

    public static int leftCps() {
        return LEFT.count(System.currentTimeMillis());
    }

    public static int rightCps() {
        return RIGHT.count(System.currentTimeMillis());
    }

    public static void reset() {
        LEFT.clear();
        RIGHT.clear();
    }
}
