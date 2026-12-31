package com.shadowis.shoverlay;

import com.shadowis.shoverlay.compat.AppleSkinCompat;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Прочность предмета в его описании (подсказке).
 * Показывается для предметов с прочностью (инструменты, оружие, броня и т.п.),
 * если в настройках включён параметр durabilityTooltip.
 */
public final class ShOverlayDurability {
    /** Больше этого процента — зелёный цвет. */
    public static final int GREEN_ABOVE_PERCENT = ShOverlayDurabilityMath.GREEN_ABOVE_PERCENT;
    /** Больше этого процента — жёлтый цвет, иначе красный. */
    public static final int YELLOW_ABOVE_PERCENT = ShOverlayDurabilityMath.YELLOW_ABOVE_PERCENT;

    private ShOverlayDurability() {
    }

    /** Добавляет строку прочности в список строк описания предмета (вызывается из ItemTooltipCallback). */
    public static void appendTooltip(ItemStack stack, List<Component> lines) {
        if (!ShOverlayConfig.get().durabilityTooltip) {
            return;
        }
        Component line = durabilityLine(stack);
        if (line != null) {
            int index = AppleSkinCompat.isLoaded()
                    ? AppleSkinCompat.insertionIndex(lines, AppleSkinCompat::isAppleSkinFoodLine)
                    : lines.size();
            lines.add(index, line);
        }
    }

    /** Строка прочности для стека или null, если у предмета нет прочности. */
    public static Component durabilityLine(ItemStack stack) {
        if (!stack.isDamageableItem()) {
            return null;
        }
        int maxDamage = stack.getMaxDamage();
        if (maxDamage <= 0) {
            return null;
        }
        int remaining = Math.max(0, maxDamage - stack.getDamageValue());
        return formatLine(remaining, maxDamage);
    }

    /** Форматирует строку «Прочность: осталось / максимум (%)» с цветом по остатку. */
    public static Component formatLine(int remaining, int maxDamage) {
        int safeMax = ShOverlayDurabilityMath.safeMax(maxDamage);
        int safeRemaining = ShOverlayDurabilityMath.safeRemaining(remaining, safeMax);
        int percent = ShOverlayDurabilityMath.percent(safeRemaining, safeMax);
        ChatFormatting color = switch (ShOverlayDurabilityMath.tierForPercent(percent)) {
            case GREEN -> ChatFormatting.GREEN;
            case YELLOW -> ChatFormatting.YELLOW;
            case RED -> ChatFormatting.RED;
        };
        return Component.translatable("shoverlay.tooltip.durability", safeRemaining, safeMax, percent)
                .withStyle(color);
    }
}
