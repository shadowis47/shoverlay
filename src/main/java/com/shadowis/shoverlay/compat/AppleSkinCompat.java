package com.shadowis.shoverlay.compat;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Опциональная совместимость с AppleSkin (id {@code appleskin}).
 * <p>
 * Мод не ссылается на классы AppleSkin напрямую: наличие определяется через
 * {@link FabricLoader#isModLoaded(String)}. AppleSkin добавляет в список подсказки предмета
 * специальную строку {@code squeek.appleskin.client.TooltipOverlayHandler$FoodOverlayTextComponent};
 * строка прочности ShOverlay вставляется перед ней (если она уже есть в списке), иначе в конец.
 * Класс строки определяется по имени без жёстких ссылок, поэтому обновления AppleSkin не ломают
 * ShOverlay, а без AppleSkin ничего не меняется.
 */
public final class AppleSkinCompat {
    public static final String MOD_ID = "appleskin";
    /** Маркер имени класса строки FoodOverlay AppleSkin. */
    public static final String FOOD_OVERLAY_CLASS_MARKER = "FoodOverlayTextComponent";

    private AppleSkinCompat() {
    }

    /** Установлен ли AppleSkin в данный момент. */
    public static boolean isLoaded() {
        return FabricLoader.getInstance().isModLoaded(MOD_ID);
    }

    /** Версия установленного AppleSkin (пусто, если AppleSkin нет). */
    public static Optional<String> version() {
        return FabricLoader.getInstance()
                .getModContainer(MOD_ID)
                .map(container -> container.getMetadata().getVersion().getFriendlyString());
    }

    /** Является ли строка подсказки специальной строкой FoodOverlay от AppleSkin. */
    public static boolean isAppleSkinFoodLine(Object line) {
        return line != null && line.getClass().getName().contains(FOOD_OVERLAY_CLASS_MARKER);
    }

    /**
     * Чистая функция: индекс вставки строки ShOverlay в список подсказки.
     * Возвращает индекс первой строки AppleSkin FoodOverlay, иначе размер списка (в конец).
     */
    public static <T> int insertionIndex(List<T> lines, Predicate<T> isAppleSkinFoodLine) {
        if (lines == null || lines.isEmpty()) {
            return 0;
        }
        int size = lines.size();
        if (isAppleSkinFoodLine != null) {
            for (int i = 0; i < size; i++) {
                if (isAppleSkinFoodLine.test(lines.get(i))) {
                    return i;
                }
            }
        }
        return size;
    }

    /** Индекс вставки для реального списка строк подсказки. */
    public static int insertionIndexForLines(List<?> lines) {
        return insertionIndex(lines, AppleSkinCompat::isAppleSkinFoodLine);
    }

    /** Пишет в лог обнаруженную версию AppleSkin; без мода ничего не пишет и не падает. */
    public static void logStatus(Logger logger) {
        version().ifPresent(version -> logger.info(
                "AppleSkin {} detected: durability tooltip is placed before AppleSkin food overlay lines.",
                version));
    }
}
