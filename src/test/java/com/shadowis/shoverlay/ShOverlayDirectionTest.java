package com.shadowis.shoverlay;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShOverlayDirectionTest {
    @Test
    void cardinalDirectionsFollowMinecraftYaw() {
        assertEquals("S", ShOverlayDirection.cardinal(0));
        assertEquals("W", ShOverlayDirection.cardinal(90));
        assertEquals("N", ShOverlayDirection.cardinal(180));
        assertEquals("E", ShOverlayDirection.cardinal(-90));
        assertEquals("E", ShOverlayDirection.cardinal(270));
        assertEquals("S", ShOverlayDirection.cardinal(360));
        assertEquals("W", ShOverlayDirection.cardinal(-270));
    }

    @Test
    void cardinalBoundariesSplitAtFortyFiveDegrees() {
        assertEquals("S", ShOverlayDirection.cardinal(44.9));
        assertEquals("W", ShOverlayDirection.cardinal(45.0));
        assertEquals("W", ShOverlayDirection.cardinal(134.9));
        assertEquals("N", ShOverlayDirection.cardinal(135.0));
        assertEquals("E", ShOverlayDirection.cardinal(-135.0));
        assertEquals("S", ShOverlayDirection.cardinal(-45.0));
        assertEquals("E", ShOverlayDirection.cardinal(314.9));
        assertEquals("S", ShOverlayDirection.cardinal(315.0));
    }

    @Test
    void eightWayDirectionsFollowMinecraftYaw() {
        assertEquals("S", ShOverlayDirection.eightWay(0));
        assertEquals("SW", ShOverlayDirection.eightWay(45));
        assertEquals("W", ShOverlayDirection.eightWay(90));
        assertEquals("NW", ShOverlayDirection.eightWay(135));
        assertEquals("N", ShOverlayDirection.eightWay(180));
        assertEquals("NE", ShOverlayDirection.eightWay(225));
        assertEquals("E", ShOverlayDirection.eightWay(270));
        assertEquals("SE", ShOverlayDirection.eightWay(315));
    }

    @Test
    void directionSelectsFourOrEightSides() {
        assertEquals("SW", ShOverlayDirection.direction(45, true));
        assertEquals("W", ShOverlayDirection.direction(45, false));
        assertEquals("N", ShOverlayDirection.direction(-180, false));
    }

    @Test
    void nonFiniteYawFallsBackToSouth() {
        assertEquals(0.0, ShOverlayDirection.normalizeYaw(Double.NaN), 1e-9);
        assertEquals(0.0, ShOverlayDirection.normalizeYaw(Double.POSITIVE_INFINITY), 1e-9);
        assertEquals("S", ShOverlayDirection.cardinal(Double.NaN));
        assertEquals("S", ShOverlayDirection.eightWay(Double.NEGATIVE_INFINITY));
    }
}
