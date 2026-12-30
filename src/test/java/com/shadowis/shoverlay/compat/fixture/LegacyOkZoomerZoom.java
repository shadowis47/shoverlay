package com.shadowis.shoverlay.compat.fixture;

/** Тестовый макет класса Ok Zoomer для проверки fallback-поиска по другому пакету. */
public final class LegacyOkZoomerZoom {
    private static boolean zooming;

    private LegacyOkZoomerZoom() {
    }

    public static boolean isZooming() {
        return zooming;
    }

    public static void setZooming(boolean value) {
        zooming = value;
    }
}
