package com.shadowis.shoverlay.mixin;

import com.mojang.text2speech.Narrator;
import com.shadowis.shoverlay.ShOverlayConfig;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Убирает кнопку диктора с экрана первого запуска и не обращается к TTS
 * при закрытии экрана, если функция диктора полностью отключена.
 */
@Mixin(AccessibilityOnboardingScreen.class)
public abstract class AccessibilityOnboardingScreenMixin {
    @Redirect(method = "init",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/OptionInstance;createButton(Lnet/minecraft/client/Options;)Lnet/minecraft/client/gui/components/AbstractWidget;"))
    private AbstractWidget shoverlay$hideNarratorButton(OptionInstance<?> instance, Options options) {
        if (ShOverlayConfig.get().interfaceTweaks().removeNarrator) {
            return null;
        }
        return instance.createButton(options);
    }

    @Redirect(method = "close",
            at = @At(value = "INVOKE",
                    target = "Lcom/mojang/text2speech/Narrator;getNarrator()Lcom/mojang/text2speech/Narrator;"))
    private static Narrator shoverlay$skipOnboardingNarrator() {
        if (ShOverlayConfig.get().interfaceTweaks().removeNarrator) {
            return Narrator.EMPTY;
        }
        return Narrator.getNarrator();
    }
}
