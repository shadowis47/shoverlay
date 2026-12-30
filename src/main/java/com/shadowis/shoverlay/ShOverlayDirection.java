package com.shadowis.shoverlay;

/**
 * Чистое вычисление стороны света по углу поворота игрока (yaw Minecraft).
 * Yaw 0 — юг (+Z), 90 — запад (-X), 180/-180 — север (-Z), 270/-90 — восток (+X).
 * Не зависит от Minecraft и покрывается JUnit 5-тестами.
 */
public final class ShOverlayDirection {
    private static final String[] CARDINAL_4 = {"S", "W", "N", "E"};
    private static final String[] CARDINAL_8 = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};

    private ShOverlayDirection() {
    }

    /** Направление из 4 сторон (N / E / S / W). */
    public static String cardinal(double yaw) {
        double normalized = normalizeYaw(yaw);
        int index = (int) Math.floor((normalized + 45.0) / 90.0) % 4;
        return CARDINAL_4[index];
    }

    /** Направление из 8 сторон (N / NE / E / SE / S / SW / W / NW). */
    public static String eightWay(double yaw) {
        double normalized = normalizeYaw(yaw);
        int index = (int) Math.floor((normalized + 22.5) / 45.0) % 8;
        return CARDINAL_8[index];
    }

    /** Направление с выбором сетки из 4 или 8 сторон. */
    public static String direction(double yaw, boolean eightDirections) {
        return eightDirections ? eightWay(yaw) : cardinal(yaw);
    }

    public static double normalizeYaw(double yaw) {
        if (!Double.isFinite(yaw)) {
            return 0.0;
        }
        double normalized = yaw % 360.0;
        if (normalized < 0.0) {
            normalized += 360.0;
        }
        return normalized;
    }
}
