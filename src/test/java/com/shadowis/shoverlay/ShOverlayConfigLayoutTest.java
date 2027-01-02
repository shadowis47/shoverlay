package com.shadowis.shoverlay;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShOverlayConfigLayoutTest {
    @Test
    void sidebarKeepsAbout140PixelsOnNormalScreens() {
        assertEquals(140, ShOverlayConfigLayout.sidebarWidth(480));
        assertEquals(140, ShOverlayConfigLayout.sidebarWidth(854));
        ShOverlayConfigLayout.Rect sidebar = ShOverlayConfigLayout.sidebarRect(480, 270);
        assertEquals(0, sidebar.x());
        assertEquals(0, sidebar.y());
        assertEquals(140, sidebar.width());
        assertEquals(270 - ShOverlayConfigLayout.BOTTOM_BAR_HEIGHT, sidebar.bottom());
    }

    @Test
    void sidebarShrinksSafelyOnTinyScreens() {
        assertTrue(ShOverlayConfigLayout.sidebarWidth(0) == 0);
        assertTrue(ShOverlayConfigLayout.sidebarWidth(200) <= 80);
        ShOverlayConfigLayout.Rect content = ShOverlayConfigLayout.contentRect(200, 180);
        assertEquals(ShOverlayConfigLayout.sidebarWidth(200), content.x());
        assertTrue(content.width() >= 0);
        assertEquals(180 - ShOverlayConfigLayout.BOTTOM_BAR_HEIGHT, content.bottom());
    }

    @Test
    void contentAndBottomBarSplitScreenWithoutOverlap() {
        ShOverlayConfigLayout.Rect sidebar = ShOverlayConfigLayout.sidebarRect(640, 360);
        ShOverlayConfigLayout.Rect content = ShOverlayConfigLayout.contentRect(640, 360);
        ShOverlayConfigLayout.Rect bottom = ShOverlayConfigLayout.bottomBarRect(640, 360);
        assertEquals(sidebar.right(), content.x());
        assertEquals(640, content.right());
        assertEquals(content.bottom(), bottom.y());
        assertEquals(360, bottom.bottom());
        assertEquals(ShOverlayConfigLayout.BOTTOM_BAR_HEIGHT, bottom.height());
    }

    @Test
    void rowsViewportFitsInsideContentAboveBottomBar() {
        ShOverlayConfigLayout.Rect content = ShOverlayConfigLayout.contentRect(480, 270);
        ShOverlayConfigLayout.Rect viewport = ShOverlayConfigLayout.rowsViewport(480, 270);
        assertTrue(viewport.x() >= content.x());
        assertTrue(viewport.right() <= content.right());
        assertEquals(ShOverlayConfigLayout.ROWS_TOP, viewport.y());
        assertTrue(viewport.bottom() <= content.bottom() - ShOverlayConfigLayout.ROWS_BOTTOM_GAP);
        assertTrue(viewport.height() > 0);
        assertTrue(viewport.width() > 0);
    }

    @Test
    void rowsStayWithin24To26PixelHeightBudget() {
        assertTrue(ShOverlayConfigLayout.ROW_HEIGHT >= 24 && ShOverlayConfigLayout.ROW_HEIGHT <= 26);
        assertEquals(ShOverlayConfigLayout.ROW_HEIGHT + ShOverlayConfigLayout.ROW_GAP,
                ShOverlayConfigLayout.rowPitch());
        assertEquals(3 * ShOverlayConfigLayout.ROW_HEIGHT + 2 * ShOverlayConfigLayout.ROW_GAP,
                ShOverlayConfigLayout.contentHeight(3));
        assertEquals(0, ShOverlayConfigLayout.contentHeight(0));
        assertEquals(0, ShOverlayConfigLayout.contentHeight(-5));
    }

    @Test
    void scrollIsClampedToContentBounds() {
        int viewportHeight = 100;
        assertEquals(0, ShOverlayConfigLayout.maxScroll(3, viewportHeight));
        assertEquals(10 * ShOverlayConfigLayout.rowPitch() - ShOverlayConfigLayout.ROW_GAP - viewportHeight,
                ShOverlayConfigLayout.maxScroll(10, viewportHeight));
        assertEquals(0, ShOverlayConfigLayout.clampScroll(-20, 10, viewportHeight));
        assertEquals(ShOverlayConfigLayout.maxScroll(10, viewportHeight),
                ShOverlayConfigLayout.clampScroll(99999, 10, viewportHeight));
        assertEquals(40, ShOverlayConfigLayout.clampScroll(40, 10, viewportHeight));
    }

    @Test
    void rowsAndControlsArePositionedInsideViewportWidth() {
        ShOverlayConfigLayout.Rect viewport = ShOverlayConfigLayout.rowsViewport(480, 270);
        ShOverlayConfigLayout.Rect row = ShOverlayConfigLayout.rowRect(2, 10, 480, 270);
        assertEquals(viewport.x(), row.x());
        assertEquals(viewport.width(), row.width());
        assertEquals(ShOverlayConfigLayout.ROW_HEIGHT, row.height());
        assertEquals(viewport.y() + 2 * ShOverlayConfigLayout.rowPitch() - 10, row.y());

        ShOverlayConfigLayout.Rect control = ShOverlayConfigLayout.controlRect(row);
        assertTrue(control.x() >= row.x());
        assertTrue(control.right() <= row.right());
        assertTrue(control.y() >= row.y());
        assertTrue(control.bottom() <= row.bottom());
        assertTrue(control.width() >= ShOverlayConfigLayout.CONTROL_MIN_WIDTH);
        assertTrue(control.width() <= ShOverlayConfigLayout.CONTROL_MAX_WIDTH);
        assertTrue(ShOverlayConfigLayout.labelWidth(row, control) > 0);
    }

    @Test
    void visibleRowsOnlyIncludeViewportWindow() {
        List<Integer> visible = ShOverlayConfigLayout.visibleRowIndices(20, 0, 480, 270);
        assertFalse(visible.isEmpty());
        assertTrue(visible.contains(0));
        assertFalse(visible.contains(19));
        for (int i = 1; i < visible.size(); i++) {
            assertEquals(visible.get(i - 1) + 1, visible.get(i));
        }
        int maxScroll = ShOverlayConfigLayout.maxScroll(20, ShOverlayConfigLayout.rowsViewport(480, 270).height());
        List<Integer> scrolled = ShOverlayConfigLayout.visibleRowIndices(20, maxScroll, 480, 270);
        assertTrue(scrolled.contains(19));
        assertFalse(scrolled.contains(0));
        assertTrue(ShOverlayConfigLayout.visibleRowIndices(0, 0, 480, 270).isEmpty());
    }

    @Test
    void navItemsAreStackedAndInsideSidebar() {
        ShOverlayConfigLayout.Rect sidebar = ShOverlayConfigLayout.sidebarRect(480, 270);
        ShOverlayConfigLayout.Rect first = ShOverlayConfigLayout.navItemRect(0, 8, 480, 270);
        ShOverlayConfigLayout.Rect second = ShOverlayConfigLayout.navItemRect(1, 8, 480, 270);
        int gap = ShOverlayConfigLayout.navItemGap(8, 270);
        assertEquals(ShOverlayConfigLayout.NAV_ITEM_HEIGHT + gap, second.y() - first.y());
        assertTrue(first.x() >= sidebar.x());
        assertTrue(first.right() <= sidebar.right());
        assertEquals(24, first.height());
        ShOverlayConfigLayout.Rect last = ShOverlayConfigLayout.navItemRect(7, 8, 480, 270);
        assertTrue(last.bottom() <= sidebar.bottom());
        assertEquals(24, last.height());
    }

    @Test
    void allEightNavItemsFitAtMinimumHeight() {
        assertEquals(0, ShOverlayConfigLayout.navItemGap(8, 270));
        for (int i = 0; i < 8; i++) {
            ShOverlayConfigLayout.Rect item = ShOverlayConfigLayout.navItemRect(i, 8, 480, 270);
            assertEquals(24, item.height(), "item " + i);
        }
        ShOverlayConfigLayout.Rect last = ShOverlayConfigLayout.navItemRect(7, 8, 480, 270);
        assertTrue(last.bottom() <= ShOverlayConfigLayout.sidebarRect(480, 270).bottom());
    }

    @Test
    void navItemsKeepNormalGapOnTallScreens() {
        assertEquals(ShOverlayConfigLayout.NAV_ITEM_GAP, ShOverlayConfigLayout.navItemGap(8, 360));
        ShOverlayConfigLayout.Rect first = ShOverlayConfigLayout.navItemRect(0, 8, 480, 360);
        ShOverlayConfigLayout.Rect second = ShOverlayConfigLayout.navItemRect(1, 8, 480, 360);
        assertEquals(ShOverlayConfigLayout.NAV_ITEM_HEIGHT + ShOverlayConfigLayout.NAV_ITEM_GAP,
                second.y() - first.y());
    }

    @Test
    void bottomButtonsAreCenteredAndOrdered() {
        ShOverlayConfigLayout.BottomButtons buttons = ShOverlayConfigLayout.bottomButtons(
                480, 270, 96, 34);
        ShOverlayConfigLayout.Rect edit = buttons.editHud();
        ShOverlayConfigLayout.Rect done = buttons.done();
        assertEquals(edit.right() + ShOverlayConfigLayout.BOTTOM_BUTTON_GAP, done.x());
        assertEquals(ShOverlayConfigLayout.BOTTOM_BUTTON_HEIGHT, edit.height());
        assertEquals(ShOverlayConfigLayout.BOTTOM_BUTTON_HEIGHT, done.height());
        int groupWidth = done.right() - edit.x();
        assertEquals(240, edit.x() + groupWidth / 2, 1);
        assertEquals(270 - ShOverlayConfigLayout.BOTTOM_BAR_HEIGHT + 7, edit.y());
        assertEquals(edit, buttons.buttonAt(edit.x() + 1, edit.y() + 1));
        assertEquals(done, buttons.buttonAt(done.right() - 1, done.bottom() - 1));
    }

    @Test
    void bottomButtonsShrinkOnNarrowScreens() {
        ShOverlayConfigLayout.BottomButtons buttons = ShOverlayConfigLayout.bottomButtons(
                180, 200, 120, 80);
        assertTrue(buttons.editHud().x() >= ShOverlayConfigLayout.BOTTOM_SIDE_MARGIN);
        assertTrue(buttons.done().right() <= 180 - ShOverlayConfigLayout.BOTTOM_SIDE_MARGIN);
        assertTrue(buttons.editHud().right() <= buttons.done().x());
        assertTrue(buttons.editHud().width() > 0);
        assertTrue(buttons.done().width() > 0);
    }
}
