package com.shadowis.shoverlay.compat;

import com.shadowis.shoverlay.ShOverlay;
import com.shadowis.shoverlay.ShOverlayColor;
import com.shadowis.shoverlay.ShOverlayConfig;
import com.shadowis.shoverlay.ShOverlayConfigScreen;
import com.shadowis.shoverlay.ShOverlayGraphics;
import com.shadowis.shoverlay.ShOverlayGraphicsPreset;
import com.shadowis.shoverlay.ShOverlayGridSnap;
import com.shadowis.shoverlay.ShOverlayItemCounter;
import com.shadowis.shoverlay.ShOverlayLanguage;
import com.shadowis.shoverlay.ShOverlayLanguageSwitcher;
import com.shadowis.shoverlay.ShOverlayMainMenuBackground;
import com.shadowis.shoverlay.ShOverlayProfile;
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
    /** Варианты выбора пресета в Sodium: пять пресетов ShOverlay и режим «Пользовательский». */
    public enum GraphicsPresetOption {
        MINIMAL(ShOverlayGraphicsPreset.MINIMAL),
        LOW(ShOverlayGraphicsPreset.LOW),
        MEDIUM(ShOverlayGraphicsPreset.MEDIUM),
        HIGH(ShOverlayGraphicsPreset.HIGH),
        MAX(ShOverlayGraphicsPreset.MAX),
        CUSTOM(null);

        final ShOverlayGraphicsPreset preset;

        GraphicsPresetOption(ShOverlayGraphicsPreset preset) {
            this.preset = preset;
        }

        String translationKey() {
            return preset == null ? "shoverlay.graphics.custom" : preset.translationKey();
        }

        String descriptionKey() {
            return preset == null ? "shoverlay.graphics.custom.desc" : preset.descriptionKey();
        }

        static GraphicsPresetOption from(ShOverlayGraphicsPreset preset) {
            for (GraphicsPresetOption option : values()) {
                if (option.preset == preset) {
                    return option;
                }
            }
            return CUSTOM;
        }
    }

    /** Допустимые шаги сетки для Sodium: только 4, 8 и 16 px (без промежуточного 12). */
    public enum GridStepOption {
        PX4(4), PX8(8), PX16(16);

        final int pixels;

        GridStepOption(int pixels) {
            this.pixels = pixels;
        }

        static GridStepOption fromPixels(int pixels) {
            int normalized = ShOverlayGridSnap.normalizeStep(pixels);
            return switch (normalized) {
                case 4 -> PX4;
                case 16 -> PX16;
                default -> PX8;
            };
        }
    }

    @Override
    public void registerConfigLate(ConfigBuilder builder) {
        // На случай, если Sodium зарегистрирует настройки раньше нашей клиентской точки входа
        ShOverlayConfig.get();

        OptionPageBuilder fpsPage = buildFpsPage(builder);
        OptionPageBuilder hudPage = buildHudPage(builder);
        OptionPageBuilder countersPage = buildCountersPage(builder);
        OptionPageBuilder tooltipsPage = buildTooltipsPage(builder);
        OptionPageBuilder graphicsPage = buildGraphicsPage(builder);
        OptionPageBuilder mainMenuPage = buildMainMenuPage(builder);
        OptionPageBuilder experimentalPage = buildExperimentalPage(builder);
        OptionPageBuilder integrationsPage = buildIntegrationsPage(builder);

        builder.registerOwnModOptions()
                // Иконка мода лежит в assets/shoverlay/icon.png (тот же файл, что в fabric.mod.json)
                .setNonTintedIcon(Identifier.fromNamespaceAndPath(ShOverlay.MOD_ID, "icon.png"))
                .addPage(fpsPage)
                .addPage(hudPage)
                .addPage(countersPage)
                .addPage(tooltipsPage)
                .addPage(graphicsPage)
                .addPage(mainMenuPage)
                .addPage(experimentalPage)
                .addPage(integrationsPage);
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
                        builder.createBooleanOption(optionId("compact_labels"))
                                .setName(Component.translatable("shoverlay.option.compact_labels"))
                                .setTooltip(Component.translatable("shoverlay.option.compact_labels.tooltip"))
                                .setDefaultValue(true)
                                .setBinding(
                                        value -> ShOverlayConfig.get().compactLabels = value,
                                        () -> ShOverlayConfig.get().compactLabels)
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
                        builder.createBooleanOption(optionId("hide_hud_on_ok_zoomer"))
                                .setName(Component.translatable("shoverlay.option.hide_hud_on_ok_zoomer"))
                                .setTooltip(Component.translatable("shoverlay.option.hide_hud_on_ok_zoomer.tooltip"))
                                .setDefaultValue(true)
                                .setBinding(
                                        value -> ShOverlayConfig.get().hideHudOnOkZoomer = value,
                                        () -> ShOverlayConfig.get().hideHudOnOkZoomer)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createBooleanOption(optionId("hide_hud_on_zoomify"))
                                .setName(Component.translatable("shoverlay.option.hide_hud_on_zoomify"))
                                .setTooltip(Component.translatable("shoverlay.option.hide_hud_on_zoomify.tooltip"))
                                .setDefaultValue(true)
                                .setBinding(
                                        value -> ShOverlayConfig.get().hideHudOnZoomify = value,
                                        () -> ShOverlayConfig.get().hideHudOnZoomify)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createExternalButtonOption(optionId("open_settings"))
                                .setName(Component.translatable("shoverlay.option.open_settings"))
                                .setTooltip(Component.translatable("shoverlay.option.open_settings.tooltip"))
                                .setScreenConsumer(SodiumConfigIntegration::openConfigScreen));
    }

    private static OptionPageBuilder buildHudPage(ConfigBuilder builder) {
        OptionPageBuilder page = builder.createOptionPage()
                .setName(Component.translatable("shoverlay.page.hud"))
                .addOption(
                        builder.createEnumOption(optionId("layout_profile"), ShOverlayProfile.class)
                                .setName(Component.translatable("shoverlay.option.layout_profile"))
                                .setTooltip(Component.translatable("shoverlay.option.layout_profile.tooltip"))
                                .setElementNameProvider(profile -> Component.translatable(profile.translationKey))
                                .setDefaultValue(ShOverlayProfile.PVP)
                                .setBinding(
                                        profile -> ShOverlayConfig.get().switchProfile(profile),
                                        () -> ShOverlayConfig.get().activeProfileEnum())
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createBooleanOption(optionId("grid_snap"))
                                .setName(Component.translatable("shoverlay.option.grid_snap"))
                                .setTooltip(Component.translatable("shoverlay.option.grid_snap.tooltip"))
                                .setDefaultValue(true)
                                .setBinding(
                                        value -> ShOverlayConfig.get().gridSnap = value,
                                        () -> ShOverlayConfig.get().gridSnap)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createEnumOption(optionId("grid_step"), GridStepOption.class)
                                .setName(Component.translatable("shoverlay.option.grid_step"))
                                .setTooltip(Component.translatable("shoverlay.option.grid_step.tooltip"))
                                .setElementNameProvider(step -> Component.literal(step.pixels + " px"))
                                .setDefaultValue(GridStepOption.fromPixels(ShOverlayConfig.DEFAULT_GRID_STEP))
                                .setBinding(
                                        step -> {
                                            ShOverlayConfig config = ShOverlayConfig.get();
                                            config.gridStep = step.pixels;
                                            config.clamp();
                                        },
                                        () -> GridStepOption.fromPixels(ShOverlayConfig.get().gridStep))
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createBooleanOption(optionId("cps_enabled"))
                                .setName(Component.translatable("shoverlay.option.cps_enabled"))
                                .setTooltip(Component.translatable("shoverlay.option.cps_enabled.tooltip"))
                                .setDefaultValue(true)
                                .setBinding(
                                        value -> ShOverlayConfig.get().cps().enabled = value,
                                        () -> ShOverlayConfig.get().cps().enabled)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createBooleanOption(optionId("cps_right"))
                                .setName(Component.translatable("shoverlay.option.cps_right"))
                                .setTooltip(Component.translatable("shoverlay.option.cps_right.tooltip"))
                                .setDefaultValue(true)
                                .setBinding(
                                        value -> ShOverlayConfig.get().cps().showRightButton = value,
                                        () -> ShOverlayConfig.get().cps().showRightButton)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createBooleanOption(optionId("coords_enabled"))
                                .setName(Component.translatable("shoverlay.option.coords_enabled"))
                                .setTooltip(Component.translatable("shoverlay.option.coords_enabled.tooltip"))
                                .setDefaultValue(false)
                                .setBinding(
                                        value -> ShOverlayConfig.get().coordinates().enabled = value,
                                        () -> ShOverlayConfig.get().coordinates().enabled)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createBooleanOption(optionId("coords_show_facing"))
                                .setName(Component.translatable("shoverlay.option.coords_show_facing"))
                                .setTooltip(Component.translatable("shoverlay.option.coords_show_facing.tooltip"))
                                .setDefaultValue(true)
                                .setBinding(
                                        value -> ShOverlayConfig.get().coordinates().showFacing = value,
                                        () -> ShOverlayConfig.get().coordinates().showFacing)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createBooleanOption(optionId("coords_eight_directions"))
                                .setName(Component.translatable("shoverlay.option.coords_eight_directions"))
                                .setTooltip(Component.translatable("shoverlay.option.coords_eight_directions.tooltip"))
                                .setDefaultValue(true)
                                .setBinding(
                                        value -> ShOverlayConfig.get().coordinates().eightDirections = value,
                                        () -> ShOverlayConfig.get().coordinates().eightDirections)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createBooleanOption(optionId("coords_two_lines"))
                                .setName(Component.translatable("shoverlay.option.coords_two_lines"))
                                .setTooltip(Component.translatable("shoverlay.option.coords_two_lines.tooltip"))
                                .setDefaultValue(false)
                                .setBinding(
                                        value -> ShOverlayConfig.get().coordinates().twoLines = value,
                                        () -> ShOverlayConfig.get().coordinates().twoLines)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createEnumOption(optionId("hud_color"), ShOverlayColor.class)
                                .setName(Component.translatable("shoverlay.option.hud_color"))
                                .setTooltip(Component.translatable("shoverlay.option.hud_color.tooltip"))
                                .setElementNameProvider(ShOverlayColor::displayName)
                                .setDefaultValue(ShOverlayColor.WHITE)
                                .setBinding(
                                        value -> ShOverlayConfig.get().hudStyle().color = value,
                                        () -> ShOverlayConfig.get().hudStyle().color)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createIntegerOption(optionId("hud_scale"))
                                .setName(Component.translatable("shoverlay.option.hud_scale"))
                                .setTooltip(Component.translatable("shoverlay.option.hud_scale.tooltip"))
                                .setDefaultValue(100)
                                .setRange(ShOverlayConfig.MIN_SCALE_PERCENT, ShOverlayConfig.MAX_SCALE_PERCENT,
                                        ShOverlayConfig.SCALE_STEP)
                                .setValueFormatter(value -> Component.literal(value + "%"))
                                .setBinding(
                                        value -> ShOverlayConfig.get().hudStyle().scalePercent = value,
                                        () -> ShOverlayConfig.get().hudStyle().scalePercent)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createBooleanOption(optionId("hud_shadow"))
                                .setName(Component.translatable("shoverlay.option.hud_shadow"))
                                .setTooltip(Component.translatable("shoverlay.option.hud_shadow.tooltip"))
                                .setDefaultValue(true)
                                .setBinding(
                                        value -> ShOverlayConfig.get().hudStyle().shadow = value,
                                        () -> ShOverlayConfig.get().hudStyle().shadow)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createBooleanOption(optionId("hud_background"))
                                .setName(Component.translatable("shoverlay.option.hud_background"))
                                .setTooltip(Component.translatable("shoverlay.option.hud_background.tooltip"))
                                .setDefaultValue(false)
                                .setBinding(
                                        value -> ShOverlayConfig.get().hudStyle().background = value,
                                        () -> ShOverlayConfig.get().hudStyle().background)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig));
        return page;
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
                        builder.createBooleanOption(optionId("night_vision"))
                                .setName(Component.translatable("shoverlay.option.night_vision"))
                                .setTooltip(Component.translatable("shoverlay.option.night_vision.tooltip"))
                                .setDefaultValue(false)
                                .setBinding(
                                        value -> ShOverlayConfig.get().nightVision = value,
                                        () -> ShOverlayConfig.get().nightVision)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createEnumOption(optionId("graphics_preset"), GraphicsPresetOption.class)
                                .setName(Component.translatable("shoverlay.option.graphics_preset"))
                                .setTooltip(option -> Component.translatable("shoverlay.option.graphics_preset.tooltip")
                                        .append(Component.literal(" "))
                                        .append(Component.translatable(option.descriptionKey())))
                                .setElementNameProvider(option -> Component.translatable(option.translationKey()))
                                .setDefaultValue(GraphicsPresetOption.MEDIUM)
                                .setBinding(
                                        option -> {
                                            if (option.preset != null) {
                                                ShOverlayGraphics.apply(Minecraft.getInstance(), option.preset);
                                            }
                                        },
                                        () -> ShOverlayGraphics.currentPreset(Minecraft.getInstance())
                                                .map(GraphicsPresetOption::from)
                                                .orElse(GraphicsPresetOption.CUSTOM))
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

    private static OptionPageBuilder buildMainMenuPage(ConfigBuilder builder) {
        return builder.createOptionPage()
                .setName(Component.translatable("shoverlay.page.main_menu"))
                .addOption(
                        builder.createBooleanOption(optionId("main_menu_enabled"))
                                .setName(Component.translatable("shoverlay.option.main_menu_enabled"))
                                .setTooltip(Component.translatable("shoverlay.option.main_menu_enabled.tooltip"))
                                .setDefaultValue(false)
                                .setBinding(
                                        value -> ShOverlayConfig.get().mainMenu().enabled = value,
                                        () -> ShOverlayConfig.get().mainMenu().enabled)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createBooleanOption(optionId("main_menu_left_align_buttons"))
                                .setName(Component.translatable("shoverlay.option.main_menu_left_align_buttons"))
                                .setTooltip(Component.translatable("shoverlay.option.main_menu_left_align_buttons.tooltip"))
                                .setDefaultValue(true)
                                .setBinding(
                                        value -> ShOverlayConfig.get().mainMenu().leftAlignButtons = value,
                                        () -> ShOverlayConfig.get().mainMenu().leftAlignButtons)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createBooleanOption(optionId("main_menu_hide_logo"))
                                .setName(Component.translatable("shoverlay.option.main_menu_hide_logo"))
                                .setTooltip(Component.translatable("shoverlay.option.main_menu_hide_logo.tooltip"))
                                .setDefaultValue(true)
                                .setBinding(
                                        value -> ShOverlayConfig.get().mainMenu().hideLogo = value,
                                        () -> ShOverlayConfig.get().mainMenu().hideLogo)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createBooleanOption(optionId("main_menu_hide_splash"))
                                .setName(Component.translatable("shoverlay.option.main_menu_hide_splash"))
                                .setTooltip(Component.translatable("shoverlay.option.main_menu_hide_splash.tooltip"))
                                .setDefaultValue(true)
                                .setBinding(
                                        value -> ShOverlayConfig.get().mainMenu().hideSplash = value,
                                        () -> ShOverlayConfig.get().mainMenu().hideSplash)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createBooleanOption(optionId("main_menu_hide_version"))
                                .setName(Component.translatable("shoverlay.option.main_menu_hide_version"))
                                .setTooltip(Component.translatable("shoverlay.option.main_menu_hide_version.tooltip"))
                                .setDefaultValue(true)
                                .setBinding(
                                        value -> ShOverlayConfig.get().mainMenu().hideVersion = value,
                                        () -> ShOverlayConfig.get().mainMenu().hideVersion)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createBooleanOption(optionId("main_menu_hide_copyright"))
                                .setName(Component.translatable("shoverlay.option.main_menu_hide_copyright"))
                                .setTooltip(Component.translatable("shoverlay.option.main_menu_hide_copyright.tooltip"))
                                .setDefaultValue(true)
                                .setBinding(
                                        value -> ShOverlayConfig.get().mainMenu().hideCopyright = value,
                                        () -> ShOverlayConfig.get().mainMenu().hideCopyright)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createBooleanOption(optionId("main_menu_hide_realms"))
                                .setName(Component.translatable("shoverlay.option.main_menu_hide_realms"))
                                .setTooltip(Component.translatable("shoverlay.option.main_menu_hide_realms.tooltip"))
                                .setDefaultValue(true)
                                .setBinding(
                                        value -> ShOverlayConfig.get().mainMenu().hideRealms = value,
                                        () -> ShOverlayConfig.get().mainMenu().hideRealms)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createEnumOption(optionId("main_menu_block_background"), ShOverlayMainMenuBackground.class)
                                .setName(Component.translatable("shoverlay.option.main_menu_block_background"))
                                .setTooltip(Component.translatable("shoverlay.option.main_menu_block_background.tooltip"))
                                .setElementNameProvider(background -> Component.translatable(background.translationKey()))
                                .setDefaultValue(ShOverlayMainMenuBackground.RANDOM)
                                .setBinding(
                                        value -> ShOverlayConfig.get().mainMenu().blockBackground = value,
                                        () -> ShOverlayConfig.get().mainMenu().blockBackground)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig));
    }

    private static OptionPageBuilder buildExperimentalPage(ConfigBuilder builder) {
        return builder.createOptionPage()
                .setName(Component.translatable("shoverlay.page.experimental"))
                .addOption(
                        builder.createBooleanOption(optionId("hide_options_extra_buttons"))
                                .setName(Component.translatable("shoverlay.option.hide_options_extra_buttons"))
                                .setTooltip(Component.translatable("shoverlay.option.hide_options_extra_buttons.tooltip"))
                                .setDefaultValue(false)
                                .setBinding(
                                        value -> ShOverlayConfig.get().interfaceTweaks().hideOptionsExtraButtons = value,
                                        () -> ShOverlayConfig.get().interfaceTweaks().hideOptionsExtraButtons)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createBooleanOption(optionId("skip_world_backup_prompt"))
                                .setName(Component.translatable("shoverlay.option.skip_world_backup_prompt"))
                                .setTooltip(Component.translatable("shoverlay.option.skip_world_backup_prompt.tooltip"))
                                .setDefaultValue(false)
                                .setBinding(
                                        value -> ShOverlayConfig.get().interfaceTweaks().skipWorldBackupPrompt = value,
                                        () -> ShOverlayConfig.get().interfaceTweaks().skipWorldBackupPrompt)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createBooleanOption(optionId("hide_builtin_resource_packs"))
                                .setName(Component.translatable("shoverlay.option.hide_builtin_resource_packs"))
                                .setTooltip(Component.translatable("shoverlay.option.hide_builtin_resource_packs.tooltip"))
                                .setDefaultValue(false)
                                .setBinding(
                                        value -> ShOverlayConfig.get().interfaceTweaks().hideBuiltInResourcePacks = value,
                                        () -> ShOverlayConfig.get().interfaceTweaks().hideBuiltInResourcePacks)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createBooleanOption(optionId("hide_incompatible_pack_highlight"))
                                .setName(Component.translatable("shoverlay.option.hide_incompatible_pack_highlight"))
                                .setTooltip(Component.translatable("shoverlay.option.hide_incompatible_pack_highlight.tooltip"))
                                .setDefaultValue(false)
                                .setBinding(
                                        value -> ShOverlayConfig.get().interfaceTweaks().hideIncompatiblePackHighlight = value,
                                        () -> ShOverlayConfig.get().interfaceTweaks().hideIncompatiblePackHighlight)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createBooleanOption(optionId("remove_narrator"))
                                .setName(Component.translatable("shoverlay.option.remove_narrator"))
                                .setTooltip(Component.translatable("shoverlay.option.remove_narrator.tooltip"))
                                .setDefaultValue(false)
                                .setBinding(
                                        value -> ShOverlayConfig.get().interfaceTweaks().removeNarrator = value,
                                        () -> ShOverlayConfig.get().interfaceTweaks().removeNarrator)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig));
    }

    private static OptionPageBuilder buildIntegrationsPage(ConfigBuilder builder) {
        return builder.createOptionPage()
                .setName(Component.translatable("shoverlay.page.integrations"))
                .addOption(
                        builder.createBooleanOption(optionId("iris_auto_apply"))
                                .setName(Component.translatable("shoverlay.option.iris_auto_apply"))
                                .setTooltip(Component.translatable("shoverlay.option.iris_auto_apply.tooltip"))
                                .setDefaultValue(false)
                                .setBinding(
                                        value -> ShOverlayConfig.get().irisShaders().autoApply = value,
                                        () -> ShOverlayConfig.get().irisShaders().autoApply)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createBooleanOption(optionId("iris_shaders_enabled"))
                                .setName(Component.translatable("shoverlay.option.iris_shaders_enabled"))
                                .setTooltip(Component.translatable("shoverlay.option.iris_shaders_enabled.tooltip"))
                                .setDefaultValue(true)
                                .setBinding(
                                        value -> ShOverlayConfig.get().irisShaders().shadersEnabled = value,
                                        () -> ShOverlayConfig.get().irisShaders().shadersEnabled)
                                .setStorageHandler(SodiumConfigIntegration::saveConfig))
                .addOption(
                        builder.createExternalButtonOption(optionId("open_settings_integrations"))
                                .setName(Component.translatable("shoverlay.option.integrations_open_settings"))
                                .setTooltip(Component.translatable("shoverlay.option.integrations_open_settings.tooltip"))
                                .setScreenConsumer(SodiumConfigIntegration::openConfigScreen));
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
