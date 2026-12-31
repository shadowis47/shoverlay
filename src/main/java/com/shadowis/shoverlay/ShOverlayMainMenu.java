package com.shadowis.shoverlay;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Чистая логика оформления главного меню (TitleScreen): выбор фона,
 * левое выравнивание кнопок с отступом 24–32 px и вертикальным центрированием.
 * Не зависит от Minecraft/Fabric, поэтому проверяется JUnit 5-тестами.
 */
public final class ShOverlayMainMenu {
    /** Размер тайла фоновой текстуры блока в пикселях (как в Screen#renderMenuBackgroundTexture). */
    public static final int TILE_SIZE = 32;
    /** Полупрозрачный чёрный оверлей 50% поверх текстуры блока. */
    public static final int BG_OVERLAY_COLOR = 0x80000000;

    /** Левый отступ основной колонки кнопок главного меню (в диапазоне 24–32 px). */
    public static final int LEFT_MARGIN = 28;
    public static final int BUTTON_HEIGHT = 20;
    public static final int ROW_SPACING = 24;
    public static final int FULL_BUTTON_WIDTH = 200;
    public static final int HALF_BUTTON_WIDTH = 98;
    public static final int HALF_BUTTON_GAP = 4;
    public static final int SIDE_ICON_SIZE = 20;
    /** На сколько квадратная кнопка языка выступает левее основной колонки (как в ванили). */
    public static final int LEFT_ICON_OFFSET = 24;
    /** Отступ квадратной кнопки специальных возможностей правее пары кнопок. */
    public static final int RIGHT_ICON_GAP = 4;
    /** Отступ иконки Mod Menu правее широкой кнопки (стиль ICON). */
    public static final int FULL_BUTTON_SIDE_GAP = 8;

    private static final ShOverlayMainMenuBackground[] RANDOM_BLOCKS = {
            ShOverlayMainMenuBackground.DIRT,
            ShOverlayMainMenuBackground.COBBLESTONE,
            ShOverlayMainMenuBackground.END_STONE,
            ShOverlayMainMenuBackground.NETHERRACK
    };

    /**
     * Адаптер элемента интерфейса для чистой раскладки без зависимости от Minecraft.
     */
    public interface Widget {
        int getX();

        int getY();

        int getWidth();

        int getHeight();

        void setX(int x);

        void setY(int y);
    }

    private ShOverlayMainMenu() {
    }

    /** Количество блоков, доступных для случайного выбора фона. */
    public static int randomBlockCount() {
        return RANDOM_BLOCKS.length;
    }

    /** Возвращает блок для случайного индекса (безопасно для любого целого). */
    public static ShOverlayMainMenuBackground randomBlock(int index) {
        return RANDOM_BLOCKS[Math.floorMod(index, RANDOM_BLOCKS.length)];
    }

    /**
     * Подбирает конкретный блок для режима RANDOM.
     *
     * @param randomChoice заранее выбранный блок (может быть null)
     * @param fallbackIndex индекс для выбора, если randomChoice ещё не задан
     */
    public static ShOverlayMainMenuBackground resolveBackground(
            ShOverlayMainMenuBackground mode, ShOverlayMainMenuBackground randomChoice, int fallbackIndex) {
        ShOverlayMainMenuBackground normalized = mode == null ? ShOverlayMainMenuBackground.RANDOM : mode;
        if (normalized == ShOverlayMainMenuBackground.VANILLA) {
            return ShOverlayMainMenuBackground.VANILLA;
        }
        if (normalized == ShOverlayMainMenuBackground.RANDOM) {
            if (randomChoice != null && randomChoice.hasBlockTexture()) {
                return randomChoice;
            }
            return randomBlock(fallbackIndex);
        }
        return normalized;
    }

    /** Нужно ли заменять панораму текстурой блока для выбранного режима. */
    public static boolean replacesPanorama(ShOverlayMainMenuBackground mode) {
        ShOverlayMainMenuBackground normalized = mode == null ? ShOverlayMainMenuBackground.RANDOM : mode;
        return normalized != ShOverlayMainMenuBackground.VANILLA;
    }

    /** Скрывать ли логотип MINECRAFT и подзаголовок Edition при текущих настройках. */
    public static boolean shouldHideLogo(ShOverlayConfig.MainMenu menu) {
        return menu != null && menu.enabled && menu.hideLogo;
    }

    /** Скрывать ли жёлтый текст сплэша независимо от логотипа. */
    public static boolean shouldHideSplash(ShOverlayConfig.MainMenu menu) {
        return menu != null && menu.enabled && menu.hideSplash;
    }

    /**
     * Левое выравнивание и вертикальное центрирование кнопок главного меню.
     * Раскладка идемпотентна: повторное применение на уже выровненных кнопках
     * (в том числе добавленных Mod Menu) даёт те же координаты.
     */
    public static void layoutLeftAligned(List<Widget> widgets, int screenHeight) {
        if (widgets == null || widgets.isEmpty()) {
            return;
        }

        List<Widget> sorted = new ArrayList<>();
        for (Widget widget : widgets) {
            if (widget != null && widget.getWidth() > 0 && widget.getHeight() > 0) {
                sorted.add(widget);
            }
        }
        if (sorted.isEmpty()) {
            return;
        }
        sorted.sort(Comparator.comparingInt(Widget::getY)
                .thenComparingInt(Widget::getX)
                .thenComparingInt(Widget::getWidth));

        List<List<Widget>> rows = new ArrayList<>();
        List<Widget> currentRow = new ArrayList<>();
        int rowY = sorted.get(0).getY();
        for (Widget widget : sorted) {
            if (!currentRow.isEmpty() && Math.abs(widget.getY() - rowY) > 1) {
                rows.add(currentRow);
                currentRow = new ArrayList<>();
                rowY = widget.getY();
            }
            currentRow.add(widget);
        }
        rows.add(currentRow);

        int blockHeight = (rows.size() - 1) * ROW_SPACING + BUTTON_HEIGHT;
        int startY = Math.max(0, (screenHeight - blockHeight) / 2);

        for (int rowIndex = 0; rowIndex < rows.size(); rowIndex++) {
            List<Widget> row = rows.get(rowIndex);
            row.sort(Comparator.comparingInt(Widget::getX).thenComparingInt(Widget::getWidth));
            int targetY = startY + rowIndex * ROW_SPACING;
            layoutRow(row, targetY);
        }
    }

    private static void layoutRow(List<Widget> row, int targetY) {
        List<Widget> full = new ArrayList<>();
        List<Widget> half = new ArrayList<>();
        List<Widget> squares = new ArrayList<>();
        for (Widget widget : row) {
            int width = widget.getWidth();
            int height = widget.getHeight();
            if (width <= 24 && height <= 24) {
                squares.add(widget);
            } else if (width >= 150) {
                full.add(widget);
            } else {
                half.add(widget);
            }
        }

        // Сохраняем исходный порядок по X до изменения координат.
        List<Widget> squaresByOriginalX = new ArrayList<>(squares);
        squaresByOriginalX.sort(Comparator.comparingInt(Widget::getX));

        if (!full.isEmpty()) {
            Widget main = full.get(0);
            int mainOriginalX = main.getX();
            int targetX = LEFT_MARGIN;
            main.setX(targetX);
            main.setY(targetY);

            // Дополнительные широкие кнопки в том же ряду (если появятся) ставим ниже/правее без наложения.
            for (int i = 1; i < full.size(); i++) {
                Widget extra = full.get(i);
                extra.setX(targetX);
                extra.setY(targetY);
            }

            int squareRightX = targetX + main.getWidth() + FULL_BUTTON_SIDE_GAP;
            int squareLeftX = Math.max(0, targetX - LEFT_ICON_OFFSET);
            for (Widget square : squaresByOriginalX) {
                boolean rightSide = square.getX() >= mainOriginalX;
                square.setX(rightSide ? squareRightX : squareLeftX);
                square.setY(targetY);
            }
        } else if (!half.isEmpty()) {
            int firstOriginalX = half.get(0).getX();
            int cursorX = LEFT_MARGIN;
            for (Widget button : half) {
                button.setX(cursorX);
                button.setY(targetY);
                cursorX += button.getWidth() + HALF_BUTTON_GAP;
            }
            int rightEdge = cursorX - HALF_BUTTON_GAP;
            int leftWingX = Math.max(0, LEFT_MARGIN - LEFT_ICON_OFFSET);
            int rightWingX = rightEdge + RIGHT_ICON_GAP;
            for (Widget square : squaresByOriginalX) {
                boolean leftSide = square.getX() < firstOriginalX;
                square.setX(leftSide ? leftWingX : rightWingX);
                square.setY(targetY);
            }
        } else {
            int cursorX = LEFT_MARGIN;
            for (Widget square : squaresByOriginalX) {
                square.setX(cursorX);
                square.setY(targetY);
                cursorX += square.getWidth() + HALF_BUTTON_GAP;
            }
        }
    }
}
