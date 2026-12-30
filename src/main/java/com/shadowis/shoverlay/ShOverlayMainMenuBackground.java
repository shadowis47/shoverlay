package com.shadowis.shoverlay;

/**
 * Варианты фона главного меню (TitleScreen) ShOverlay.
 * Чистый enum без зависимостей от Minecraft/Fabric, чтобы его можно было
 * проверить JUnit 5-тестами и безопасно использовать в конфиге.
 */
public enum ShOverlayMainMenuBackground {
    RANDOM("random", "shoverlay.main_menu.block.random", null),
    DIRT("dirt", "shoverlay.main_menu.block.dirt", "minecraft:textures/block/dirt.png"),
    COBBLESTONE("cobblestone", "shoverlay.main_menu.block.cobblestone", "minecraft:textures/block/cobblestone.png"),
    END_STONE("end_stone", "shoverlay.main_menu.block.end_stone", "minecraft:textures/block/end_stone.png"),
    NETHERRACK("netherrack", "shoverlay.main_menu.block.netherrack", "minecraft:textures/block/netherrack.png"),
    VANILLA("vanilla", "shoverlay.main_menu.block.vanilla", null);

    private final String id;
    private final String translationKey;
    private final String texturePath;

    ShOverlayMainMenuBackground(String id, String translationKey, String texturePath) {
        this.id = id;
        this.translationKey = translationKey;
        this.texturePath = texturePath;
    }

    public String id() {
        return this.id;
    }

    public String translationKey() {
        return this.translationKey;
    }

    /** Путь текстуры блока (namespace:path) или {@code null} для RANDOM/VANILLA. */
    public String texturePath() {
        return this.texturePath;
    }

    /** Имеет ли режим собственную текстуру блока (все, кроме RANDOM и VANILLA). */
    public boolean hasBlockTexture() {
        return this.texturePath != null;
    }

    public boolean isVanilla() {
        return this == VANILLA;
    }
}
