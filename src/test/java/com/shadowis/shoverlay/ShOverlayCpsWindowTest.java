package com.shadowis.shoverlay;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ShOverlayCpsWindowTest {
    @Test
    void countsClicksWithinSlidingSecond() {
        ShOverlayCpsWindow window = new ShOverlayCpsWindow();
        window.record(1000);
        window.record(1100);
        window.record(1900);
        assertEquals(3, window.count(1999));
        assertEquals(2, window.count(2000));
        assertEquals(2, window.count(2099));
        assertEquals(1, window.count(2100));
        assertEquals(1, window.count(2899));
        assertEquals(0, window.count(2900));
    }

    @Test
    void expiresClickExactlyAtWindowBoundary() {
        ShOverlayCpsWindow window = new ShOverlayCpsWindow(1000);
        window.record(500);
        assertEquals(1, window.count(1499));
        assertEquals(0, window.count(1500));
        assertEquals(0, window.count(1501));
    }

    @Test
    void supportsBurstAndClear() {
        ShOverlayCpsWindow window = new ShOverlayCpsWindow(250);
        for (int i = 0; i < 10; i++) {
            window.record(100 + i);
        }
        assertEquals(10, window.count(109));
        assertEquals(8, window.count(351));
        assertEquals(1, window.count(358));
        assertEquals(0, window.count(359));
        window.clear();
        assertEquals(0, window.count(109));
    }

    @Test
    void backwardsTimestampsAreClampedToKeepWindowMonotonic() {
        ShOverlayCpsWindow window = new ShOverlayCpsWindow(1000);
        window.record(5000);
        window.record(4000);
        assertEquals(2, window.count(5000));
        assertEquals(0, window.count(6001));
    }

    @Test
    void rejectsNonPositiveWindow() {
        assertThrows(IllegalArgumentException.class, () -> new ShOverlayCpsWindow(0));
        assertThrows(IllegalArgumentException.class, () -> new ShOverlayCpsWindow(-5));
    }
}
