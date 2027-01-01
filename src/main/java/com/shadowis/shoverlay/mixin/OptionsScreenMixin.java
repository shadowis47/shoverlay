package com.shadowis.shoverlay.mixin;

import com.shadowis.shoverlay.ShOverlayConfig;
import com.shadowis.shoverlay.ShOverlayInterfaceTweaks;
import com.shadowis.shoverlay.ShOverlayScreenAccess;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * Скрывает кнопки «Собираемые данные...» (options.telemetry) и
 * «Титры и атрибуции...» (options.credits_and_attribution) на экране настроек.
 * Оставшиеся 8 кнопок занимают ровно 4 полных ряда сетки 2×N.
 */
@Mixin(OptionsScreen.class)
public abstract class OptionsScreenMixin {
    @Inject(method = "init", at = @At("RETURN"))
    private void shoverlay$hideExtraOptionsButtons(CallbackInfo ci) {
        if (!ShOverlayConfig.get().interfaceTweaks().hideOptionsExtraButtons) {
            return;
        }
        Screen screen = (Screen) (Object) this;
        List<GuiEventListener> extraButtons = new ArrayList<>();
        for (GuiEventListener child : screen.children()) {
            if (child instanceof AbstractWidget widget && shoverlay$shouldHide(widget.getMessage())) {
                extraButtons.add(child);
            }
        }
        if (extraButtons.isEmpty()) {
            return;
        }
        ShOverlayScreenAccess access = (ShOverlayScreenAccess) (Object) this;
        for (GuiEventListener button : extraButtons) {
            access.shoverlay$removeWidget(button);
        }
    }

    @Unique
    private static boolean shoverlay$shouldHide(Component message) {
        return message != null
                && message.getContents() instanceof TranslatableContents contents
                && ShOverlayInterfaceTweaks.shouldHideOptionsButton(contents.getKey());
    }
}
