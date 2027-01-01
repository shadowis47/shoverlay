package com.shadowis.shoverlay.mixin;

import com.mojang.text2speech.Narrator;
import com.shadowis.shoverlay.ShOverlayConfig;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.NarratorStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Полностью отключает функцию диктора (Narrator) при включённой опции
 * {@code interfaceTweaks.removeNarrator}: не запускает библиотеку TTS,
 * не озвучивает интерфейс/чат и не реагирует на Ctrl+B.
 */
@Mixin(GameNarrator.class)
public abstract class GameNarratorMixin {
    @Redirect(method = "<init>",
            at = @At(value = "INVOKE",
                    target = "Lcom/mojang/text2speech/Narrator;getNarrator()Lcom/mojang/text2speech/Narrator;"))
    private static Narrator shoverlay$replaceNarrator() {
        if (ShOverlayConfig.get().interfaceTweaks().removeNarrator) {
            return Narrator.EMPTY;
        }
        return Narrator.getNarrator();
    }

    @Inject(method = "getStatus", at = @At("HEAD"), cancellable = true)
    private void shoverlay$forceNarratorOff(CallbackInfoReturnable<NarratorStatus> cir) {
        if (ShOverlayConfig.get().interfaceTweaks().removeNarrator) {
            cir.setReturnValue(NarratorStatus.OFF);
        }
    }

    @Inject(method = "isActive", at = @At("HEAD"), cancellable = true)
    private void shoverlay$disableNarratorActive(CallbackInfoReturnable<Boolean> cir) {
        if (ShOverlayConfig.get().interfaceTweaks().removeNarrator) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "updateNarratorStatus", at = @At("HEAD"), cancellable = true)
    private void shoverlay$skipNarratorStatusUpdate(NarratorStatus status, CallbackInfo ci) {
        if (ShOverlayConfig.get().interfaceTweaks().removeNarrator) {
            ci.cancel();
        }
    }

    @Inject(method = "checkStatus", at = @At("HEAD"), cancellable = true)
    private void shoverlay$skipNarratorCheck(boolean required, CallbackInfo ci) {
        if (ShOverlayConfig.get().interfaceTweaks().removeNarrator) {
            ci.cancel();
        }
    }

    @Inject(method = "clear", at = @At("HEAD"), cancellable = true)
    private void shoverlay$skipNarratorClear(CallbackInfo ci) {
        if (ShOverlayConfig.get().interfaceTweaks().removeNarrator) {
            ci.cancel();
        }
    }
}
