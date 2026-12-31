package com.shadowis.shoverlay;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShOverlayLayoutTest {
    @Test
    void snapScaleRoundsToAllowedSteps() {
        assertEquals(50, ShOverlayLayout.snapScale(50));
        assertEquals(50, ShOverlayLayout.snapScale(62));
        assertEquals(75, ShOverlayLayout.snapScale(63));
        assertEquals(100, ShOverlayLayout.snapScale(100));
        assertEquals(175, ShOverlayLayout.snapScale(187));
        assertEquals(200, ShOverlayLayout.snapScale(188));
        assertEquals(200, ShOverlayLayout.snapScale(200));
    }

    @Test
    void snapScaleClampsOutOfRangeValues() {
        assertEquals(50, ShOverlayLayout.snapScale(-1000));
        assertEquals(50, ShOverlayLayout.snapScale(0));
        assertEquals(50, ShOverlayLayout.snapScale(49));
        assertEquals(200, ShOverlayLayout.snapScale(213));
        assertEquals(200, ShOverlayLayout.snapScale(1000));
        assertEquals(50, ShOverlayLayout.snapScale(Integer.MIN_VALUE));
        assertEquals(200, ShOverlayLayout.snapScale(Integer.MAX_VALUE));
    }

    @Test
    void scaleOptionsCoverWholeRangeInOrder() {
        assertEquals(List.of(50, 75, 100, 125, 150, 175, 200), ShOverlayLayout.scaleOptions());
    }

    @Test
    void clampFractionHandlesBoundsAndNonFiniteValues() {
        assertEquals(0.3, ShOverlayLayout.clampFraction(0.3, 0.03), 1e-9);
        assertEquals(0.0, ShOverlayLayout.clampFraction(-0.5, 0.03), 1e-9);
        assertEquals(1.0, ShOverlayLayout.clampFraction(1.5, 0.03), 1e-9);
        assertEquals(0.03, ShOverlayLayout.clampFraction(Double.NaN, 0.03), 1e-9);
        assertEquals(0.03, ShOverlayLayout.clampFraction(Double.POSITIVE_INFINITY, 0.03), 1e-9);
        assertEquals(0.03, ShOverlayLayout.clampFraction(Double.NEGATIVE_INFINITY, 0.03), 1e-9);
    }

    @Test
    void positionXPlacesTextByCenterAndKeepsItOnScreen() {
        assertEquals(140, ShOverlayLayout.positionX(0.5, 320, 40));
        assertEquals(60, ShOverlayLayout.positionX(0.25, 320, 40));
        assertEquals(0, ShOverlayLayout.positionX(0.0, 320, 40));
        assertEquals(280, ShOverlayLayout.positionX(1.0, 320, 40));
        assertEquals(0, ShOverlayLayout.positionX(-1.0, 320, 40));
        assertEquals(280, ShOverlayLayout.positionX(2.0, 320, 40));
    }

    @Test
    void positionXHandlesNonFiniteValuesAndTinyOrEmptyScreen() {
        assertEquals(140, ShOverlayLayout.positionX(Double.NaN, 320, 40));
        assertEquals(140, ShOverlayLayout.positionX(Double.POSITIVE_INFINITY, 320, 40));
        assertEquals(-40, ShOverlayLayout.positionX(0.5, 320, 400));
        assertEquals(0, ShOverlayLayout.positionX(0.5, 0, 40));
        assertEquals(0, ShOverlayLayout.positionX(0.5, -10, 40));
    }

    @Test
    void positionYClampsTopAndBottomEdges() {
        assertEquals(0, ShOverlayLayout.positionY(0.0, 240, 20));
        assertEquals(120, ShOverlayLayout.positionY(0.5, 240, 20));
        assertEquals(220, ShOverlayLayout.positionY(1.0, 240, 20));
        assertEquals(0, ShOverlayLayout.positionY(-1.0, 240, 20));
        assertEquals(220, ShOverlayLayout.positionY(2.0, 240, 20));
    }

    @Test
    void positionYHandlesTallContentNonFiniteValuesAndEmptyScreen() {
        assertEquals(0, ShOverlayLayout.positionY(0.5, 240, 300));
        assertEquals(0, ShOverlayLayout.positionY(Double.NaN, 240, 20));
        assertEquals(0, ShOverlayLayout.positionY(Double.NEGATIVE_INFINITY, 240, 20));
        assertEquals(0, ShOverlayLayout.positionY(0.5, 0, 20));
        assertEquals(0, ShOverlayLayout.positionY(0.5, -10, 20));
    }

    @Test
    void paddingUsesUniformMinimumsAndScalesWithWidgetSize() {
        assertEquals(2, ShOverlayLayout.paddingX(0.5f));
        assertEquals(1, ShOverlayLayout.paddingY(0.5f));
        assertEquals(3, ShOverlayLayout.paddingX(1.0f));
        assertEquals(2, ShOverlayLayout.paddingY(1.0f));
        assertEquals(6, ShOverlayLayout.paddingX(2.0f));
        assertEquals(4, ShOverlayLayout.paddingY(2.0f));
        assertEquals(2, ShOverlayLayout.paddingX(0.0f));
        assertEquals(1, ShOverlayLayout.paddingY(-1.0f));
        assertEquals(2, ShOverlayLayout.paddingX(Float.NaN));
        assertEquals(1, ShOverlayLayout.paddingY(Float.POSITIVE_INFINITY));
    }

    @Test
    void paddedBoundsKeepContentInsideWithSymmetricPaddingForAllWidgets() {
        for (float scale : new float[]{0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f}) {
            int x = 40;
            int y = 30;
            int width = 80;
            int height = 20;
            ShOverlayLayout.PaddedRect bounds = ShOverlayLayout.paddedBounds(x, y, width, height, scale);
            int padX = ShOverlayLayout.paddingX(scale);
            int padY = ShOverlayLayout.paddingY(scale);
            assertEquals(x - padX, bounds.x());
            assertEquals(y - padY, bounds.y());
            assertEquals(width + padX * 2, bounds.width());
            assertEquals(height + padY * 2, bounds.height());
            assertEquals(x - bounds.x(), bounds.right() - (x + width));
            assertEquals(y - bounds.y(), bounds.bottom() - (y + height));
            assertTrue(bounds.x() <= x && bounds.y() <= y);
            assertTrue(bounds.right() >= x + width && bounds.bottom() >= y + height);
        }
        ShOverlayLayout.PaddedRect empty = ShOverlayLayout.paddedBounds(0, 0, -10, -5, 1.0f);
        assertEquals(-3, empty.x());
        assertEquals(-2, empty.y());
        assertEquals(6, empty.width());
        assertEquals(4, empty.height());
    }
}
