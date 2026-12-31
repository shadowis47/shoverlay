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

    /** Скрывать ли строку версии игры и загрузчика в левом нижнем углу. */
    public static boolean shouldHideVersion(ShOverlayConfig.MainMenu menu) {
        return menu != null && menu.enabled && menu.hideVersion;
    }

    /** Скрывать ли уведомление об авторских правах в правом нижнем углу. */
    public static boolean shouldHideCopyright(ShOverlayConfig.MainMenu menu) {
        return menu != null && menu.enabled && menu.hideCopyright;
    }

    /** Скрывать ли кнопку Realms в главном меню. */
    public static boolean shouldHideRealms(ShOverlayConfig.MainMenu menu) {
        return menu != null && menu.enabled && menu.hideRealms;
    }

    /**
     * Убирает пустой ряд после удаления кнопки (например, Realms): если на высоте
     * {@code removedY} не осталось других виджетов, все ряды ниже сдвигаются вверх
     * вплотную к предыдущему ряду с шагом {@link #ROW_SPACING}. Если ряд занят
     * (например, кнопка Mod Menu в режиме SHRINK) или ниже ничего нет, координаты
     * не меняются. Возвращает {@code true}, если был выполнен сдвиг.
     */
    public static boolean compactRowsAfterRemoval(List<Widget> widgets, int removedY) {
        if (widgets == null || widgets.isEmpty()) {
            return false;
        }
        int previousRowY = Integer.MIN_VALUE;
        int nextRowY = Integer.MAX_VALUE;
        for (Widget widget : widgets) {
            if (widget == null || widget.getWidth() <= 0 || widget.getHeight() <= 0) {
                continue;
            }
            int y = widget.getY();
            if (Math.abs(y - removedY) <= 1) {
                return false;
            }
            if (y < removedY) {
                previousRowY = Math.max(previousRowY, y);
            } else if (y > removedY) {
                nextRowY = Math.min(nextRowY, y);
            }
        }
        if (nextRowY == Integer.MAX_VALUE) {
            return false;
        }
        int targetNextY = previousRowY != Integer.MIN_VALUE ? previousRowY + ROW_SPACING : removedY;
        int shift = targetNextY - nextRowY;
        if (shift == 0) {
            return false;
        }
        for (Widget widget : widgets) {
            if (widget != null && widget.getWidth() > 0 && widget.getHeight() > 0 && widget.getY() >= nextRowY) {
                widget.setY(widget.getY() + shift);
            }
        }
        return true;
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

        List<List<Widget>> visualRows = new ArrayList<>();
        for (List<Widget> row : rows) {
            visualRows.addAll(expandRow(row));
        }
        int blockHeight = (visualRows.size() - 1) * ROW_SPACING + BUTTON_HEIGHT;
        int startY = Math.max(0, (screenHeight - blockHeight) / 2);

        for (int rowIndex = 0; rowIndex < visualRows.size(); rowIndex++) {
            List<Widget> row = visualRows.get(rowIndex);
            row.sort(Comparator.comparingInt(Widget::getX).thenComparingInt(Widget::getWidth));
            int targetY = startY + rowIndex * ROW_SPACING;
            layoutRow(row, targetY);
        }
    }

    /**
     * Разбивает исходный ряд на визуальные строки, чтобы дополнительные широкие кнопки
     * и лишние левые квадратные кнопки не накладывались на основную кнопку.
     */
    private static List<List<Widget>> expandRow(List<Widget> row) {
        row.sort(Comparator.comparingInt(Widget::getX).thenComparingInt(Widget::getWidth));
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

        List<List<Widget>> result = new ArrayList<>();
        if (!full.isEmpty()) {
            Widget main = full.get(0);
            int mainX = main.getX();
            List<Widget> leftSquares = new ArrayList<>();
            List<Widget> rightSquares = new ArrayList<>();
            for (Widget square : squares) {
                if (square.getX() < mainX) {
                    leftSquares.add(square);
                } else {
                    rightSquares.add(square);
                }
            }
            List<Widget> mainRow = new ArrayList<>();
            mainRow.add(main);
            mainRow.addAll(rightSquares);
            if (!leftSquares.isEmpty()) {
                mainRow.add(leftSquares.get(0));
            }
            result.add(mainRow);
            for (int i = 1; i < full.size(); i++) {
                List<Widget> extraFullRow = new ArrayList<>();
                extraFullRow.add(full.get(i));
                result.add(extraFullRow);
            }
            if (leftSquares.size() > 1) {
                result.add(new ArrayList<>(leftSquares.subList(1, leftSquares.size())));
            }
            return result;
        }
        if (!half.isEmpty()) {
            int firstOriginalX = half.get(0).getX();
            List<Widget> leftSquares = new ArrayList<>();
            List<Widget> rightSquares = new ArrayList<>();
            for (Widget square : squares) {
                if (square.getX() < firstOriginalX) {
                    leftSquares.add(square);
                } else {
                    rightSquares.add(square);
                }
            }
            List<Widget> mainRow = new ArrayList<>(half);
            mainRow.addAll(rightSquares);
            if (!leftSquares.isEmpty()) {
                mainRow.add(leftSquares.get(0));
            }
            result.add(mainRow);
            if (leftSquares.size() > 1) {
                result.add(new ArrayList<>(leftSquares.subList(1, leftSquares.size())));
            }
            return result;
        }
        result.add(new ArrayList<>(row));
        return result;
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

            int squareRightX = targetX + main.getWidth() + FULL_BUTTON_SIDE_GAP;
            int squareLeftX = Math.max(0, targetX - LEFT_ICON_OFFSET);
            int rightCursorX = squareRightX;
            int leftCursorX = squareLeftX;
            for (Widget square : squaresByOriginalX) {
                boolean rightSide = square.getX() >= mainOriginalX;
                if (rightSide) {
                    square.setX(rightCursorX);
                    rightCursorX += square.getWidth() + HALF_BUTTON_GAP;
                } else {
                    square.setX(leftCursorX);
                    leftCursorX += square.getWidth() + HALF_BUTTON_GAP;
                }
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
            int rightCursorX = rightWingX;
            for (Widget square : squaresByOriginalX) {
                boolean leftSide = square.getX() < firstOriginalX;
                if (leftSide) {
                    square.setX(leftWingX);
                } else {
                    square.setX(rightCursorX);
                    rightCursorX += square.getWidth() + HALF_BUTTON_GAP;
                }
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
