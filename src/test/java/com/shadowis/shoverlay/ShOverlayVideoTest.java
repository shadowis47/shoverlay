package com.shadowis.shoverlay;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShOverlayVideoTest {
    @Test
    void clockAdvancesFromMonotonicAnchorWithoutTickAccumulation() {
        ShOverlayVideoClock clock = new ShOverlayVideoClock();
        clock.setPosition(100L);
        assertEquals(100L, clock.positionMs());
        assertFalse(clock.isRunning());

        clock.start(1_000_000_000L);
        assertTrue(clock.isRunning());
        assertEquals(100L + 50_000L, clock.positionAt(51_000_000_000L));
        assertEquals(100L + 20_000L, clock.positionAt(21_000_000_000L));
    }

    @Test
    void clockPauseAndRestartPreservePosition() {
        ShOverlayVideoClock clock = new ShOverlayVideoClock();
        clock.setPosition(0L);
        clock.start(1_000_000_000L);
        long paused = clock.pause(1_500_000_000L);
        assertEquals(500L, paused);
        assertFalse(clock.isRunning());
        assertEquals(500L, clock.positionAt(9_000_000_000L));

        clock.start(2_000_000_000L);
        assertEquals(500L, clock.positionAt(2_000_000_000L));
        assertEquals(2_500L, clock.positionAt(4_000_000_000L));
        clock.start(5_000_000_000L);
        assertEquals(5_500L, clock.positionAt(7_000_000_000L));
    }

    @Test
    void clockIgnoresBackwardTimeAndNegativePositions() {
        ShOverlayVideoClock clock = new ShOverlayVideoClock();
        clock.setPosition(-50L);
        assertEquals(0L, clock.positionMs());
        clock.start(1_000_000_000L);
        assertEquals(0L, clock.positionAt(500_000_000L));
    }

    @Test
    void packAbgrMatchesNativeImageLayout() {
        assertEquals(0xFF1E140A, ShOverlayReference.packAbgr(10, 20, 30));
        assertEquals(0xFFFF0000, ShOverlayReference.packAbgr(0, 0, 255));
        assertEquals(0xFF0000FF, ShOverlayReference.packAbgr(255, 0, 0));
        assertEquals(0xFFFFFFFF, ShOverlayReference.packAbgr(999, 999, 999));
        assertEquals(0xFF000000, ShOverlayReference.packAbgr(-5, -5, -5));
    }

    @Test
    void scaleAbgrCopiesSameSizeAndInterpolates() {
        int[] src = {
                ShOverlayReference.packAbgr(255, 0, 0), ShOverlayReference.packAbgr(0, 255, 0),
                ShOverlayReference.packAbgr(0, 0, 255), ShOverlayReference.packAbgr(255, 255, 255)
        };
        int[] same = new int[4];
        ShOverlayReference.scaleAbgr(src, 2, 2, same, 2, 2);
        assertEquals(ShOverlayReference.packAbgr(255, 0, 0), same[0]);
        assertEquals(ShOverlayReference.packAbgr(255, 255, 255), same[3]);

        int[] scaled = new int[9];
        ShOverlayReference.scaleAbgr(src, 2, 2, scaled, 3, 3);
        assertEquals(ShOverlayReference.packAbgr(255, 0, 0), scaled[0]);
        assertEquals(ShOverlayReference.packAbgr(0, 255, 0), scaled[2]);
        assertEquals(ShOverlayReference.packAbgr(0, 0, 255), scaled[6]);
        assertEquals(ShOverlayReference.packAbgr(255, 255, 255), scaled[8]);
        assertEquals(ShOverlayReference.packAbgr(127, 127, 127), scaled[4]);
    }

    @Test
    void scaleAbgrIgnoresInvalidBuffers() {
        int[] dst = new int[4];
        ShOverlayReference.scaleAbgr(null, 2, 2, dst, 2, 2);
        ShOverlayReference.scaleAbgr(new int[4], 2, 2, dst, 0, 2);
        assertEquals(0, dst[0]);
    }
}
