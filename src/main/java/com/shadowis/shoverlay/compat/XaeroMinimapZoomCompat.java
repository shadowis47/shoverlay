package com.shadowis.shoverlay.compat;

import com.shadowis.shoverlay.ShOverlay;
import com.shadowis.shoverlay.ShOverlayConfig;
import com.shadowis.shoverlay.ShOverlayXaeroZoom;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;

/**
 * Опциональное скрытие Xaero's Minimap во время зума Ok Zoomer или Zoomify.
 * <p>
 * Xaero's Minimap (26.x) рисует свой HUD через элемент Fabric API
 * {@code xaerohud:hud}. ShOverlay заменяет этот элемент обёрткой через
 * официальный {@link HudElementRegistry#replaceElement(Identifier, java.util.function.Function)}
 * и не вызывает оригинал, пока активен зум и включён соответствующий переключатель
 * ({@code hideHudOnOkZoomer} / {@code hideHudOnZoomify}). Классы Xaero's Minimap
 * напрямую не используются, при отсутствии мода интеграция ничего не делает.
 * <p>
 * Элемент Xaero может зарегистрироваться позже ShOverlay, поэтому установка
 * повторяется на клиентских тиках до первого успеха (с ограничением числа попыток).
 */
public final class XaeroMinimapZoomCompat {
    public static final String HUD_NAMESPACE = "xaerohud";
    public static final String HUD_PATH = "hud";
    public static final Identifier XAERO_HUD_ID =
            Identifier.fromNamespaceAndPath(HUD_NAMESPACE, HUD_PATH);

    private static final int MAX_INSTALL_ATTEMPTS = 100;

    private static boolean installed;
    private static boolean gaveUp;
    private static int installAttempts;

    private XaeroMinimapZoomCompat() {
    }

    /** Установлена ли обёртка HUD Xaero's Minimap. */
    public static boolean isInstalled() {
        return installed;
    }

    /**
     * Пытается заменить HUD-элемент Xaero's Minimap обёрткой.
     *
     * @return {@code true}, если обёртка установлена (сейчас или ранее)
     */
    public static boolean install() {
        if (installed) {
            return true;
        }
        if (!FabricLoader.getInstance().isModLoaded("xaerominimap")) {
            return false;
        }
        try {
            HudElementRegistry.replaceElement(XAERO_HUD_ID, XaeroMinimapZoomCompat::wrap);
            installed = true;
            ShOverlay.LOGGER.info(
                    "Xaero's Minimap detected: HUD element '{}' will be hidden while zooming (Ok Zoomer / Zoomify).",
                    XAERO_HUD_ID);
            return true;
        } catch (IllegalArgumentException e) {
            // Элемент ещё не зарегистрирован — повторим на следующих тиках.
            return false;
        } catch (Throwable throwable) {
            gaveUp = true;
            ShOverlay.LOGGER.warn(
                    "Failed to hook Xaero's Minimap HUD element '{}'; minimap hiding while zooming is unavailable: {}",
                    XAERO_HUD_ID, throwable.toString());
            return false;
        }
    }

    /** Вызывается на клиентском тике, пока обёртка не установлена. */
    public static void onClientTick() {
        if (installed || gaveUp || !FabricLoader.getInstance().isModLoaded("xaerominimap")) {
            return;
        }
        if (install()) {
            return;
        }
        if (++installAttempts >= MAX_INSTALL_ATTEMPTS) {
            gaveUp = true;
            ShOverlay.LOGGER.warn(
                    "Xaero's Minimap HUD element '{}' was not found after {} attempts; minimap hiding while zooming is unavailable.",
                    XAERO_HUD_ID, MAX_INSTALL_ATTEMPTS);
        }
    }

    static HudElement wrap(HudElement original) {
        return (GuiGraphics guiGraphics, DeltaTracker deltaTracker) -> {
            if (!shouldHideXaeroHud()) {
                original.render(guiGraphics, deltaTracker);
            }
        };
    }

    /** Нужно ли пропустить отрисовку HUD Xaero's Minimap в текущем кадре. */
    public static boolean shouldHideXaeroHud() {
        ShOverlayConfig config = ShOverlayConfig.get();
        boolean hideOnOkZoomer = config.hideHudOnOkZoomer;
        boolean hideOnZoomify = config.hideHudOnZoomify;
        return ShOverlayXaeroZoom.shouldHideMinimap(
                hideOnOkZoomer, hideOnOkZoomer && OkZoomerCompat.isZooming(),
                hideOnZoomify, hideOnZoomify && ZoomifyCompat.isZooming());
    }
}
