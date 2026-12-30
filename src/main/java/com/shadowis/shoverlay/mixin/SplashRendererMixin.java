package com.shadowis.shoverlay.mixin;

import com.shadowis.shoverlay.ShOverlayConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Скрывает жёлтый текст сплэша на TitleScreen вместе с логотипом,
 * когда включены {@code mainMenu.enabled} и {@code mainMenu.hideLogo}.
 */
@Mixin(SplashRenderer.class)
public abstract class SplashRendererMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void shoverlay$hideSplash(GuiGraphics guiGraphics, int width, Font font, float alpha, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || !(minecraft.screen instanceof TitleScreen)) {
            return;
        }
        ShOverlayConfig.MainMenu menu = ShOverlayConfig.get().mainMenu();
        if (menu.enabled && menu.hideLogo) {
            ci.cancel();
        }
    }
}
