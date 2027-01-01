package com.shadowis.shoverlay.mixin;

import com.shadowis.shoverlay.ShOverlayConfig;
import com.shadowis.shoverlay.ShOverlayOptionsSubScreenAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

/**
 * Убирает переключатели диктора и его горячей клавиши из раздела
 * «Специальные возможности» при включённой опции {@code removeNarrator}.
 */
@Mixin(AccessibilityOptionsScreen.class)
public abstract class AccessibilityOptionsScreenMixin {
    @Shadow
    private static OptionInstance<?>[] options(Options options) {
        throw new AssertionError();
    }

    @Inject(method = "addOptions", at = @At("HEAD"), cancellable = true)
    private void shoverlay$hideNarratorOptions(CallbackInfo ci) {
        if (!ShOverlayConfig.get().interfaceTweaks().removeNarrator) {
            return;
        }
        Options currentOptions = ((ShOverlayOptionsSubScreenAccess) (Object) this).shoverlay$getOptions();
        OptionsList currentList = ((ShOverlayOptionsSubScreenAccess) (Object) this).shoverlay$getOptionsList();
        if (currentOptions == null || currentList == null) {
            ci.cancel();
            return;
        }
        OptionInstance<?>[] filtered = Arrays.stream(options(currentOptions))
                .filter(option -> option != currentOptions.narrator() && option != currentOptions.narratorHotkey())
                .toArray(OptionInstance[]::new);
        Screen screen = (Screen) (Object) this;
        Button controls = Button.builder(OptionsScreen.CONTROLS,
                button -> Minecraft.getInstance().setScreen(new ControlsScreen(screen, currentOptions))).build();
        if (filtered.length == 0) {
            currentList.addSmall(controls, (AbstractWidget) null);
        } else {
            currentList.addSmall(filtered[0].createButton(currentOptions), filtered[0], controls);
            if (filtered.length > 1) {
                currentList.addSmall(Arrays.copyOfRange(filtered, 1, filtered.length));
            }
        }
        ci.cancel();
    }
}
