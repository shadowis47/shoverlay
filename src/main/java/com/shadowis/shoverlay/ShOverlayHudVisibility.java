package com.shadowis.shoverlay;

/**
 * Временное скрытие HUD ShOverlay переназначаемой клавишей (по умолчанию F8).
 * Состояние живёт только в памяти и сбрасывается при выходе из мира,
 * поэтому не сохраняется в конфиг и не влияет на отдельные элементы HUD.
 */
public final class ShOverlayHudVisibility {
    private static boolean hidden;

    private ShOverlayHudVisibility() {
    }

    /** Скрыт ли HUD вручную в текущей сессии мира. */
    public static boolean isHidden() {
        return hidden;
    }

    /** Переключает ручное скрытие/показ HUD. */
    public static void toggle() {
        hidden = !hidden;
    }

    /** Возвращает HUD в видимое состояние (например, при выходе из мира). */
    public static void reset() {
        hidden = false;
    }

    /** Итоговое условие скрытия HUD с учётом ручного переключателя и зума Ok Zoomer. */
    public static boolean shouldHide(boolean manuallyHidden, boolean zoomHiding) {
        return manuallyHidden || zoomHiding;
    }
}
