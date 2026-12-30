package com.shadowis.shoverlay;

import net.minecraft.network.chat.Component;

/**
 * Доступные цвета текста счётчика FPS (как в FPS Mod 1.1.0).
 */
public enum ShOverlayColor {
    WHITE(0xFFFFFFFF, "white"),
    YELLOW(0xFFFFFF55, "yellow"),
    GREEN(0xFF55FF55, "green"),
    CYAN(0xFF55FFFF, "cyan"),
    ORANGE(0xFFFFAA00, "orange"),
    RED(0xFFFF5555, "red"),
    PINK(0xFFFF55FF, "pink");

    /** Цвет в формате ARGB. */
    public final int argb;
    private final String id;

    ShOverlayColor(int argb, String id) {
        this.argb = argb;
        this.id = id;
    }

    public Component displayName() {
        return Component.translatable("shoverlay.color." + id);
    }
}
