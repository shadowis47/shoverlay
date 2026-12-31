package com.shadowis.shoverlay.mixin;

import com.shadowis.shoverlay.ShOverlayConfig;
import com.shadowis.shoverlay.ShOverlayNightVision;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Клиентское ночное зрение: для локального игрока возвращает полную шкалу ночного зрения
 * (1.0), чтобы не требовался настоящий MobEffectInstance и не было мигания в конце эффекта.
 * Гамма и настройки Minecraft не меняются.
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "getNightVisionScale", at = @At("HEAD"), cancellable = true)
    private static void shoverlay$clientNightVisionScale(LivingEntity entity, float partialTick,
                                                         CallbackInfoReturnable<Float> cir) {
        Minecraft minecraft = Minecraft.getInstance();
        boolean isLocalPlayer = minecraft != null && entity == minecraft.player;
        boolean enabled = ShOverlayConfig.get().nightVision;
        if (ShOverlayNightVision.shouldOverride(enabled, isLocalPlayer)) {
            cir.setReturnValue(ShOverlayNightVision.nightVisionScale(enabled, true, 0.0F));
        }
    }
}
