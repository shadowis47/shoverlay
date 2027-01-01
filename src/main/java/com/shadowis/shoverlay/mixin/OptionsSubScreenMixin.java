package com.shadowis.shoverlay.mixin;

import com.shadowis.shoverlay.ShOverlayOptionsSubScreenAccess;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Открывает доступ к защищённым полям {@code options} и {@code list} экранов
 * настроек, чтобы mixin'ы наследников (например, {@code AccessibilityOptionsScreenMixin})
 * могли работать с ними без {@code @Shadow} унаследованных полей.
 */
@Mixin(OptionsSubScreen.class)
public interface OptionsSubScreenMixin extends ShOverlayOptionsSubScreenAccess {
    @Override
    @Accessor("options")
    Options shoverlay$getOptions();

    @Override
    @Accessor("list")
    OptionsList shoverlay$getOptionsList();
}
