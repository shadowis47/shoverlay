package com.shadowis.shoverlay;

import java.util.ArrayList;
import java.util.List;

/**
 * Чистая геометрия экрана редактирования HUD (ShOverlayHudEditorScreen):
 * компактная нижняя панель с тремя кнопками, сетка и проверка попадания мышью.
 * Не зависит от Minecraft/Fabric, поэтому покрывается JUnit 5-тестами.
 */
public final class ShOverlayHudEditorLayout {
    public static final int BUTTON_HEIGHT = 20;
    public static final int PANEL_PADDING = 4;
    public static final int BUTTON_GAP = 4;
    public static final int PANEL_BOTTOM_MARGIN = 8;
    public static final int MIN_BUTTON_WIDTH = 56;
    public static final int BUTTON_TEXT_PADDING = 12;
    public static final int SCREEN_SIDE_MARGIN = 4;

    private ShOverlayHudEditorLayout() {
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

    /**
     * Нижняя панель с тремя кнопками: [ Сетка ], [ Сбросить позиции ], [ Назад ].
     * Все кнопки одной высоты, не пересекаются и при нехватке места пропорционально сжимаются,
     * чтобы панель оставалась в пределах экрана.
     */
    public record PanelLayout(Rect panel, Rect gridButton, Rect resetButton, Rect backButton) {
        public Rect buttonAt(double mouseX, double mouseY) {
            if (gridButton.contains(mouseX, mouseY)) {
                return gridButton;
            }
            if (resetButton.contains(mouseX, mouseY)) {
                return resetButton;
            }
            if (backButton.contains(mouseX, mouseY)) {
                return backButton;
            }
            return null;
        }
    }

    public static PanelLayout panelLayout(int screenWidth, int screenHeight,
                                          int gridTextWidth, int resetTextWidth, int backTextWidth) {
        int[] widths = {
                Math.max(MIN_BUTTON_WIDTH, gridTextWidth + BUTTON_TEXT_PADDING * 2),
                Math.max(MIN_BUTTON_WIDTH, resetTextWidth + BUTTON_TEXT_PADDING * 2),
                Math.max(MIN_BUTTON_WIDTH, backTextWidth + BUTTON_TEXT_PADDING * 2)
        };
        int available = Math.max(0, screenWidth - SCREEN_SIDE_MARGIN * 2);
        int fixed = PANEL_PADDING * 2 + BUTTON_GAP * 2;
        int maxButtons = Math.max(0, available - fixed);
        int total = widths[0] + widths[1] + widths[2];
        if (total > maxButtons && total > 0) {
            int left = maxButtons;
            int[] scaled = new int[3];
            for (int i = 0; i < 2; i++) {
                scaled[i] = (int) Math.floor((long) maxButtons * widths[i] / total);
                left -= scaled[i];
            }
            scaled[2] = Math.max(0, left);
            widths = scaled;
        }

        int buttonsWidth = widths[0] + widths[1] + widths[2] + BUTTON_GAP * 2;
        int panelWidth = Math.min(available, buttonsWidth + PANEL_PADDING * 2);
        int panelHeight = BUTTON_HEIGHT + PANEL_PADDING * 2;
        int panelX = (screenWidth - panelWidth) / 2;
        int panelY = Math.max(0, screenHeight - PANEL_BOTTOM_MARGIN - panelHeight);
        Rect panel = new Rect(panelX, panelY, panelWidth, panelHeight);

        int buttonY = panelY + PANEL_PADDING;
        int startX = panelX + Math.max(0, (panelWidth - buttonsWidth) / 2);
        Rect grid = new Rect(startX, buttonY, widths[0], BUTTON_HEIGHT);
        Rect reset = new Rect(grid.right() + BUTTON_GAP, buttonY, widths[1], BUTTON_HEIGHT);
        Rect back = new Rect(reset.right() + BUTTON_GAP, buttonY, widths[2], BUTTON_HEIGHT);
        return new PanelLayout(panel, grid, reset, back);
    }

    /** Позиции тонких линий магнитной сетки от 0 до length включительно с шагом step. */
    public static List<Integer> gridPositions(int length, int step) {
        List<Integer> positions = new ArrayList<>();
        if (length < 0 || step <= 0) {
            return positions;
        }
        for (int pos = 0; pos <= length; pos += step) {
            positions.add(pos);
        }
        return positions;
    }
}
