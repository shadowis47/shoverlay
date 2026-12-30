package com.shadowis.shoverlay;

import java.util.Locale;

/**
 * Профили раскладки и видимости HUD-виджетов.
 * Не зависит от Minecraft/Fabric, поэтому может использоваться в конфиге и тестах.
 */
public enum ShOverlayProfile {
    PVP("pvp", "shoverlay.profile.pvp"),
    BUILDING("building", "shoverlay.profile.building"),
    MINIMAL("minimal", "shoverlay.profile.minimal");

    public final String id;
    public final String translationKey;

    ShOverlayProfile(String id, String translationKey) {
        this.id = id;
        this.translationKey = translationKey;
    }

    /** Находит профиль по id из конфига; null, если id пустой или неизвестный. */
    public static ShOverlayProfile fromId(String id) {
        if (id == null) {
            return null;
        }
        String normalized = id.trim().toLowerCase(Locale.ROOT);
        for (ShOverlayProfile profile : values()) {
            if (profile.id.equals(normalized)) {
                return profile;
            }
        }
        return null;
    }
}
