package com.shadowis.shoverlay.mixin;

import com.shadowis.shoverlay.ShOverlayConfig;
import com.shadowis.shoverlay.ShOverlayInterfaceTweaks;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Убирает красную заливку у несовместимых ресурспаков в списке выбора.
 * Предупреждающие подписи при наведении и подтверждение выбора остаются.
 */
@Mixin(TransferableSelectionList.PackEntry.class)
public abstract class TransferableSelectionListPackEntryMixin {
    @ModifyConstant(method = "renderContent", constant = @Constant(intValue = -8978432))
    private int shoverlay$hideIncompatibleHighlight(int color) {
        if (!ShOverlayConfig.get().interfaceTweaks().hideIncompatiblePackHighlight) {
            return color;
        }
        return ShOverlayInterfaceTweaks.isIncompatiblePackHighlight(color) ? 0 : color;
    }
}
