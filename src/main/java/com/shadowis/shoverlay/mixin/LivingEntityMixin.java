package com.shadowis.shoverlay.mixin;

import com.shadowis.shoverlay.ShOverlayConfig;
import com.shadowis.shoverlay.ShOverlayNightVision;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Клиентское ночное зрение: при включённой опции {@code nightVision}
 * локальный игрок считается имеющим эффект ночного зрения без зелья и без изменения гаммы.
 * Затрагивает только отрисовку света и тумана на клиенте, сервер и другие игроки не задействованы.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "hasEffect", at = @At("HEAD"), cancellable = true)
    private void shoverlay$clientNightVision(Holder<MobEffect> effect, CallbackInfoReturnable<Boolean> cir) {
        if (effect != MobEffects.NIGHT_VISION) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        boolean isLocalPlayer = minecraft != null && (Object) this == minecraft.player;
        if (ShOverlayNightVision.overridesHasEffect(ShOverlayConfig.get().nightVision, isLocalPlayer, true)) {
            cir.setReturnValue(true);
        }
    }
}
