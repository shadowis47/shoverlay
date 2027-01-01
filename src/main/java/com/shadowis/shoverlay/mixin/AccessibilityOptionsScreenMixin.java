package com.shadowis.shoverlay.mixin;

import com.shadowis.shoverlay.ShOverlayConfig;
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
    protected Options options;

    @Shadow
    protected OptionsList list;

    @Shadow
    private static OptionInstance<?>[] options(Options options) {
        throw new AssertionError();
    }

    @Inject(method = "addOptions", at = @At("HEAD"), cancellable = true)
    private void shoverlay$hideNarratorOptions(CallbackInfo ci) {
        if (!ShOverlayConfig.get().interfaceTweaks().removeNarrator) {
            return;
        }
        OptionInstance<?>[] filtered = Arrays.stream(options(this.options))
                .filter(option -> option != this.options.narrator() && option != this.options.narratorHotkey())
                .toArray(OptionInstance[]::new);
        Screen screen = (Screen) (Object) this;
        Button controls = Button.builder(OptionsScreen.CONTROLS,
                button -> Minecraft.getInstance().setScreen(new ControlsScreen(screen, this.options))).build();
        if (filtered.length == 0) {
            this.list.addSmall(controls, (AbstractWidget) null);
        } else {
            this.list.addSmall(filtered[0].createButton(this.options), filtered[0], controls);
            if (filtered.length > 1) {
                this.list.addSmall(Arrays.copyOfRange(filtered, 1, filtered.length));
            }
        }
        ci.cancel();
    }
}
