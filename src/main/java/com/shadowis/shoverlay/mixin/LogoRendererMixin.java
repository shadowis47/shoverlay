package com.shadowis.shoverlay.mixin;

import com.shadowis.shoverlay.ShOverlayConfig;
import com.shadowis.shoverlay.ShOverlayMainMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Полностью скрывает логотип MINECRAFT и подзаголовок Edition на TitleScreen,
 * когда включены {@code mainMenu.enabled} и {@code mainMenu.hideLogo}.
 */
@Mixin(LogoRenderer.class)
public abstract class LogoRendererMixin {
    @Inject(method = "renderLogo(Lnet/minecraft/client/gui/GuiGraphics;IFI)V", at = @At("HEAD"), cancellable = true)
    private void shoverlay$hideLogo(GuiGraphics guiGraphics, int width, float alpha, int heightOffset, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || !(minecraft.screen instanceof TitleScreen)) {
            return;
        }
        if (ShOverlayMainMenu.shouldHideLogo(ShOverlayConfig.get().mainMenu())) {
            ci.cancel();
        }
    }
}
