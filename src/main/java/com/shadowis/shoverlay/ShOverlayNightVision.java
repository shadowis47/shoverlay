package com.shadowis.shoverlay;

/**
 * Чистая логика клиентского ночного зрения (эффект Night Vision, не гамма).
 * При включённой опции локальный игрок считается имеющим эффект ночного зрения,
 * а шкала эффекта берётся полной (1.0) без мигания в конце действия.
 * Гамма и стандартные настройки Minecraft не изменяются.
 */
public final class ShOverlayNightVision {
    /** Полная яркость ночного зрения (как у бесконечного эффекта). */
    public static final float FULL_SCALE = 1.0F;

    private ShOverlayNightVision() {
    }

    /** Нужно ли подменять наличие эффекта/шкалу для этого игрока. */
    public static boolean shouldOverride(boolean configEnabled, boolean isLocalPlayer) {
        return configEnabled && isLocalPlayer;
    }

    /** Нужно ли вернуть true из hasEffect для эффекта ночного зрения. */
    public static boolean overridesHasEffect(boolean configEnabled, boolean isLocalPlayer, boolean isNightVisionEffect) {
        return isNightVisionEffect && shouldOverride(configEnabled, isLocalPlayer);
    }

    /** Итоговая шкала ночного зрения: полная при включённой опции у локального игрока, иначе ванильная. */
    public static float nightVisionScale(boolean configEnabled, boolean isLocalPlayer, float vanillaScale) {
        return shouldOverride(configEnabled, isLocalPlayer) ? FULL_SCALE : vanillaScale;
    }
}
