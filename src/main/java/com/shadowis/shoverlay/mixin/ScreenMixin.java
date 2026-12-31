package com.shadowis.shoverlay.mixin;

import com.shadowis.shoverlay.ShOverlayConfig;
import com.shadowis.shoverlay.ShOverlayMainMenu;
import com.shadowis.shoverlay.ShOverlayMainMenuBackground;
import com.shadowis.shoverlay.ShOverlayScreenAccess;
import com.shadowis.shoverlay.ShOverlayTitleScreenAccess;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Заменяет панораму TitleScreen на тайловую текстуру блока 32×32 с чёрным
 * полупрозрачным оверлеем 50% (0x80000000). При {@code mainMenu.enabled == false}
 * или режиме VANILLA оставляет ванильную панораму без изменений.
 */
@Mixin(Screen.class)
public abstract class ScreenMixin implements ShOverlayScreenAccess {
    @Shadow
    protected abstract void removeWidget(GuiEventListener widget);

    @Override
    public void shoverlay$removeWidget(GuiEventListener widget) {
        this.removeWidget(widget);
    }

    @Inject(method = "renderPanorama", at = @At("HEAD"), cancellable = true)
    private void shoverlay$renderMainMenuBackground(GuiGraphics guiGraphics, float partialTick, CallbackInfo ci) {
        if (!((Object) this instanceof TitleScreen titleScreen)) {
            return;
        }
        ShOverlayConfig.MainMenu menu = ShOverlayConfig.get().mainMenu();
        if (!menu.enabled) {
            return;
        }
        ShOverlayMainMenuBackground mode = menu.blockBackground == null
                ? ShOverlayMainMenuBackground.RANDOM
                : menu.blockBackground;
        if (!ShOverlayMainMenu.replacesPanorama(mode)) {
            return;
        }

        ShOverlayMainMenuBackground background;
        if (mode == ShOverlayMainMenuBackground.RANDOM) {
            if (!(titleScreen instanceof ShOverlayTitleScreenAccess access)) {
                return;
            }
            background = access.shoverlay$getOrPickRandomBackground();
        } else {
            background = mode;
        }
        if (background == null || !background.hasBlockTexture()) {
            return;
        }

        Screen screen = (Screen) (Object) this;
        Identifier texture = Identifier.parse(background.texturePath());
        Screen.renderMenuBackgroundTexture(guiGraphics, texture, 0, 0, 0.0F, 0.0F, screen.width, screen.height);
        guiGraphics.fill(0, 0, screen.width, screen.height, ShOverlayMainMenu.BG_OVERLAY_COLOR);
        ci.cancel();
    }
}
