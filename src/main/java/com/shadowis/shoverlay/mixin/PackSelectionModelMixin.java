package com.shadowis.shoverlay.mixin;

import com.shadowis.shoverlay.ShOverlayConfig;
import com.shadowis.shoverlay.ShOverlayInterfaceTweaks;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.stream.Stream;

/**
 * Скрывает встроенные ресурспаки High Contrast (high_contrast) и
 * Programmer Art (programmer_art) из списка «Доступные». Список «Выбранные»
 * не фильтруется: включённый встроенный пак остаётся видимым, чтобы его
 * можно было отключить.
 */
@Mixin(PackSelectionModel.class)
public abstract class PackSelectionModelMixin {
    @Inject(method = "getUnselected", at = @At("RETURN"), cancellable = true)
    private void shoverlay$hideBuiltInResourcePacks(CallbackInfoReturnable<Stream<PackSelectionModel.Entry>> cir) {
        if (!ShOverlayConfig.get().interfaceTweaks().hideBuiltInResourcePacks) {
            return;
        }
        Stream<PackSelectionModel.Entry> original = cir.getReturnValue();
        if (original == null) {
            return;
        }
        cir.setReturnValue(original.filter(entry -> !ShOverlayInterfaceTweaks.isHiddenBuiltInPack(entry.getId())));
    }
}
