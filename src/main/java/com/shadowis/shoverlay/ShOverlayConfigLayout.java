package com.shadowis.shoverlay;

import java.util.ArrayList;
import java.util.List;

/**
 * Чистая геометрия минималистичного двухколоночного экрана настроек ShOverlay:
 * левая панель навигации (~140 px), правая область со скроллируемыми строками
 * высотой 24–26 px и нижняя панель действий. Не зависит от Minecraft/Fabric,
 * поэтому покрывается JUnit 5-тестами.
 */
public final class ShOverlayConfigLayout {
    public static final int SIDEBAR_WIDTH = 140;
    public static final int SIDEBAR_NAV_TOP = 40;
    public static final int NAV_ITEM_HEIGHT = 24;
    public static final int NAV_ITEM_GAP = 2;
    public static final int NAV_SIDE_MARGIN = 6;

    public static final int CONTENT_MARGIN_X = 12;
    public static final int ROWS_TOP = 36;
    public static final int ROWS_BOTTOM_GAP = 6;
    public static final int ROW_HEIGHT = 24;
    public static final int ROW_GAP = 2;
    public static final int ROW_CONTROL_INSET = 8;
    public static final int CONTROL_HEIGHT = 18;
    public static final int CONTROL_MIN_WIDTH = 80;
    public static final int CONTROL_MAX_WIDTH = 160;

    public static final int BOTTOM_BAR_HEIGHT = 34;
    public static final int BOTTOM_BUTTON_HEIGHT = 20;
    public static final int BOTTOM_BUTTON_MARGIN = 7;
    public static final int BOTTOM_BUTTON_GAP = 6;
    public static final int BOTTOM_SIDE_MARGIN = 8;
    public static final int BOTTOM_MIN_EDIT_WIDTH = 90;
    public static final int BOTTOM_MIN_DONE_WIDTH = 56;
    public static final int BOTTOM_TEXT_PADDING = 20;

    private ShOverlayConfigLayout() {
    }

    public record Rect(int x, int y, int width, int height) {
        public boolean contains(double mouseX, double mouseY) {
            return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
        }

        public int right() {
            return x + width;
        }

        public int bottom() {
            return y + height;
        }
    }

    public record BottomButtons(Rect editHud, Rect done) {
        public Rect buttonAt(double mouseX, double mouseY) {
            if (editHud.contains(mouseX, mouseY)) {
                return editHud;
            }
            if (done.contains(mouseX, mouseY)) {
                return done;
            }
            return null;
        }
    }

    public static int sidebarWidth(int screenWidth) {
        int preferred = SIDEBAR_WIDTH;
        if (screenWidth < 320) {
            preferred = Math.max(80, screenWidth * 2 / 5);
        }
        return Math.max(0, Math.min(preferred, Math.max(0, screenWidth - 120)));
    }

    public static Rect sidebarRect(int screenWidth, int screenHeight) {
        int barTop = screenHeight - BOTTOM_BAR_HEIGHT;
        return new Rect(0, 0, sidebarWidth(screenWidth), Math.max(0, barTop));
    }

    public static Rect contentRect(int screenWidth, int screenHeight) {
        int sidebar = sidebarWidth(screenWidth);
        int barTop = screenHeight - BOTTOM_BAR_HEIGHT;
        return new Rect(sidebar, 0, Math.max(0, screenWidth - sidebar), Math.max(0, barTop));
    }

    public static Rect bottomBarRect(int screenWidth, int screenHeight) {
        return new Rect(0, Math.max(0, screenHeight - BOTTOM_BAR_HEIGHT), screenWidth, BOTTOM_BAR_HEIGHT);
    }

    /**
     * Промежуток между пунктами навигации: обычно {@link #NAV_ITEM_GAP}, но на низких
     * экранах сжимается, чтобы все пункты помещались в боковую панель полной высотой.
     */
    public static int navItemGap(int itemCount, int screenHeight) {
        if (itemCount <= 1) {
            return NAV_ITEM_GAP;
        }
        int maxBottom = Math.max(0, screenHeight - BOTTOM_BAR_HEIGHT - 2);
        int available = Math.max(0, maxBottom - SIDEBAR_NAV_TOP);
        int free = available - itemCount * NAV_ITEM_HEIGHT;
        int gap = (int) Math.floor((double) free / (itemCount - 1));
        return Math.max(0, Math.min(NAV_ITEM_GAP, gap));
    }

    public static Rect navItemRect(int index, int itemCount, int screenWidth, int screenHeight) {
        int sidebar = sidebarWidth(screenWidth);
        int inset = Math.max(2, Math.min(NAV_SIDE_MARGIN, sidebar / 4));
        int width = Math.max(0, sidebar - inset * 2);
        int gap = navItemGap(itemCount, screenHeight);
        int y = SIDEBAR_NAV_TOP + index * (NAV_ITEM_HEIGHT + gap);
        int maxBottom = Math.max(0, screenHeight - BOTTOM_BAR_HEIGHT - 2);
        int height = Math.max(0, Math.min(NAV_ITEM_HEIGHT, maxBottom - y));
        return new Rect(inset, y, width, height);
    }

    public static Rect rowsViewport(int screenWidth, int screenHeight) {
        Rect content = contentRect(screenWidth, screenHeight);
        int x = content.x() + CONTENT_MARGIN_X;
        int y = ROWS_TOP;
        int width = Math.max(0, content.width() - CONTENT_MARGIN_X * 2);
        int height = Math.max(0, content.bottom() - ROWS_BOTTOM_GAP - y);
        return new Rect(x, y, width, height);
    }

    public static int rowPitch() {
        return ROW_HEIGHT + ROW_GAP;
    }

    public static int contentHeight(int rowCount) {
        if (rowCount <= 0) {
            return 0;
        }
        return rowCount * ROW_HEIGHT + (rowCount - 1) * ROW_GAP;
    }

    public static int maxScroll(int rowCount, int viewportHeight) {
        return Math.max(0, contentHeight(rowCount) - Math.max(0, viewportHeight));
    }

    public static int clampScroll(int scroll, int rowCount, int viewportHeight) {
        return Math.max(0, Math.min(scroll, maxScroll(rowCount, viewportHeight)));
    }

    public static Rect rowRect(int index, int scroll, int screenWidth, int screenHeight) {
        Rect viewport = rowsViewport(screenWidth, screenHeight);
        int y = viewport.y() + index * rowPitch() - scroll;
        return new Rect(viewport.x(), y, viewport.width(), ROW_HEIGHT);
    }

    /** Прямоугольник правого контрола (переключатель, значение или ползунок) внутри строки. */
    public static Rect controlRect(Rect rowRect) {
        int width = Math.max(CONTROL_MIN_WIDTH, rowRect.width() / 3);
        width = Math.min(CONTROL_MAX_WIDTH, Math.min(width, rowRect.width()));
        int x = rowRect.right() - ROW_CONTROL_INSET - width;
        int y = rowRect.y() + (rowRect.height() - CONTROL_HEIGHT) / 2;
        return new Rect(x, y, width, CONTROL_HEIGHT);
    }

    /** Ширина области подписи слева от правого контрола. */
    public static int labelWidth(Rect rowRect, Rect controlRect) {
        return Math.max(0, controlRect.x() - rowRect.x() - ROW_CONTROL_INSET);
    }

    public static List<Integer> visibleRowIndices(int rowCount, int scroll, int screenWidth, int screenHeight) {
        List<Integer> visible = new ArrayList<>();
        Rect viewport = rowsViewport(screenWidth, screenHeight);
        for (int i = 0; i < rowCount; i++) {
            Rect row = rowRect(i, scroll, screenWidth, screenHeight);
            if (row.bottom() > viewport.y() && row.y() < viewport.bottom()) {
                visible.add(i);
            }
        }
        return visible;
    }

    public static BottomButtons bottomButtons(int screenWidth, int screenHeight,
                                              int editTextWidth, int doneTextWidth) {
        int[] widths = {
                Math.max(BOTTOM_MIN_EDIT_WIDTH, editTextWidth + BOTTOM_TEXT_PADDING),
                Math.max(BOTTOM_MIN_DONE_WIDTH, doneTextWidth + BOTTOM_TEXT_PADDING)
        };
        int available = Math.max(0, screenWidth - BOTTOM_SIDE_MARGIN * 2);
        int maxButtons = Math.max(0, available - BOTTOM_BUTTON_GAP);
        int total = widths[0] + widths[1];
        if (total > maxButtons && total > 0) {
            int left = maxButtons;
            int[] scaled = new int[2];
            scaled[0] = (int) Math.floor((long) maxButtons * widths[0] / total);
            left -= scaled[0];
            scaled[1] = Math.max(0, left);
            widths = scaled;
        }
        int groupWidth = widths[0] + widths[1] + BOTTOM_BUTTON_GAP;
        int startX = Math.max(BOTTOM_SIDE_MARGIN, (screenWidth - groupWidth) / 2);
        int barTop = Math.max(0, screenHeight - BOTTOM_BAR_HEIGHT);
        int y = barTop + (BOTTOM_BAR_HEIGHT - BOTTOM_BUTTON_HEIGHT) / 2;
        Rect edit = new Rect(startX, y, widths[0], BOTTOM_BUTTON_HEIGHT);
        Rect done = new Rect(edit.right() + BOTTOM_BUTTON_GAP, y, widths[1], BOTTOM_BUTTON_HEIGHT);
        return new BottomButtons(edit, done);
    }
}
