package com.shadowis.shoverlay;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShOverlayGridSnapTest {
    @Test
    void snapToGridRoundsToNearestStep() {
        assertEquals(16.0, ShOverlayGridSnap.snapToGrid(13.0, 8), 1e-9);
        assertEquals(16.0, ShOverlayGridSnap.snapToGrid(12.0, 8), 1e-9);
        assertEquals(8.0, ShOverlayGridSnap.snapToGrid(11.9, 8), 1e-9);
        assertEquals(12.0, ShOverlayGridSnap.snapToGrid(11.0, 4), 1e-9);
        assertEquals(42.0, ShOverlayGridSnap.snapToGrid(42.0, 0), 1e-9);
        assertTrue(Double.isNaN(ShOverlayGridSnap.snapToGrid(Double.NaN, 8)));
    }

    @Test
    void gridStepNormalizesToAllowedValues() {
        assertEquals(4, ShOverlayGridSnap.normalizeStep(2));
        assertEquals(4, ShOverlayGridSnap.normalizeStep(5));
        assertEquals(8, ShOverlayGridSnap.normalizeStep(8));
        assertEquals(16, ShOverlayGridSnap.normalizeStep(14));
        assertEquals(4, ShOverlayGridSnap.normalizeStep(Integer.MIN_VALUE));
        assertEquals(16, ShOverlayGridSnap.normalizeStep(Integer.MAX_VALUE));
        assertEquals(List.of(4, 8, 16), ShOverlayGridSnap.gridStepOptions());
    }

    @Test
    void gridSnapMovesWidgetToNearestCell() {
        ShOverlayGridSnap.Result result = ShOverlayGridSnap.snap(
                13, 14, 20, 10, 320, 240, 8, true, List.of(), 4);
        assertEquals(16.0, result.x(), 1e-9);
        assertEquals(16.0, result.y(), 1e-9);
    }

    @Test
    void disabledSnapKeepsPixelExactPositionWithoutGuides() {
        ShOverlayGridSnap.Result result = ShOverlayGridSnap.snap(
                13, 14, 20, 10, 320, 240, 8, false, List.of(), 4);
        assertEquals(13.0, result.x(), 1e-9);
        assertEquals(14.0, result.y(), 1e-9);
        assertTrue(result.guides().isEmpty());
    }

    @Test
    void alignsToScreenCenterAndReportsGuide() {
        // После шага сетки 8: x=152 -> центр X 162 притягивается к 160 (x=150);
        // y=112 для высоты 16 -> центр Y ровно 120, остаётся на месте.
        ShOverlayGridSnap.Result result = ShOverlayGridSnap.snap(
                148, 113, 20, 16, 320, 240, 8, true, List.of(), 4);
        assertEquals(150.0, result.x(), 1e-9);
        assertEquals(112.0, result.y(), 1e-9);
        assertTrue(hasGuide(result, true, 160.0));
        assertTrue(hasGuide(result, false, 120.0));
    }

    @Test
    void alignsEdgesToOtherWidgetAndReportsGuide() {
        ShOverlayGridSnap.Rect other = new ShOverlayGridSnap.Rect(100, 50, 40, 20);
        // Сетка шага 8: x=104, правый край 104+20=124; левый край other=100 не близко,
        // а верх y=48 -> bottom=58 близко к other.y=50? Нет; центр other x=120 близко к правому краю 124.
        ShOverlayGridSnap.Result result = ShOverlayGridSnap.snap(
                104, 48, 20, 10, 320, 240, 8, true, List.of(other), 4);
        // Центр виджета (x+10) выравнивается по центру other (120) => x=110, но это дальше 4 от 104?
        // Проверяем реальную ближайшую грань: правый край 124 -> other.centerX 120 разница 4 => x=100.
        assertEquals(100.0, result.x(), 1e-9);
        assertTrue(hasGuide(result, true, 120.0));
    }

    @Test
    void clampsWidgetToScreenBounds() {
        ShOverlayGridSnap.Result result = ShOverlayGridSnap.snap(
                310, 235, 40, 20, 320, 240, 8, true, List.of(), 4);
        assertEquals(280.0, result.x(), 1e-9);
        assertEquals(220.0, result.y(), 1e-9);
        assertFalse(result.guides().stream().anyMatch(g -> g.position() < 0));
    }

    private static boolean hasGuide(ShOverlayGridSnap.Result result, boolean vertical, double position) {
        for (ShOverlayGridSnap.Guide guide : result.guides()) {
            if (guide.vertical() == vertical && Math.abs(guide.position() - position) <= 0.001) {
                return true;
            }
        }
        return false;
    }
}
