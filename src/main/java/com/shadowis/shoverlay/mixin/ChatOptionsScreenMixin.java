package com.shadowis.shoverlay.mixin;

import com.shadowis.shoverlay.ShOverlayConfig;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.options.ChatOptionsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Arrays;

/**
 * Убирает переключатель диктора из настроек чата при включённой опции
 * {@code removeNarrator}.
 */
@Mixin(ChatOptionsScreen.class)
public abstract class ChatOptionsScreenMixin {
    @Inject(method = "options", at = @At("RETURN"), cancellable = true)
    private static void shoverlay$hideNarratorOption(Options options,
                                                     CallbackInfoReturnable<OptionInstance<?>[]> cir) {
        if (!ShOverlayConfig.get().interfaceTweaks().removeNarrator) {
            return;
        }
        OptionInstance<?>[] original = cir.getReturnValue();
        if (original == null) {
            return;
        }
        cir.setReturnValue(Arrays.stream(original)
                .filter(option -> option != options.narrator())
                .toArray(OptionInstance[]::new));
    }
}
