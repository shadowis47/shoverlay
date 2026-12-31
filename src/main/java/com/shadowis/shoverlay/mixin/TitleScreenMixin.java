package com.shadowis.shoverlay.mixin;

import com.shadowis.shoverlay.ShOverlayConfig;
import com.shadowis.shoverlay.ShOverlayMainMenu;
import com.shadowis.shoverlay.ShOverlayMainMenuBackground;
import com.shadowis.shoverlay.ShOverlayScreenAccess;
import com.shadowis.shoverlay.ShOverlayTitleScreenAccess;
import com.mojang.realmsclient.gui.screens.RealmsNotificationsScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.PlainTextButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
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
    @Shadow
    private RealmsNotificationsScreen realmsNotificationsScreen;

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

    @Inject(method = "init", at = @At("RETURN"))
    private void shoverlay$hideCopyright(CallbackInfo ci) {
        if (!ShOverlayMainMenu.shouldHideCopyright(ShOverlayConfig.get().mainMenu())) {
            return;
        }
        Screen screen = (Screen) (Object) this;
        List<GuiEventListener> copyrightButtons = new ArrayList<>();
        for (GuiEventListener child : screen.children()) {
            if (shoverlay$isCopyrightButton(child)) {
                copyrightButtons.add(child);
            }
        }
        if (!copyrightButtons.isEmpty()) {
            ShOverlayScreenAccess access = (ShOverlayScreenAccess) (Object) this;
            for (GuiEventListener button : copyrightButtons) {
                access.shoverlay$removeWidget(button);
            }
        }
    }

    @Unique
    private static boolean shoverlay$isCopyrightButton(GuiEventListener child) {
        if (!(child instanceof PlainTextButton button)) {
            return false;
        }
        Component message = button.getMessage();
        return message != null
                && message.getContents() instanceof TranslatableContents contents
                && "title.credits".equals(contents.getKey());
    }

    @ModifyArg(method = "render",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;III)V"),
            index = 1)
    private String shoverlay$hideVersionLine(String versionLine) {
        return ShOverlayMainMenu.shouldHideVersion(ShOverlayConfig.get().mainMenu()) ? "" : versionLine;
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
        Screen screen = (Screen) (Object) this;
        if (ShOverlayMainMenu.shouldHideRealms(menu)) {
            this.shoverlay$hideRealms(screen);
        }
        if (!menu.enabled || !menu.leftAlignButtons) {
            return;
        }
        List<ShOverlayMainMenu.Widget> widgets = new ArrayList<>();
        for (GuiEventListener child : screen.children()) {
            if (child instanceof AbstractWidget widget && !(widget instanceof PlainTextButton)) {
                widgets.add(new WidgetAdapter(widget));
            }
        }
        ShOverlayMainMenu.layoutLeftAligned(widgets, screen.height);
    }

    /**
     * Удаляет кнопку Realms (ключ {@code menu.online}) после всех событий инициализации,
     * чтобы не задеть кнопку Mods от Mod Menu в режиме REPLACE_REALMS. Если ряд Realms
     * опустел, оставшиеся кнопки сдвигаются без пустого места.
     */
    @Unique
    private void shoverlay$hideRealms(Screen screen) {
        List<GuiEventListener> realmsButtons = new ArrayList<>();
        int removedY = Integer.MIN_VALUE;
        for (GuiEventListener child : screen.children()) {
            if (shoverlay$isRealmsButton(child)) {
                realmsButtons.add(child);
                if (child instanceof AbstractWidget widget) {
                    removedY = widget.getY();
                }
            }
        }
        if (realmsButtons.isEmpty()) {
            return;
        }
        ShOverlayScreenAccess access = (ShOverlayScreenAccess) (Object) this;
        for (GuiEventListener button : realmsButtons) {
            access.shoverlay$removeWidget(button);
        }
        this.realmsNotificationsScreen = null;
        if (removedY != Integer.MIN_VALUE) {
            List<ShOverlayMainMenu.Widget> remaining = new ArrayList<>();
            for (GuiEventListener child : screen.children()) {
                if (child instanceof AbstractWidget widget && !(widget instanceof PlainTextButton)) {
                    remaining.add(new WidgetAdapter(widget));
                }
            }
            ShOverlayMainMenu.compactRowsAfterRemoval(remaining, removedY);
        }
    }

    @Unique
    private static boolean shoverlay$isRealmsButton(GuiEventListener child) {
        if (!(child instanceof AbstractWidget widget)) {
            return false;
        }
        Component message = widget.getMessage();
        return message != null
                && message.getContents() instanceof TranslatableContents contents
                && "menu.online".equals(contents.getKey());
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
