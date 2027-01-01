package com.shadowis.shoverlay.mixin;

import com.shadowis.shoverlay.ShOverlayConfig;
import com.shadowis.shoverlay.ShOverlayInterfaceTweaks;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Убирает красную заливку у несовместимых ресурспаков в списке выбора и
 * пропускает ванильное подтверждение при их выборе. Предупреждение
 * «Несовместимо» при наведении остаётся.
 */
@Mixin(TransferableSelectionList.PackEntry.class)
public abstract class TransferableSelectionListPackEntryMixin {
    @Shadow
    private PackSelectionModel.Entry pack;

    @ModifyConstant(method = "renderContent", constant = @Constant(intValue = -8978432))
    private int shoverlay$hideIncompatibleHighlight(int color) {
        if (!ShOverlayConfig.get().interfaceTweaks().hideIncompatiblePackHighlight) {
            return color;
        }
        return ShOverlayInterfaceTweaks.isIncompatiblePackHighlight(color) ? 0 : color;
    }

    @Inject(method = "handlePackSelection", at = @At("HEAD"), cancellable = true)
    private void shoverlay$skipIncompatiblePackConfirmation(CallbackInfo ci) {
        boolean enabled = ShOverlayConfig.get().interfaceTweaks().hideIncompatiblePackHighlight;
        boolean compatible = this.pack.getCompatibility().isCompatible();
        if (!ShOverlayInterfaceTweaks.shouldSkipIncompatiblePackConfirmation(enabled, compatible)) {
            return;
        }
        this.pack.select();
        ci.cancel();
    }
}
