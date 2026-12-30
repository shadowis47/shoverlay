package com.shadowis.shoverlay;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShOverlayHudEditorLayoutTest {
    @Test
    void panelIsCenteredAtBottomWithThreeOrderedButtons() {
        ShOverlayHudEditorLayout.PanelLayout layout = ShOverlayHudEditorLayout.panelLayout(
                480, 270, 50, 80, 30);
        ShOverlayHudEditorLayout.Rect panel = layout.panel();
        assertEquals(240, panel.x() + panel.width() / 2);
        assertEquals(270 - ShOverlayHudEditorLayout.PANEL_BOTTOM_MARGIN, panel.bottom());
        assertEquals(ShOverlayHudEditorLayout.BUTTON_HEIGHT + ShOverlayHudEditorLayout.PANEL_PADDING * 2,
                panel.height());

        ShOverlayHudEditorLayout.Rect grid = layout.gridButton();
        ShOverlayHudEditorLayout.Rect reset = layout.resetButton();
        ShOverlayHudEditorLayout.Rect back = layout.backButton();
        assertEquals(grid.right() + ShOverlayHudEditorLayout.BUTTON_GAP, reset.x());
        assertEquals(reset.right() + ShOverlayHudEditorLayout.BUTTON_GAP, back.x());
        assertTrue(grid.x() >= panel.x());
        assertTrue(back.right() <= panel.right());
        assertEquals(ShOverlayHudEditorLayout.BUTTON_HEIGHT, grid.height());
        assertEquals(ShOverlayHudEditorLayout.BUTTON_HEIGHT, reset.height());
        assertEquals(ShOverlayHudEditorLayout.BUTTON_HEIGHT, back.height());
    }

    @Test
    void narrowScreenShrinksButtonsButKeepsThemInsidePanel() {
        ShOverlayHudEditorLayout.PanelLayout layout = ShOverlayHudEditorLayout.panelLayout(
                160, 200, 120, 150, 100);
        ShOverlayHudEditorLayout.Rect panel = layout.panel();
        assertTrue(panel.x() >= 0);
        assertTrue(panel.right() <= 160);
        assertTrue(layout.gridButton().x() >= panel.x());
        assertTrue(layout.backButton().right() <= panel.right());
        assertTrue(layout.gridButton().width() > 0);
        assertTrue(layout.resetButton().width() > 0);
        assertTrue(layout.backButton().width() > 0);
        assertTrue(layout.gridButton().right() <= layout.resetButton().x());
        assertTrue(layout.resetButton().right() <= layout.backButton().x());
    }

    @Test
    void buttonHitTestingUsesPanelRects() {
        ShOverlayHudEditorLayout.PanelLayout layout = ShOverlayHudEditorLayout.panelLayout(
                480, 270, 50, 80, 30);
        ShOverlayHudEditorLayout.Rect grid = layout.gridButton();
        assertEquals(grid, layout.buttonAt(grid.x() + 1, grid.y() + 1));
        assertEquals(layout.backButton(), layout.buttonAt(
                layout.backButton().x() + layout.backButton().width() - 1,
                layout.backButton().y() + layout.backButton().height() - 1));
        assertNotNull(layout.buttonAt(layout.resetButton().x(), layout.resetButton().y()));
        assertNull(layout.buttonAt(layout.panel().x() - 1, layout.panel().y()));
        assertFalse(layout.panel().contains(-1, -1));
    }

    @Test
    void gridPositionsCoverScreenIncludingEdges() {
        List<Integer> positions = ShOverlayHudEditorLayout.gridPositions(32, 8);
        assertEquals(List.of(0, 8, 16, 24, 32), positions);
        assertEquals(List.of(0, 16, 32), ShOverlayHudEditorLayout.gridPositions(32, 16));
        assertTrue(ShOverlayHudEditorLayout.gridPositions(32, 0).isEmpty());
        assertTrue(ShOverlayHudEditorLayout.gridPositions(-5, 8).isEmpty());
    }
}
