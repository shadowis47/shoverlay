package com.shadowis.shoverlay;

import net.minecraft.client.Options;
import net.minecraft.client.gui.components.OptionsList;

/**
 * Внутренний доступ к полям {@code OptionsSubScreen} ({@code options} и {@code list}),
 * которые наследуют экраны настроек вроде {@code AccessibilityOptionsScreen}.
 * Реализуется mixin'ом {@code OptionsSubScreenMixin}.
 */
public interface ShOverlayOptionsSubScreenAccess {
    Options shoverlay$getOptions();

    OptionsList shoverlay$getOptionsList();
}
