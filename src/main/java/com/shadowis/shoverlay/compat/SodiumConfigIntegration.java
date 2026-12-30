package com.shadowis.shoverlay.compat;

import com.shadowis.shoverlay.ShOverlay;
import com.shadowis.shoverlay.ShOverlayColor;
import com.shadowis.shoverlay.ShOverlayConfig;
import com.shadowis.shoverlay.ShOverlayConfigScreen;
import com.shadowis.shoverlay.ShOverlayGraphics;
import com.shadowis.shoverlay.ShOverlayGraphicsPreset;
import com.shadowis.shoverlay.ShOverlayItemCounter;
import com.shadowis.shoverlay.ShOverlayLanguage;
import com.shadowis.shoverlay.ShOverlayLanguageSwitcher;
import net.caffeinemc.mods.sodium.api.config.ConfigEntryPoint;
import net.caffeinemc.mods.sodium.api.config.structure.ConfigBuilder;
import net.caffeinemc.mods.sodium.api.config.structure.OptionPageBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * Настройки ShOverlay на экране настроек Sodium (Config API, Sodium 0.8.12+).
 * <p>
 * Загружается только самим Sodium через entrypoint {@code "sodium:config_api_user"},
 * поэтому без Sodium (или со старой версией Sodium) класс не используется и мод работает как обычно.
 * Опции читают и пишут тот же {@link ShOverlayConfig}, что и экран настроек Mod Menu,
 * так что значения везде общие (config/shoverlay.json).
 */
public class SodiumConfigIntegration implements ConfigEntryPoint {
    @Override
    public void registerConfigLate(ConfigBuilder builder) {
        // На случай, если Sodium зарегистрирует настройки раньше нашей клиентской точки входа
        ShOverlayConfig.get();

        OptionPageBuilder fpsPage = buildFpsPage(builder);
        OptionPageBuilder countersPage = buildCountersPage(builder);
        OptionPageBuilder tooltipsPage = buildTooltipsPage(builder);
        OptionPageBuilder graphicsPage = buildGraphicsPage(builder);

        builder.registerOwnModOptions()
                // Иконка мода лежит в assets/shoverlay/icon.png (тот же файл, что в fabric.mod.json)
                .setNonTintedIcon(Identifier.fromNamespaceAndPath(ShOverlay.MOD_ID, "icon.png"))
                .addPage(fpsPage)
                .addPage(countersPage)
                .addPage(tooltipsPage)
                .addPage(graphicsPage);
    }

    private static OptionPageBuilder buildFpsPage(ConfigBuilder builder) {
        return builder.createOptionPage()
                .setName(Component.literal("ShOverlay"))
                .addOption(
                        builder.createBooleanOption(optionId("enabled"))
                                .setName(Component.translatable("shoverlay.option.enabled"))
                                .setTooltip(Component.translatable("shoverlay.option.enabled.tooltip"))
                                .setDefaultValue(true)
                                .setBinding(
                                        value -> ShOverlayConfig.get().enabled = value,
                                        () -> ShOverlayConfig.get().enabled)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createIntegerOption(optionId("pos_x"))
                                .setName(Component.translatable("shoverlay.option.pos_x"))
                                .setTooltip(Component.translatable("shoverlay.option.pos_x.tooltip"))
                                .setDefaultValue(50)
                                .setRange(0, 100, 1)
                                .setValueFormatter(value -> Component.literal(value + "%"))
                                .setBinding(
                                        value -> {
                                            ShOverlayConfig config = ShOverlayConfig.get();
                                            config.posX = value / 100.0;
                                            config.clamp();
                                        },
                                        () -> (int) Math.round(ShOverlayConfig.get().posX * 100.0))
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createIntegerOption(optionId("pos_y"))
                                .setName(Component.translatable("shoverlay.option.pos_y"))
                                .setTooltip(Component.translatable("shoverlay.option.pos_y.tooltip"))
                                .setDefaultValue(0)
                                .setRange(0, 100, 1)
                                .setValueFormatter(value -> Component.literal(value + "%"))
                                .setBinding(
                                        value -> {
                                            ShOverlayConfig config = ShOverlayConfig.get();
                                            config.posY = value / 100.0;
                                            config.clamp();
                                        },
                                        () -> (int) Math.round(ShOverlayConfig.get().posY * 100.0))
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createEnumOption(optionId("color"), ShOverlayColor.class)
                                .setName(Component.translatable("shoverlay.option.color"))
                                .setTooltip(Component.translatable("shoverlay.option.color.tooltip"))
                                .setElementNameProvider(ShOverlayColor::displayName)
                                .setDefaultValue(ShOverlayColor.WHITE)
                                .setBinding(
                                        value -> ShOverlayConfig.get().color = value,
                                        () -> ShOverlayConfig.get().color)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createIntegerOption(optionId("scale"))
                                .setName(Component.translatable("shoverlay.option.scale"))
                                .setTooltip(Component.translatable("shoverlay.option.scale.tooltip"))
                                .setDefaultValue(100)
                                .setRange(ShOverlayConfig.MIN_SCALE_PERCENT, ShOverlayConfig.MAX_SCALE_PERCENT,
                                        ShOverlayConfig.SCALE_STEP)
                                .setValueFormatter(value -> Component.literal(value + "%"))
                                .setBinding(
                                        value -> ShOverlayConfig.get().scalePercent = value,
                                        () -> ShOverlayConfig.get().scalePercent)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createBooleanOption(optionId("shadow"))
                                .setName(Component.translatable("shoverlay.option.shadow"))
                                .setTooltip(Component.translatable("shoverlay.option.shadow.tooltip"))
                                .setDefaultValue(true)
                                .setBinding(
                                        value -> ShOverlayConfig.get().shadow = value,
                                        () -> ShOverlayConfig.get().shadow)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createBooleanOption(optionId("background"))
                                .setName(Component.translatable("shoverlay.option.background"))
                                .setTooltip(Component.translatable("shoverlay.option.background.tooltip"))
                                .setDefaultValue(false)
                                .setBinding(
                                        value -> ShOverlayConfig.get().background = value,
                                        () -> ShOverlayConfig.get().background)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createBooleanOption(optionId("show_label"))
                                .setName(Component.translatable("shoverlay.option.show_label"))
                                .setTooltip(Component.translatable("shoverlay.option.show_label.tooltip"))
                                .setDefaultValue(true)
                                .setBinding(
                                        value -> ShOverlayConfig.get().showLabel = value,
                                        () -> ShOverlayConfig.get().showLabel)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createBooleanOption(optionId("auto_hide_fps_on_zakoopt"))
                                .setName(Component.translatable("shoverlay.option.auto_hide_fps_on_zakoopt"))
                                .setTooltip(Component.translatable("shoverlay.option.auto_hide_fps_on_zakoopt.tooltip"))
                                .setDefaultValue(true)
                                .setBinding(
                                        value -> ShOverlayConfig.get().autoHideFpsOnZakoOpt = value,
                                        () -> ShOverlayConfig.get().autoHideFpsOnZakoOpt)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createExternalButtonOption(optionId("open_settings"))
                                .setName(Component.translatable("shoverlay.option.open_settings"))
                                .setTooltip(Component.translatable("shoverlay.option.open_settings.tooltip"))
                                .setScreenConsumer(SodiumConfigIntegration::openConfigScreen));
    }

    private static OptionPageBuilder buildCountersPage(ConfigBuilder builder) {
        OptionPageBuilder page = builder.createOptionPage()
                .setName(Component.translatable("shoverlay.page.counters"))
                .addOption(
                        builder.createEnumOption(optionId("counter_color"), ShOverlayColor.class)
                                .setName(Component.translatable("shoverlay.option.counter_color"))
                                .setTooltip(Component.translatable("shoverlay.option.counter_color.tooltip"))
                                .setElementNameProvider(ShOverlayColor::displayName)
                                .setDefaultValue(ShOverlayColor.WHITE)
                                .setBinding(
                                        value -> ShOverlayConfig.get().counters().color = value,
                                        () -> ShOverlayConfig.get().counters().color)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createIntegerOption(optionId("counter_scale"))
                                .setName(Component.translatable("shoverlay.option.counter_scale"))
                                .setTooltip(Component.translatable("shoverlay.option.counter_scale.tooltip"))
                                .setDefaultValue(100)
                                .setRange(ShOverlayConfig.MIN_SCALE_PERCENT, ShOverlayConfig.MAX_SCALE_PERCENT,
                                        ShOverlayConfig.SCALE_STEP)
                                .setValueFormatter(value -> Component.literal(value + "%"))
                                .setBinding(
                                        value -> {
                                            ShOverlayConfig config = ShOverlayConfig.get();
                                            config.counters().scalePercent = value;
                                            config.clamp();
                                        },
                                        () -> ShOverlayConfig.get().counters().scalePercent)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createBooleanOption(optionId("counter_shadow"))
                                .setName(Component.translatable("shoverlay.option.counter_shadow"))
                                .setTooltip(Component.translatable("shoverlay.option.counter_shadow.tooltip"))
                                .setDefaultValue(true)
                                .setBinding(
                                        value -> ShOverlayConfig.get().counters().shadow = value,
                                        () -> ShOverlayConfig.get().counters().shadow)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createBooleanOption(optionId("counter_background"))
                                .setName(Component.translatable("shoverlay.option.counter_background"))
                                .setTooltip(Component.translatable("shoverlay.option.counter_background.tooltip"))
                                .setDefaultValue(false)
                                .setBinding(
                                        value -> ShOverlayConfig.get().counters().background = value,
                                        () -> ShOverlayConfig.get().counters().background)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig));

        for (ShOverlayItemCounter counter : ShOverlayItemCounter.values()) {
            Component counterName = Component.translatable(counter.translationKey);

            page.addOption(
                    builder.createBooleanOption(optionId(counter.id + "_enabled"))
                            .setName(Component.translatable("shoverlay.option.counter_enabled", counterName))
                            .setTooltip(Component.translatable("shoverlay.option.counter_enabled.tooltip", counterName))
                            .setDefaultValue(true)
                            .setBinding(
                                    value -> ShOverlayConfig.get().setCounterEnabled(counter, value),
                                    () -> ShOverlayConfig.get().isCounterEnabled(counter))
                            .setStorageHandler(SodiumConfigIntegration::saveConfig));

            page.addOption(
                    builder.createIntegerOption(optionId(counter.id + "_pos_x"))
                            .setName(Component.translatable("shoverlay.option.counter_pos_x", counterName))
                            .setTooltip(Component.translatable("shoverlay.option.counter_pos_x.tooltip", counterName))
                            .setDefaultValue((int) Math.round(ShOverlayConfig.DEFAULT_COUNTER_POS_X * 100.0))
                            .setRange(0, 100, 1)
                            .setValueFormatter(value -> Component.literal(value + "%"))
                            .setBinding(
                                    value -> {
                                        ShOverlayConfig config = ShOverlayConfig.get();
                                        config.setCounterPosX(counter, value / 100.0);
                                        config.clamp();
                                    },
                                    () -> (int) Math.round(ShOverlayConfig.get().counterPosX(counter) * 100.0))
                            .setStorageHandler(SodiumConfigIntegration::saveConfig));

            page.addOption(
                    builder.createIntegerOption(optionId(counter.id + "_pos_y"))
                            .setName(Component.translatable("shoverlay.option.counter_pos_y", counterName))
                            .setTooltip(Component.translatable("shoverlay.option.counter_pos_y.tooltip", counterName))
                            .setDefaultValue((int) Math.round(ShOverlayConfig.defaultCounterPosY(counter) * 100.0))
                            .setRange(0, 100, 1)
                            .setValueFormatter(value -> Component.literal(value + "%"))
                            .setBinding(
                                    value -> {
                                        ShOverlayConfig config = ShOverlayConfig.get();
                                        config.setCounterPosY(counter, value / 100.0);
                                        config.clamp();
                                    },
                                    () -> (int) Math.round(ShOverlayConfig.get().counterPosY(counter) * 100.0))
                            .setStorageHandler(SodiumConfigIntegration::saveConfig));
        }

        return page;
    }

    private static OptionPageBuilder buildTooltipsPage(ConfigBuilder builder) {
        return builder.createOptionPage()
                .setName(Component.translatable("shoverlay.page.tooltips"))
                .addOption(
                        builder.createBooleanOption(optionId("durability_tooltip"))
                                .setName(Component.translatable("shoverlay.option.durability_tooltip"))
                                .setTooltip(Component.translatable("shoverlay.option.durability_tooltip.tooltip"))
                                .setDefaultValue(true)
                                .setBinding(
                                        value -> ShOverlayConfig.get().durabilityTooltip = value,
                                        () -> ShOverlayConfig.get().durabilityTooltip)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig));
    }

    private static OptionPageBuilder buildGraphicsPage(ConfigBuilder builder) {
        return builder.createOptionPage()
                .setName(Component.translatable("shoverlay.page.graphics"))
                .addOption(
                        builder.createEnumOption(optionId("graphics_preset"), ShOverlayGraphicsPreset.class)
                                .setName(Component.translatable("shoverlay.option.graphics_preset"))
                                .setTooltip(preset -> Component.translatable("shoverlay.option.graphics_preset.tooltip")
                                        .append(Component.literal(" "))
                                        .append(Component.translatable(preset.descriptionKey())))
                                .setElementNameProvider(preset -> Component.translatable(preset.translationKey()))
                                .setDefaultValue(ShOverlayGraphicsPreset.MAX_FPS)
                                .setBinding(
                                        value -> ShOverlayGraphics.apply(Minecraft.getInstance(), value),
                                        () -> ShOverlayGraphics.currentPreset(Minecraft.getInstance()))
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createEnumOption(optionId("game_language"), ShOverlayLanguage.Option.class)
                                .setName(Component.translatable("shoverlay.option.game_language"))
                                .setTooltip(Component.translatable("shoverlay.option.game_language.tooltip"))
                                .setElementNameProvider(language -> Component.translatable(language.translationKey()))
                                .setDefaultValue(ShOverlayLanguage.Option.ENGLISH)
                                .setBinding(
                                        language -> ShOverlayLanguageSwitcher.setLanguage(
                                                Minecraft.getInstance(), language.code()),
                                        () -> ShOverlayLanguage.Option.fromCode(
                                                ShOverlayLanguageSwitcher.currentLanguageCode(Minecraft.getInstance())))
                                .setStorageHandler(SodiumConfigIntegration::saveConfig));
    }

    private static Identifier optionId(String path) {
        // Путь Identifier в Minecraft допускает только [a-z0-9/._-], поэтому camelCase id счётчиков приводим к нижнему регистру
        return Identifier.fromNamespaceAndPath(ShOverlay.MOD_ID, path.toLowerCase(java.util.Locale.ROOT));
    }

    private static void saveConfig() {
        ShOverlayConfig.get().save();
    }

    /** Открывает обычный экран настроек ShOverlay (с превью и перетаскиванием счётчиков). */
    private static void openConfigScreen(Screen parent) {
        Minecraft.getInstance().setScreen(new ShOverlayConfigScreen(parent));
    }
}
