package com.shadowis.shoverlay;

/**
 * Внутренний доступ к выбранному случайному блоку фона конкретного TitleScreen.
 * Реализуется mixin'ом TitleScreen; используется ScreenMixin для отрисовки фона.
 */
public interface ShOverlayTitleScreenAccess {
    /** Возвращает выбранный для этого экрана блок, выбирая его один раз при первом обращении. */
    ShOverlayMainMenuBackground shoverlay$getOrPickRandomBackground();
}
