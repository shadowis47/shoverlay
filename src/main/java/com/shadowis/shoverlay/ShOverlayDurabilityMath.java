package com.shadowis.shoverlay;

/**
 * Чистый расчёт строки прочности: остаток, процент и цветовая категория.
 * Не зависит от классов Minecraft и Fabric, поэтому покрывается обычными JUnit-тестами.
 */
public final class ShOverlayDurabilityMath {
    /** Больше этого процента — зелёный цвет. */
    public static final int GREEN_ABOVE_PERCENT = 50;
    /** Больше этого процента — жёлтый цвет, иначе красный. */
    public static final int YELLOW_ABOVE_PERCENT = 25;

    public enum Tier {
        GREEN,
        YELLOW,
        RED
    }

    private ShOverlayDurabilityMath() {
    }

    /** Максимум прочности, безопасный для деления (не меньше 1). */
    public static int safeMax(int maxDamage) {
        return Math.max(1, maxDamage);
    }

    /** Остаток прочности в диапазоне 0..maxDamage. */
    public static int safeRemaining(int remaining, int maxDamage) {
        int max = safeMax(maxDamage);
        return Math.max(0, Math.min(remaining, max));
    }

    /** Процент остатка, округлённый вниз (0..100). */
    public static int percent(int remaining, int maxDamage) {
        int max = safeMax(maxDamage);
        int safeRemaining = Math.max(0, Math.min(remaining, max));
        return (int) Math.floor(safeRemaining * 100.0 / max);
    }

    /** Цветовая категория: зелёный при > 50%, жёлтый при > 25%, иначе красный. */
    public static Tier tierForPercent(int percent) {
        if (percent > GREEN_ABOVE_PERCENT) {
            return Tier.GREEN;
        }
        if (percent > YELLOW_ABOVE_PERCENT) {
            return Tier.YELLOW;
        }
        return Tier.RED;
    }
}
