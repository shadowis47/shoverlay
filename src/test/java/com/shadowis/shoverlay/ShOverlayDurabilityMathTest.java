package com.shadowis.shoverlay;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShOverlayDurabilityMathTest {
    @Test
    void percentRoundsDown() {
        assertEquals(79, ShOverlayDurabilityMath.percent(1234, 1561));
        assertEquals(33, ShOverlayDurabilityMath.percent(1, 3));
        assertEquals(66, ShOverlayDurabilityMath.percent(2, 3));
        assertEquals(0, ShOverlayDurabilityMath.percent(0, 1561));
        assertEquals(100, ShOverlayDurabilityMath.percent(1561, 1561));
    }

    @Test
    void percentClampsOutOfRangeInputs() {
        assertEquals(0, ShOverlayDurabilityMath.percent(-5, 1561));
        assertEquals(100, ShOverlayDurabilityMath.percent(9999, 1561));
        assertEquals(100, ShOverlayDurabilityMath.percent(5, 0));
        assertEquals(0, ShOverlayDurabilityMath.percent(0, 0));
        assertEquals(100, ShOverlayDurabilityMath.percent(5, -10));
    }

    @Test
    void tierUsesStrictThresholds() {
        assertEquals(ShOverlayDurabilityMath.Tier.GREEN, ShOverlayDurabilityMath.tierForPercent(100));
        assertEquals(ShOverlayDurabilityMath.Tier.GREEN, ShOverlayDurabilityMath.tierForPercent(51));
        assertEquals(ShOverlayDurabilityMath.Tier.YELLOW, ShOverlayDurabilityMath.tierForPercent(50));
        assertEquals(ShOverlayDurabilityMath.Tier.YELLOW, ShOverlayDurabilityMath.tierForPercent(26));
        assertEquals(ShOverlayDurabilityMath.Tier.RED, ShOverlayDurabilityMath.tierForPercent(25));
        assertEquals(ShOverlayDurabilityMath.Tier.RED, ShOverlayDurabilityMath.tierForPercent(0));
        assertEquals(ShOverlayDurabilityMath.Tier.RED, ShOverlayDurabilityMath.tierForPercent(-1));
    }

    @Test
    void safeRemainingAndMaxHandleInvalidDurability() {
        assertEquals(1, ShOverlayDurabilityMath.safeMax(0));
        assertEquals(1, ShOverlayDurabilityMath.safeMax(-100));
        assertEquals(1561, ShOverlayDurabilityMath.safeMax(1561));

        assertEquals(5, ShOverlayDurabilityMath.safeRemaining(5, 10));
        assertEquals(0, ShOverlayDurabilityMath.safeRemaining(-1, 10));
        assertEquals(10, ShOverlayDurabilityMath.safeRemaining(20, 10));
        assertEquals(1, ShOverlayDurabilityMath.safeRemaining(5, 0));
        assertEquals(0, ShOverlayDurabilityMath.safeRemaining(-5, 0));
    }
}
