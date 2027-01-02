package com.shadowis.shoverlay;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Счётчики предметов на HUD (стрелы, тотемы, золотые и зачарованные яблоки,
 * эндер-жемчуг, фейерверки и золотые морковки).
 * Каждый счётчик показывает иконку предмета, а под ней — количество в инвентаре и левой руке.
 */
public enum ShOverlayItemCounter {
    ARROWS("arrows", "shoverlay.counter.arrows", 64, Items.ARROW),
    TOTEMS("totems", "shoverlay.counter.totems", 2, Items.TOTEM_OF_UNDYING),
    GOLDEN_APPLES("goldenApples", "shoverlay.counter.goldenApples", 3, Items.GOLDEN_APPLE),
    ENCHANTED_GOLDEN_APPLES("enchantedGoldenApples", "shoverlay.counter.enchantedGoldenApples", 1,
            Items.ENCHANTED_GOLDEN_APPLE),
    ENDER_PEARLS("enderPearls", "shoverlay.counter.enderPearls", 16, Items.ENDER_PEARL),
    FIREWORKS("fireworks", "shoverlay.counter.fireworks", 64, Items.FIREWORK_ROCKET),
    GOLDEN_CARROTS("goldenCarrots", "shoverlay.counter.goldenCarrots", 64, Items.GOLDEN_CARROT);

    /** Идентификатор для конфига, локализации и Sodium. */
    public final String id;
    /** Ключ локализации с названием счётчика. */
    public final String translationKey;
    /** Образцовое количество для превью в настройках. */
    public final int previewCount;
    private final Item iconItem;
    private ItemStack iconStack;

    ShOverlayItemCounter(String id, String translationKey, int previewCount, Item iconItem) {
        this.id = id;
        this.translationKey = translationKey;
        this.previewCount = previewCount;
        this.iconItem = iconItem;
    }

    /** Подходит ли предмет для этого счётчика. */
    public boolean matches(Item item) {
        return switch (this) {
            case ARROWS -> item == Items.ARROW || item == Items.SPECTRAL_ARROW || item == Items.TIPPED_ARROW;
            case TOTEMS -> item == Items.TOTEM_OF_UNDYING;
            case GOLDEN_APPLES -> item == Items.GOLDEN_APPLE;
            case ENCHANTED_GOLDEN_APPLES -> item == Items.ENCHANTED_GOLDEN_APPLE;
            case ENDER_PEARLS -> item == Items.ENDER_PEARL;
            case FIREWORKS -> item == Items.FIREWORK_ROCKET;
            case GOLDEN_CARROTS -> item == Items.GOLDEN_CARROT;
        };
    }

    /** Иконка с count=1, чтобы игра не рисовала свой бейдж количества. */
    public ItemStack iconStack() {
        if (iconStack == null) {
            iconStack = new ItemStack(iconItem);
        }
        return iconStack;
    }
}
