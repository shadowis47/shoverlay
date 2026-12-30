package com.shadowis.shoverlay.mixin;

import com.shadowis.shoverlay.ShOverlayCpsTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Перехватывает нажатия кнопок мыши в игровом режиме (без открытого экрана/оверлея)
 * и передаёт их в {@link ShOverlayCpsTracker}. Ничего не меняет в логике Minecraft
 * и не конфликтует с Sodium / ZakoOpt / ImmediatelyFast.
 */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Inject(method = "onButton", at = @At("HEAD"))
    private void shoverlay$onButton(long window, MouseButtonInfo buttonInfo, int action, CallbackInfo ci) {
        if (action != 1 || buttonInfo == null) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.screen != null || minecraft.getOverlay() != null) {
            return;
        }
        int button = buttonInfo.button();
        if (button == 0) {
            ShOverlayCpsTracker.onLeftClick();
        } else if (button == 1) {
            ShOverlayCpsTracker.onRightClick();
        }
    }
}
