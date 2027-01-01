package com.shadowis.shoverlay;

/**
 * Чистая логика скрытия Xaero's Minimap во время зума Ok Zoomer или Zoomify.
 * Не зависит от классов Minecraft, Fabric и самих модов зума, поэтому покрыта JUnit 5-тестами.
 */
public final class ShOverlayXaeroZoom {
    private ShOverlayXaeroZoom() {
    }

    /**
     * Нужно ли скрывать HUD Xaero's Minimap в текущем кадре.
     * Минимапа скрывается, только если соответствующий переключатель включён
     * и активен зум хотя бы одного из поддерживаемых модов.
     */
    public static boolean shouldHideMinimap(boolean hideHudOnOkZoomer, boolean okZoomerZooming,
                                            boolean hideHudOnZoomify, boolean zoomifyZooming) {
        return (hideHudOnOkZoomer && okZoomerZooming)
                || (hideHudOnZoomify && zoomifyZooming);
    }
}
