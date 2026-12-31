package com.shadowis.shoverlay;

import net.minecraft.client.gui.components.events.GuiEventListener;

/**
 * Внутренний доступ к удалению виджета из экрана.
 * Реализуется mixin'ом Screen; используется TitleScreenMixin для скрытия кнопки копирайта.
 */
public interface ShOverlayScreenAccess {
    void shoverlay$removeWidget(GuiEventListener widget);
}
