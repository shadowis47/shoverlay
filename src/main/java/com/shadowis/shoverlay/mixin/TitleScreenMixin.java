package com.shadowis.shoverlay.mixin;

import com.shadowis.shoverlay.ShOverlayConfig;
import com.shadowis.shoverlay.ShOverlayMainMenu;
import com.shadowis.shoverlay.ShOverlayMainMenuBackground;
import com.shadowis.shoverlay.ShOverlayTitleScreenAccess;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.PlainTextButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Оформление главного меню ShOverlay: выбор случайного блока фона один раз
 * на экземпляр TitleScreen и левое выравнивание/вертикальное центрирование кнопок.
 * При {@code mainMenu.enabled == false} ничего не меняет.
 */
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin implements ShOverlayTitleScreenAccess {
    @Unique
    private ShOverlayMainMenuBackground shoverlay$randomBackground;

    @Inject(method = "init", at = @At("HEAD"))
    private void shoverlay$onInit(CallbackInfo ci) {
        ShOverlayConfig.MainMenu menu = ShOverlayConfig.get().mainMenu();
        this.shoverlay$randomBackground = null;
        if (menu.enabled && menu.blockBackground == ShOverlayMainMenuBackground.RANDOM) {
            int index = ThreadLocalRandom.current().nextInt(ShOverlayMainMenu.randomBlockCount());
            this.shoverlay$randomBackground = ShOverlayMainMenu.randomBlock(index);
        }
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void shoverlay$layoutBeforeRender(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        this.shoverlay$applyLayout();
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"))
    private void shoverlay$layoutBeforeClick(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        this.shoverlay$applyLayout();
    }

    @Unique
    private void shoverlay$applyLayout() {
        ShOverlayConfig.MainMenu menu = ShOverlayConfig.get().mainMenu();
        if (!menu.enabled || !menu.leftAlignButtons) {
            return;
        }
        Screen screen = (Screen) (Object) this;
        List<ShOverlayMainMenu.Widget> widgets = new ArrayList<>();
        for (GuiEventListener child : screen.children()) {
            if (child instanceof AbstractWidget widget && !(widget instanceof PlainTextButton)) {
                widgets.add(new WidgetAdapter(widget));
            }
        }
        ShOverlayMainMenu.layoutLeftAligned(widgets, screen.height);
    }

    @Override
    public ShOverlayMainMenuBackground shoverlay$getOrPickRandomBackground() {
        if (this.shoverlay$randomBackground == null || !this.shoverlay$randomBackground.hasBlockTexture()) {
            int index = ThreadLocalRandom.current().nextInt(ShOverlayMainMenu.randomBlockCount());
            this.shoverlay$randomBackground = ShOverlayMainMenu.randomBlock(index);
        }
        return this.shoverlay$randomBackground;
    }

    @Unique
    private static final class WidgetAdapter implements ShOverlayMainMenu.Widget {
        private final AbstractWidget widget;

        private WidgetAdapter(AbstractWidget widget) {
            this.widget = widget;
        }

        @Override
        public int getX() {
            return this.widget.getX();
        }

        @Override
        public int getY() {
            return this.widget.getY();
        }

        @Override
        public int getWidth() {
            return this.widget.getWidth();
        }

        @Override
        public int getHeight() {
            return this.widget.getHeight();
        }

        @Override
        public void setX(int x) {
            this.widget.setX(x);
        }

        @Override
        public void setY(int y) {
            this.widget.setY(y);
        }
    }
}
