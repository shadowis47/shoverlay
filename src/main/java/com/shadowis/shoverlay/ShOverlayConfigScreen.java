package com.shadowis.shoverlay;

import com.shadowis.shoverlay.compat.IrisShadersCompat;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

/**
 * Минималистичный двухколоночный экран настроек ShOverlay в духе Sodium и современного
 * ванильного Minecraft: тёмная полупрозрачная подложка, тонкие разделители 1 px,
 * левая панель навигации (~140 px) с разделами «Виджеты», «Референс»,
 * «Экспериментальное», «Внешний вид», «Графика», «Главное меню», «Интеграции»
 * и «О моде», справа — список строк
 * высотой 24 px со скроллом (название слева,
 * переключатель ВКЛ/ВЫКЛ, ползунок или выбор значения справа).
 * Нижняя панель действий: «Редактировать HUD» и «Готово».
 */
public class ShOverlayConfigScreen extends Screen {
    private static final int BACKDROP_COLOR = 0xB80B0E12;
    private static final int SIDEBAR_COLOR = 0xE010141A;
    private static final int CONTENT_COLOR = 0x9E0F1217;
    private static final int BOTTOM_BAR_COLOR = 0xE010141A;
    private static final int DIVIDER_COLOR = 0xFF2A3038;
    private static final int ROW_DIVIDER_COLOR = 0xFF222831;
    private static final int ROW_HOVER_COLOR = 0x22FFFFFF;
    private static final int ACCENT_COLOR = 0xFF7DD3FC;
    private static final int TEXT_COLOR = 0xFFE8ECF1;
    private static final int MUTED_COLOR = 0xFF98A2AE;
    private static final int ON_COLOR = 0xFF7EE787;
    private static final int CONTROL_BG_COLOR = 0xFF1A2029;
    private static final int CONTROL_HOVER_COLOR = 0xFF232C38;
    private static final int CONTROL_BORDER_COLOR = 0x44FFFFFF;
    private static final int CONTROL_ACTIVE_BORDER = 0xFF3B82F6;
    private static final int SLIDER_TRACK_COLOR = 0x55FFFFFF;
    private static final int SLIDER_FILL_COLOR = 0xFF3B82F6;

    private enum Section {
        WIDGETS("shoverlay.tab.widgets"),
        REFERENCE("shoverlay.tab.reference"),
        EXPERIMENTAL("shoverlay.tab.experimental"),
        APPEARANCE("shoverlay.tab.appearance"),
        GRAPHICS("shoverlay.tab.graphics"),
        MAIN_MENU("shoverlay.tab.main_menu"),
        INTEGRATIONS("shoverlay.tab.integrations"),
        ABOUT("shoverlay.tab.about");

        final String translationKey;

        Section(String translationKey) {
            this.translationKey = translationKey;
        }
    }

    private enum RowKind {
        TOGGLE, CHOICE, SLIDER, STATIC, DIVIDER
    }

    private static final class Row {
        final RowKind kind;
        final Component label;
        final Supplier<Component> value;
        final Runnable action;
        final DoubleSupplier slider;
        final DoubleConsumer sliderSetter;
        final BooleanSupplier isOn;

        Row(RowKind kind, Component label, Supplier<Component> value, Runnable action,
            DoubleSupplier slider, DoubleConsumer sliderSetter, BooleanSupplier isOn) {
            this.kind = kind;
            this.label = label;
            this.value = value;
            this.action = action;
            this.slider = slider;
            this.sliderSetter = sliderSetter;
            this.isOn = isOn;
        }
    }

    private final Screen parent;
    private final ShOverlayConfig config;

    private Section activeSection = Section.WIDGETS;
    private List<Row> rows = List.of();
    private int scroll;
    private int draggingSliderIndex = -1;
    private Component notice;
    private Component referenceNotice;

    public ShOverlayConfigScreen(Screen parent) {
        super(Component.translatable("shoverlay.config.title"));
        this.parent = parent;
        this.config = ShOverlayConfig.get();
    }

    private static Component tr(String key) {
        return Component.translatable(key);
    }

    private static Component onOff(boolean value) {
        return Component.translatable(value ? "shoverlay.config.on" : "shoverlay.config.off");
    }

    private static String modVersion() {
        return FabricLoader.getInstance()
                .getModContainer(ShOverlay.MOD_ID)
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
    }

    @Override
    protected void init() {
        rebuildRows();
    }

    private void rebuildRows() {
        List<Row> list = new ArrayList<>();
        switch (this.activeSection) {
            case WIDGETS -> buildWidgetRows(list);
            case REFERENCE -> buildReferenceRows(list);
            case EXPERIMENTAL -> buildExperimentalRows(list);
            case APPEARANCE -> buildAppearanceRows(list);
            case GRAPHICS -> buildGraphicsRows(list);
            case MAIN_MENU -> buildMainMenuRows(list);
            case INTEGRATIONS -> buildIntegrationRows(list);
            case ABOUT -> buildAboutRows(list);
        }
        this.rows = List.copyOf(list);
        ShOverlayConfigLayout.Rect viewport = ShOverlayConfigLayout.rowsViewport(this.width, this.height);
        this.scroll = ShOverlayConfigLayout.clampScroll(this.scroll, this.rows.size(), viewport.height());
    }

    private void buildWidgetRows(List<Row> list) {
        list.add(toggle(tr("shoverlay.option.enabled"),
                () -> this.config.enabled, value -> this.config.enabled = value));
        list.add(toggle(tr("shoverlay.option.show_label"),
                () -> this.config.showLabel, value -> this.config.showLabel = value));
        list.add(divider());
        list.add(toggle(tr("shoverlay.option.cps_enabled"),
                () -> this.config.cps().enabled, value -> this.config.cps().enabled = value));
        list.add(toggle(tr("shoverlay.option.cps_right"),
                () -> this.config.cps().showRightButton, value -> this.config.cps().showRightButton = value));
        list.add(toggle(tr("shoverlay.option.coords_enabled"),
                () -> this.config.coordinates().enabled, value -> this.config.coordinates().enabled = value));
        list.add(toggle(tr("shoverlay.option.coords_show_facing"),
                () -> this.config.coordinates().showFacing, value -> this.config.coordinates().showFacing = value));
        list.add(toggle(tr("shoverlay.option.coords_eight_directions"),
                () -> this.config.coordinates().eightDirections, value -> this.config.coordinates().eightDirections = value));
        list.add(toggle(tr("shoverlay.option.coords_two_lines"),
                () -> this.config.coordinates().twoLines, value -> this.config.coordinates().twoLines = value));
        list.add(divider());
        for (ShOverlayItemCounter counter : ShOverlayItemCounter.values()) {
            Component label = Component.translatable("shoverlay.option.counter_enabled",
                    Component.translatable(counter.translationKey));
            list.add(toggle(label,
                    () -> this.config.isCounterEnabled(counter),
                    value -> this.config.setCounterEnabled(counter, value)));
        }
        list.add(divider());
        list.add(toggle(tr("shoverlay.option.durability_tooltip"),
                () -> this.config.durabilityTooltip, value -> this.config.durabilityTooltip = value));
        list.add(toggle(tr("shoverlay.option.auto_hide_fps_on_zakoopt"),
                () -> this.config.autoHideFpsOnZakoOpt, value -> this.config.autoHideFpsOnZakoOpt = value));
        list.add(toggle(tr("shoverlay.option.grid_snap"),
                () -> this.config.gridSnap, value -> this.config.gridSnap = value));
        list.add(choice(tr("shoverlay.option.grid_step"),
                () -> Component.literal(this.config.gridStep + " px"),
                () -> {
                    List<Integer> options = ShOverlayGridSnap.gridStepOptions();
                    int index = options.indexOf(this.config.gridStep);
                    this.config.gridStep = options.get((index + 1) % options.size());
                }));
        list.add(divider());
        list.add(choice(tr("shoverlay.option.layout_profile"),
                () -> Component.translatable(this.config.activeProfileEnum().translationKey),
                () -> {
                    ShOverlayProfile[] profiles = ShOverlayProfile.values();
                    int next = (this.config.activeProfileEnum().ordinal() + 1) % profiles.length;
                    this.config.switchProfile(profiles[next]);
                }));
        list.add(choice(tr("shoverlay.config.resetProfile"),
                () -> tr("shoverlay.config.apply"),
                () -> this.config.resetActiveProfile()));
        list.add(divider());
        list.add(choice(tr("shoverlay.config.resetPositions"),
                () -> tr("shoverlay.config.apply"),
                () -> this.config.resetHudPositions()));
    }

    private void buildReferenceRows(List<Row> list) {
        ShOverlayConfig.ReferenceOverlay reference = this.config.referenceOverlay();
        list.add(toggle(tr("shoverlay.option.reference_enabled"),
                () -> reference.enabled, value -> reference.enabled = value));
        addReferenceSourceRows(list, reference, false);
        list.add(divider());
        list.add(referenceSlider("shoverlay.option.reference_scale",
                () -> reference.scalePercent,
                value -> reference.scalePercent = value,
                ShOverlayReference.MIN_SCALE_PERCENT, ShOverlayReference.MAX_SCALE_PERCENT,
                ShOverlayReference.SCALE_STEP, true));
        list.add(referenceSlider("shoverlay.option.reference_opacity",
                () -> reference.opacityPercent,
                value -> reference.opacityPercent = value,
                ShOverlayReference.MIN_OPACITY_PERCENT, ShOverlayReference.MAX_OPACITY_PERCENT,
                ShOverlayReference.OPACITY_STEP, true));
        list.add(toggle(tr("shoverlay.option.reference_mirror"),
                () -> reference.mirror, value -> reference.mirror = value));
        list.add(divider());
        list.add(choice(tr("shoverlay.option.reference_reset_position"),
                () -> tr("shoverlay.config.apply"),
                () -> {
                    reference.posX = ShOverlayReference.DEFAULT_POS_X;
                    reference.posY = ShOverlayReference.DEFAULT_POS_Y;
                }));
        list.add(staticRow(tr("shoverlay.reference.formats"),
                () -> tr("shoverlay.reference.formats_hint")));
        list.add(staticRow(tr("shoverlay.reference.drop_hint"),
                () -> tr("shoverlay.reference.drop_hint_value")));
    }

    private void buildExperimentalRows(List<Row> list) {
        ShOverlayConfig.ReferenceOverlay reference = this.config.referenceOverlay();
        addReferenceSourceRows(list, reference, true);
        list.add(divider());
        list.add(toggle(tr("shoverlay.option.reference_video_paused"),
                () -> reference.videoPaused, value -> reference.videoPaused = value));
        list.add(toggle(tr("shoverlay.option.reference_video_loop"),
                () -> reference.videoLoop, value -> reference.videoLoop = value));
        list.add(new Row(RowKind.SLIDER,
                tr("shoverlay.option.reference_video_position"),
                () -> {
                    long duration = ShOverlayReferenceManager.mediaDurationMs();
                    if (!ShOverlayReferenceManager.isVideo() || duration <= 0L) {
                        return tr("shoverlay.reference.source.none");
                    }
                    long position = ShOverlayReferenceManager.currentVideoPositionMs();
                    return Component.literal(formatTime(position) + " / " + formatTime(duration));
                },
                null,
                () -> {
                    long duration = ShOverlayReferenceManager.mediaDurationMs();
                    if (!ShOverlayReferenceManager.isVideo() || duration <= 0L) {
                        return 0.0;
                    }
                    return ShOverlayReferenceManager.currentVideoPositionMs() / (double) duration;
                },
                fraction -> {
                    long duration = ShOverlayReferenceManager.mediaDurationMs();
                    if (ShOverlayReferenceManager.isVideo() && duration > 0L) {
                        ShOverlayReferenceManager.requestSeek(reference,
                                ShOverlayReference.seekMs(duration, fraction));
                    }
                },
                null));
        list.add(divider());
        list.add(staticRow(tr("shoverlay.experimental.formats_label"),
                () -> tr("shoverlay.experimental.formats_value")));
        list.add(staticRow(tr("shoverlay.experimental.volume_label"),
                () -> tr("shoverlay.experimental.volume_value")));
        list.add(staticRow(tr("shoverlay.experimental.settings_label"),
                () -> tr("shoverlay.experimental.settings_value")));
        list.add(staticRow(tr("shoverlay.reference.drop_hint"),
                () -> tr("shoverlay.experimental.drop_hint_value")));
    }

    private void addReferenceSourceRows(List<Row> list, ShOverlayConfig.ReferenceOverlay reference,
                                        boolean videoMode) {
        list.add(choice(tr("shoverlay.option.reference_source"),
                () -> {
                    String source = ShOverlayReference.normalizeSource(reference.source);
                    return !sourceMatchesSection(source, videoMode)
                            ? tr("shoverlay.reference.source.none")
                            : Component.literal(shortenSource(source));
                },
                () -> {
                    if (this.minecraft != null) {
                        this.minecraft.setScreen(
                                new ShOverlayReferenceSourceScreen(this, this.config, videoMode));
                    }
                }));
        list.add(staticRow(tr("shoverlay.option.reference_status"),
                () -> {
                    if (!sourceMatchesSection(ShOverlayReference.normalizeSource(reference.source),
                            videoMode)) {
                        return Component.literal("—");
                    }
                    Component value = Component.translatable(ShOverlayReferenceManager.statusKey());
                    String detail = ShOverlayReferenceManager.statusDetail();
                    if (detail != null && !detail.isBlank()) {
                        value = Component.empty()
                                .append(Component.translatable(ShOverlayReferenceManager.statusKey()))
                                .append(Component.literal(" (" + detail + ")"));
                    }
                    return value;
                }));
        if (this.referenceNotice != null) {
            Component result = this.referenceNotice;
            list.add(staticRow(tr("shoverlay.config.result"), () -> result));
        }
        if (ShOverlayReferenceManager.status() == ShOverlayReferenceManager.Status.READY
                && sourceMatchesSection(
                ShOverlayReference.normalizeSource(reference.source), videoMode)) {
            int mediaWidth = ShOverlayReferenceManager.mediaWidth();
            int mediaHeight = ShOverlayReferenceManager.mediaHeight();
            list.add(staticRow(tr("shoverlay.option.reference_dimensions"),
                    () -> Component.literal(mediaWidth + " × " + mediaHeight)));
        }
    }

    /**
     * Подходит ли источник текущему разделу: «Референс» показывает только изображения,
     * «Экспериментальное» — только локальное видео. Пустой источник подходит обоим.
     */
    private static boolean sourceMatchesSection(String normalizedSource, boolean videoMode) {
        if (normalizedSource == null || normalizedSource.isEmpty()) {
            return true;
        }
        ShOverlayReference.SourceKind kind = ShOverlayReference.classify(normalizedSource);
        if (videoMode) {
            return kind == ShOverlayReference.SourceKind.LOCAL_VIDEO;
        }
        return kind == ShOverlayReference.SourceKind.LOCAL_IMAGE
                || kind == ShOverlayReference.SourceKind.REMOTE_IMAGE
                || kind == ShOverlayReference.SourceKind.REMOTE_PAGE;
    }

    private static String shortenSource(String source) {
        String value = source;
        if (ShOverlayReference.isHttpUrl(value)) {
            int scheme = value.indexOf("://");
            if (scheme >= 0) {
                value = value.substring(scheme + 3);
            }
            int slash = value.indexOf('/');
            if (slash > 0) {
                value = value.substring(0, slash) + "/…" + value.substring(Math.max(slash + 1, value.length() - 12));
            }
        } else {
            int slash = Math.max(value.lastIndexOf('/'), value.lastIndexOf('\\'));
            if (slash >= 0 && slash < value.length() - 1) {
                value = value.substring(slash + 1);
            }
        }
        return value.length() > 48 ? value.substring(0, 45) + "…" : value;
    }

    private static String formatTime(long millis) {
        long seconds = Math.max(0L, millis) / 1000L;
        long minutes = seconds / 60L;
        long rest = seconds % 60L;
        return String.format("%d:%02d", minutes, rest);
    }

    private Row referenceSlider(String labelKey, java.util.function.IntSupplier getter,
                                java.util.function.IntConsumer setter, int min, int max, int step,
                                boolean percent) {
        int range = max - min;
        return new Row(RowKind.SLIDER, tr(labelKey),
                () -> {
                    int value = getter.getAsInt();
                    value = Math.max(min, Math.min(max, Math.round(value / (float) step) * step));
                    return Component.literal(value + (percent ? "%" : ""));
                },
                null,
                () -> (getter.getAsInt() - min) / (double) range,
                fraction -> {
                    int raw = min + (int) Math.round(fraction * range);
                    int snapped = Math.max(min, Math.min(max, Math.round(raw / (float) step) * step));
                    setter.accept(snapped);
                },
                null);
    }

    private void buildAppearanceRows(List<Row> list) {
        ShOverlayConfig.WidgetStyle style = this.config.hudStyle();
        ShOverlayConfig.ItemCounters counters = this.config.counters();

        list.add(toggle(tr("shoverlay.option.compact_labels"),
                () -> this.config.compactLabels, value -> this.config.compactLabels = value));
        list.add(colorChoice("shoverlay.option.color",
                () -> this.config.color, value -> this.config.color = value));
        list.add(percentSlider("shoverlay.option.scale",
                () -> this.config.scalePercent, value -> this.config.scalePercent = value));
        list.add(toggle(tr("shoverlay.option.shadow"),
                () -> this.config.shadow, value -> this.config.shadow = value));
        list.add(toggle(tr("shoverlay.option.background"),
                () -> this.config.background, value -> this.config.background = value));
        list.add(divider());
        list.add(colorChoice("shoverlay.option.hud_color",
                () -> style.color, value -> style.color = value));
        list.add(percentSlider("shoverlay.option.hud_scale",
                () -> style.scalePercent, value -> style.scalePercent = value));
        list.add(toggle(tr("shoverlay.option.hud_shadow"),
                () -> style.shadow, value -> style.shadow = value));
        list.add(toggle(tr("shoverlay.option.hud_background"),
                () -> style.background, value -> style.background = value));
        list.add(divider());
        list.add(colorChoice("shoverlay.option.counter_color",
                () -> counters.color, value -> counters.color = value));
        list.add(percentSlider("shoverlay.option.counter_scale",
                () -> counters.scalePercent, value -> counters.scalePercent = value));
        list.add(toggle(tr("shoverlay.option.counter_shadow"),
                () -> counters.shadow, value -> counters.shadow = value));
        list.add(toggle(tr("shoverlay.option.counter_background"),
                () -> counters.background, value -> counters.background = value));
    }

    private void buildMainMenuRows(List<Row> list) {
        ShOverlayConfig.MainMenu mainMenu = this.config.mainMenu();
        ShOverlayConfig.InterfaceTweaks tweaks = this.config.interfaceTweaks();

        list.add(toggle(tr("shoverlay.option.main_menu_enabled"),
                () -> mainMenu.enabled, value -> mainMenu.enabled = value));
        list.add(toggle(tr("shoverlay.option.main_menu_left_align_buttons"),
                () -> mainMenu.leftAlignButtons, value -> mainMenu.leftAlignButtons = value));
        list.add(toggle(tr("shoverlay.option.main_menu_hide_logo"),
                () -> mainMenu.hideLogo, value -> mainMenu.hideLogo = value));
        list.add(toggle(tr("shoverlay.option.main_menu_hide_splash"),
                () -> mainMenu.hideSplash, value -> mainMenu.hideSplash = value));
        list.add(toggle(tr("shoverlay.option.main_menu_hide_version"),
                () -> mainMenu.hideVersion, value -> mainMenu.hideVersion = value));
        list.add(toggle(tr("shoverlay.option.main_menu_hide_copyright"),
                () -> mainMenu.hideCopyright, value -> mainMenu.hideCopyright = value));
        list.add(toggle(tr("shoverlay.option.main_menu_hide_realms"),
                () -> mainMenu.hideRealms, value -> mainMenu.hideRealms = value));
        list.add(choice(tr("shoverlay.option.main_menu_block_background"),
                () -> Component.translatable((mainMenu.blockBackground == null
                        ? ShOverlayMainMenuBackground.RANDOM : mainMenu.blockBackground).translationKey()),
                () -> {
                    ShOverlayMainMenuBackground[] values = ShOverlayMainMenuBackground.values();
                    ShOverlayMainMenuBackground current = mainMenu.blockBackground;
                    int next = (current == null ? 0 : current.ordinal() + 1) % values.length;
                    mainMenu.blockBackground = values[next];
                }));
        list.add(divider());
        list.add(toggle(tr("shoverlay.option.hide_options_extra_buttons"),
                () -> tweaks.hideOptionsExtraButtons, value -> tweaks.hideOptionsExtraButtons = value));
        list.add(toggle(tr("shoverlay.option.skip_world_backup_prompt"),
                () -> tweaks.skipWorldBackupPrompt, value -> tweaks.skipWorldBackupPrompt = value));
        list.add(toggle(tr("shoverlay.option.hide_builtin_resource_packs"),
                () -> tweaks.hideBuiltInResourcePacks, value -> tweaks.hideBuiltInResourcePacks = value));
        list.add(toggle(tr("shoverlay.option.hide_incompatible_pack_highlight"),
                () -> tweaks.hideIncompatiblePackHighlight, value -> tweaks.hideIncompatiblePackHighlight = value));
        list.add(toggle(tr("shoverlay.option.remove_narrator"),
                () -> tweaks.removeNarrator, value -> tweaks.removeNarrator = value));
    }

    private void buildIntegrationRows(List<Row> list) {
        ShOverlayConfig.IrisShaders iris = this.config.irisShaders();
        list.add(staticRow(tr("shoverlay.integration.iris"),
                () -> IrisShadersCompat.version()
                        .<Component>map(Component::literal)
                        .orElseGet(() -> tr("shoverlay.integration.not_installed"))));
        list.add(toggle(tr("shoverlay.option.iris_auto_apply"),
                () -> iris.autoApply, value -> iris.autoApply = value));
        list.add(toggle(tr("shoverlay.option.iris_shaders_enabled"),
                () -> iris.shadersEnabled, value -> iris.shadersEnabled = value));
        list.add(choice(tr("shoverlay.option.iris_shader_pack"),
                () -> iris.shaderPack == null || iris.shaderPack.isBlank()
                        ? tr("shoverlay.option.shader_pack_unchanged")
                        : Component.literal(iris.shaderPack),
                () -> cycleShaderPack(iris)));
        list.add(choice(tr("shoverlay.option.iris_apply"),
                () -> tr("shoverlay.config.apply"),
                () -> applyIrisSettings(iris)));
        list.add(divider());
        list.add(toggle(tr("shoverlay.option.hide_hud_on_ok_zoomer"),
                () -> this.config.hideHudOnOkZoomer, value -> this.config.hideHudOnOkZoomer = value));
        list.add(toggle(tr("shoverlay.option.hide_hud_on_zoomify"),
                () -> this.config.hideHudOnZoomify, value -> this.config.hideHudOnZoomify = value));
        if (this.notice != null) {
            Component result = this.notice;
            list.add(staticRow(tr("shoverlay.config.result"), () -> result));
        }
    }

    private static void cycleShaderPack(ShOverlayConfig.IrisShaders iris) {
        List<String> options = new ArrayList<>();
        options.add("");
        options.addAll(IrisShadersCompat.shaderPacks());
        String current = iris.shaderPack == null ? "" : iris.shaderPack;
        int index = options.indexOf(current);
        iris.shaderPack = options.get((index + 1) % options.size());
    }

    private void applyIrisSettings(ShOverlayConfig.IrisShaders iris) {
        if (!IrisShadersCompat.isInstalled()) {
            this.notice = tr("shoverlay.integration.iris_not_installed");
            return;
        }
        IrisShadersCompat.ApplyResult result =
                IrisShadersCompat.applyNow(iris.shadersEnabled, iris.shaderPack);
        if (!result.written()) {
            this.notice = tr("shoverlay.integration.iris_failed");
        } else if (result.live()) {
            this.notice = tr("shoverlay.integration.iris_applied");
        } else {
            this.notice = tr("shoverlay.integration.iris_applied_restart");
        }
    }

    private void buildGraphicsRows(List<Row> list) {
        list.add(toggle(tr("shoverlay.option.night_vision"),
                () -> this.config.nightVision, value -> this.config.nightVision = value));
        list.add(staticRow(tr("shoverlay.graphics.currentPreset"),
                () -> ShOverlayGraphics.currentPreset(this.minecraft)
                        .<Component>map(preset -> Component.translatable(preset.translationKey()))
                        .orElseGet(() -> tr("shoverlay.graphics.custom"))));
        for (ShOverlayGraphicsPreset preset : ShOverlayGraphicsPreset.values()) {
            list.add(new Row(RowKind.CHOICE,
                    Component.translatable(preset.translationKey()),
                    () -> ShOverlayGraphics.currentPreset(this.minecraft)
                                    .map(current -> current == preset)
                                    .orElse(false)
                            ? tr("shoverlay.graphics.active")
                            : tr("shoverlay.graphics.apply"),
                    () -> {
                        if (this.minecraft != null) {
                            ShOverlayGraphics.apply(this.minecraft, preset);
                        }
                        rebuildRows();
                    }, null, null, null));
        }
        Component languageValue = Component.translatable(
                ShOverlayLanguage.Option.fromCode(
                        ShOverlayLanguageSwitcher.currentLanguageCode(this.minecraft)).translationKey());
        list.add(choice(tr("shoverlay.option.game_language"),
                () -> languageValue,
                () -> ShOverlayLanguageSwitcher.toggle(this.minecraft)));
    }

    private void buildAboutRows(List<Row> list) {
        list.add(staticRow(tr("shoverlay.about.versionLabel"), () -> Component.literal(modVersion())));
        list.add(staticRow(tr("shoverlay.about.authorLabel"), () -> Component.literal("shadowis47")));
        list.add(choice(tr("shoverlay.config.resetAll"),
                () -> tr("shoverlay.config.apply"),
                () -> this.config.resetToDefaults()));
    }

    private Row toggle(Component label, BooleanSupplier getter, Consumer<Boolean> setter) {
        return new Row(RowKind.TOGGLE, label,
                () -> onOff(getter.getAsBoolean()),
                () -> {
                    setter.accept(!getter.getAsBoolean());
                    this.config.save();
                    rebuildRows();
                }, null, null, getter);
    }

    private Row choice(Component label, Supplier<Component> value, Runnable apply) {
        return new Row(RowKind.CHOICE, label, value,
                () -> {
                    apply.run();
                    this.config.save();
                    rebuildRows();
                }, null, null, null);
    }

    private Row staticRow(Component label, Supplier<Component> value) {
        return new Row(RowKind.STATIC, label, value, null, null, null, null);
    }

    private Row divider() {
        return new Row(RowKind.DIVIDER, Component.empty(), null, null, null, null, null);
    }

    private Row colorChoice(String labelKey, Supplier<ShOverlayColor> getter, Consumer<ShOverlayColor> setter) {
        return choice(tr(labelKey),
                () -> {
                    ShOverlayColor current = getter.get();
                    return current == null ? ShOverlayColor.WHITE.displayName() : current.displayName();
                },
                () -> {
                    ShOverlayColor[] values = ShOverlayColor.values();
                    ShOverlayColor current = getter.get();
                    int next = (current == null ? 0 : current.ordinal() + 1) % values.length;
                    setter.accept(values[next]);
                });
    }

    private Row percentSlider(String labelKey, java.util.function.IntSupplier getter,
                              java.util.function.IntConsumer setter) {
        int min = ShOverlayConfig.MIN_SCALE_PERCENT;
        int range = ShOverlayConfig.MAX_SCALE_PERCENT - min;
        return new Row(RowKind.SLIDER, tr(labelKey),
                () -> Component.literal(ShOverlayLayout.snapScale(getter.getAsInt()) + "%"),
                null,
                () -> (getter.getAsInt() - min) / (double) range,
                fraction -> setter.accept(ShOverlayLayout.snapScale(min + (int) Math.round(fraction * range))),
                null);
    }

    private ShOverlayConfigLayout.Rect navRect(Section section) {
        return ShOverlayConfigLayout.navItemRect(
                section.ordinal(), Section.values().length, this.width, this.height);
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // Подложка рисуется в render(), без размытия и ванильного фона.
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        ShOverlayConfigLayout.Rect sidebar = ShOverlayConfigLayout.sidebarRect(this.width, this.height);
        ShOverlayConfigLayout.Rect content = ShOverlayConfigLayout.contentRect(this.width, this.height);
        ShOverlayConfigLayout.Rect bottomBar = ShOverlayConfigLayout.bottomBarRect(this.width, this.height);

        guiGraphics.fill(0, 0, this.width, this.height, BACKDROP_COLOR);
        guiGraphics.fill(sidebar.x(), sidebar.y(), sidebar.right(), sidebar.bottom(), SIDEBAR_COLOR);
        guiGraphics.fill(content.x(), content.y(), content.right(), content.bottom(), CONTENT_COLOR);
        guiGraphics.fill(bottomBar.x(), bottomBar.y(), bottomBar.right(), bottomBar.bottom(), BOTTOM_BAR_COLOR);
        guiGraphics.fill(bottomBar.x(), bottomBar.y(), bottomBar.right(), bottomBar.y() + 1, DIVIDER_COLOR);
        if (sidebar.right() > 0) {
            guiGraphics.fill(sidebar.right() - 1, 0, sidebar.right(), sidebar.bottom(), DIVIDER_COLOR);
        }

        renderSidebar(guiGraphics, mouseX, mouseY);
        renderContent(guiGraphics, mouseX, mouseY);
        renderBottomBar(guiGraphics, mouseX, mouseY);
    }

    private void renderSidebar(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        ShOverlayConfigLayout.Rect sidebar = ShOverlayConfigLayout.sidebarRect(this.width, this.height);
        guiGraphics.drawString(this.font, "ShOverlay", sidebar.x() + 12, 12, ACCENT_COLOR, false);
        guiGraphics.drawString(this.font, "v" + modVersion(), sidebar.x() + 12, 24, MUTED_COLOR, false);

        Section[] sections = Section.values();
        for (Section section : sections) {
            ShOverlayConfigLayout.Rect rect = navRect(section);
            if (rect.height() <= 0) {
                continue;
            }
            boolean active = section == this.activeSection;
            boolean hovered = rect.contains(mouseX, mouseY);
            if (active) {
                guiGraphics.fill(rect.x(), rect.y(), rect.right(), rect.bottom(), 0x333B82F6);
                guiGraphics.fill(rect.x(), rect.y(), rect.x() + 2, rect.bottom(), ACCENT_COLOR);
            } else if (hovered) {
                guiGraphics.fill(rect.x(), rect.y(), rect.right(), rect.bottom(), 0x1AFFFFFF);
            }
            String label = Component.translatable(section.translationKey).getString();
            String trimmed = this.font.plainSubstrByWidth(label, Math.max(0, rect.width() - 18));
            int textY = rect.y() + (rect.height() - this.font.lineHeight) / 2 + 1;
            guiGraphics.drawString(this.font, trimmed, rect.x() + 10, textY,
                    active ? TEXT_COLOR : MUTED_COLOR, false);
        }
    }

    private void renderContent(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        ShOverlayConfigLayout.Rect content = ShOverlayConfigLayout.contentRect(this.width, this.height);
        ShOverlayConfigLayout.Rect viewport = ShOverlayConfigLayout.rowsViewport(this.width, this.height);
        int headerX = content.x() + ShOverlayConfigLayout.CONTENT_MARGIN_X;
        guiGraphics.drawString(this.font, Component.translatable(this.activeSection.translationKey),
                headerX, 13, TEXT_COLOR, false);
        int dividerX = content.x() + ShOverlayConfigLayout.CONTENT_MARGIN_X;
        int dividerRight = content.right() - ShOverlayConfigLayout.CONTENT_MARGIN_X;
        int dividerY = ShOverlayConfigLayout.ROWS_TOP - 8;
        guiGraphics.fill(dividerX, dividerY, dividerRight, dividerY + 1, DIVIDER_COLOR);

        if (viewport.width() <= 0 || viewport.height() <= 0) {
            return;
        }
        guiGraphics.enableScissor(viewport.x(), viewport.y(), viewport.right(), viewport.bottom());
        for (int i = 0; i < this.rows.size(); i++) {
            ShOverlayConfigLayout.Rect rowRect = ShOverlayConfigLayout.rowRect(
                    i, this.scroll, this.width, this.height);
            if (rowRect.bottom() <= viewport.y() || rowRect.y() >= viewport.bottom()) {
                continue;
            }
            renderRow(guiGraphics, this.rows.get(i), rowRect, mouseX, mouseY);
        }
        guiGraphics.disableScissor();

        int rowCount = this.rows.size();
        int maxScroll = ShOverlayConfigLayout.maxScroll(rowCount, viewport.height());
        if (maxScroll > 0) {
            int scrollbarX = content.right() - 5;
            guiGraphics.fill(scrollbarX, viewport.y(), scrollbarX + 2, viewport.bottom(), 0x22FFFFFF);
            int contentHeight = ShOverlayConfigLayout.contentHeight(rowCount);
            int thumbHeight = Math.max(16, viewport.height() * viewport.height() / Math.max(1, contentHeight));
            thumbHeight = Math.min(viewport.height(), thumbHeight);
            int thumbY = viewport.y() + (int) Math.round(
                    (viewport.height() - thumbHeight) * (this.scroll / (double) maxScroll));
            guiGraphics.fill(scrollbarX, thumbY, scrollbarX + 2, thumbY + thumbHeight, 0x88FFFFFF);
        }
    }

    private void renderRow(GuiGraphics guiGraphics, Row row, ShOverlayConfigLayout.Rect rowRect,
                           int mouseX, int mouseY) {
        ShOverlayConfigLayout.Rect viewport = ShOverlayConfigLayout.rowsViewport(this.width, this.height);
        if (row.kind == RowKind.DIVIDER) {
            int dividerY = rowRect.y() + rowRect.height() / 2;
            guiGraphics.fill(rowRect.x(), dividerY, rowRect.right(), dividerY + 1, DIVIDER_COLOR);
            return;
        }
        boolean hovered = row.kind != RowKind.STATIC && row.kind != RowKind.DIVIDER
                && viewport.contains(mouseX, mouseY)
                && rowRect.contains(mouseX, mouseY);
        if (hovered) {
            guiGraphics.fill(rowRect.x(), rowRect.y(), rowRect.right(), rowRect.bottom(), ROW_HOVER_COLOR);
        }
        guiGraphics.fill(rowRect.x(), rowRect.bottom(), rowRect.right(), rowRect.bottom() + 1, ROW_DIVIDER_COLOR);

        ShOverlayConfigLayout.Rect control = ShOverlayConfigLayout.controlRect(rowRect);
        int labelMaxWidth = Math.max(0, ShOverlayConfigLayout.labelWidth(rowRect, control) - 6);
        Component label = row.label;
        String labelText = this.font.plainSubstrByWidth(label.getString(), labelMaxWidth);
        int textY = rowRect.y() + (rowRect.height() - this.font.lineHeight) / 2 + 1;
        guiGraphics.drawString(this.font, labelText, rowRect.x() + ShOverlayConfigLayout.ROW_CONTROL_INSET,
                textY, TEXT_COLOR, false);

        Component value = row.value == null ? Component.empty() : row.value.get();
        if (value == null) {
            value = Component.empty();
        }
        if (row.kind == RowKind.STATIC) {
            int valueRight = rowRect.right() - ShOverlayConfigLayout.ROW_CONTROL_INSET;
            int valueLeftLimit = rowRect.x() + ShOverlayConfigLayout.ROW_CONTROL_INSET
                    + this.font.width(labelText) + 6;
            String valueText = this.font.plainSubstrByWidth(
                    value.getString(), Math.max(0, valueRight - valueLeftLimit));
            if (!valueText.isEmpty()) {
                int valueX = Math.max(valueLeftLimit, valueRight - this.font.width(valueText));
                guiGraphics.drawString(this.font, valueText, valueX, textY, MUTED_COLOR, false);
            }
            return;
        }

        if (row.kind == RowKind.SLIDER) {
            double fraction = row.slider == null ? 0.0 : row.slider.getAsDouble();
            if (!Double.isFinite(fraction)) {
                fraction = 0.0;
            }
            fraction = Math.max(0.0, Math.min(1.0, fraction));
            guiGraphics.fill(control.x(), control.y(), control.right(), control.bottom(), 0x22FFFFFF);
            guiGraphics.renderOutline(control.x(), control.y(), control.width(), control.height(), CONTROL_BORDER_COLOR);
            int valueColor = hovered ? TEXT_COLOR : 0xFFD5DCE5;
            guiGraphics.drawCenteredString(this.font, value,
                    control.x() + control.width() / 2, control.y() + 2, valueColor);
            int trackLeft = control.x() + 4;
            int trackRight = control.right() - 4;
            int trackY = control.bottom() - 4;
            guiGraphics.fill(trackLeft, trackY, trackRight, trackY + 2, SLIDER_TRACK_COLOR);
            int fillRight = trackLeft + (int) Math.round((trackRight - trackLeft) * fraction);
            guiGraphics.fill(trackLeft, trackY, fillRight, trackY + 2, SLIDER_FILL_COLOR);
            int knobX = trackLeft + (int) Math.round((trackRight - trackLeft - 3) * fraction);
            guiGraphics.fill(knobX, trackY - 2, knobX + 3, trackY + 4, 0xFFFFFFFF);
            return;
        }

        boolean active = hovered;
        guiGraphics.fill(control.x(), control.y(), control.right(), control.bottom(),
                active ? CONTROL_HOVER_COLOR : CONTROL_BG_COLOR);
        guiGraphics.renderOutline(control.x(), control.y(), control.width(), control.height(),
                active ? CONTROL_ACTIVE_BORDER : CONTROL_BORDER_COLOR);
        int valueColor = TEXT_COLOR;
        if (row.kind == RowKind.TOGGLE) {
            boolean on = row.isOn != null && row.isOn.getAsBoolean();
            valueColor = on ? ON_COLOR : MUTED_COLOR;
        }
        guiGraphics.drawCenteredString(this.font, value,
                control.x() + control.width() / 2, control.y() + (control.height() - this.font.lineHeight) / 2 + 1,
                valueColor);
    }

    private void renderBottomBar(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        Component editLabel = tr("shoverlay.config.editHud");
        Component doneLabel = tr("gui.done");
        ShOverlayConfigLayout.BottomButtons buttons = ShOverlayConfigLayout.bottomButtons(
                this.width, this.height,
                this.font.width(editLabel), this.font.width(doneLabel));
        renderBottomButton(guiGraphics, buttons.editHud(), editLabel, mouseX, mouseY);
        renderBottomButton(guiGraphics, buttons.done(), doneLabel, mouseX, mouseY);
    }

    private void renderBottomButton(GuiGraphics guiGraphics, ShOverlayConfigLayout.Rect rect,
                                    Component label, int mouseX, int mouseY) {
        boolean hovered = rect.contains(mouseX, mouseY);
        guiGraphics.fill(rect.x(), rect.y(), rect.right(), rect.bottom(),
                hovered ? CONTROL_HOVER_COLOR : CONTROL_BG_COLOR);
        guiGraphics.renderOutline(rect.x(), rect.y(), rect.width(), rect.height(),
                hovered ? CONTROL_ACTIVE_BORDER : CONTROL_BORDER_COLOR);
        String text = this.font.plainSubstrByWidth(label.getString(), Math.max(0, rect.width() - 8));
        int textY = rect.y() + (rect.height() - this.font.lineHeight) / 2 + 1;
        guiGraphics.drawCenteredString(this.font, text, rect.x() + rect.width() / 2, textY, TEXT_COLOR);
    }

    private int rowIndexAt(double mouseX, double mouseY) {
        ShOverlayConfigLayout.Rect viewport = ShOverlayConfigLayout.rowsViewport(this.width, this.height);
        if (!viewport.contains(mouseX, mouseY)) {
            return -1;
        }
        for (int i = 0; i < this.rows.size(); i++) {
            ShOverlayConfigLayout.Rect rowRect = ShOverlayConfigLayout.rowRect(
                    i, this.scroll, this.width, this.height);
            if (rowRect.contains(mouseX, mouseY)) {
                return i;
            }
        }
        return -1;
    }

    private void updateSlider(int index, double mouseX) {
        if (index < 0 || index >= this.rows.size()) {
            return;
        }
        Row row = this.rows.get(index);
        if (row.kind != RowKind.SLIDER || row.sliderSetter == null) {
            return;
        }
        ShOverlayConfigLayout.Rect rowRect = ShOverlayConfigLayout.rowRect(
                index, this.scroll, this.width, this.height);
        ShOverlayConfigLayout.Rect control = ShOverlayConfigLayout.controlRect(rowRect);
        int trackLeft = control.x() + 4;
        int trackRight = control.right() - 4;
        double fraction = trackRight <= trackLeft
                ? 0.0
                : (mouseX - trackLeft) / (double) (trackRight - trackLeft);
        fraction = Math.max(0.0, Math.min(1.0, fraction));
        row.sliderSetter.accept(fraction);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) {
            return super.mouseClicked(event, doubleClick);
        }
        for (Section section : Section.values()) {
            if (navRect(section).contains(event.x(), event.y())) {
                if (section != this.activeSection) {
                    this.activeSection = section;
                    this.scroll = 0;
                    this.draggingSliderIndex = -1;
                    this.notice = null;
                    this.referenceNotice = null;
                    rebuildRows();
                }
                return true;
            }
        }

        Component editLabel = tr("shoverlay.config.editHud");
        Component doneLabel = tr("gui.done");
        ShOverlayConfigLayout.BottomButtons buttons = ShOverlayConfigLayout.bottomButtons(
                this.width, this.height,
                this.font.width(editLabel), this.font.width(doneLabel));
        if (buttons.editHud().contains(event.x(), event.y())) {
            this.config.save();
            if (this.minecraft != null) {
                this.minecraft.setScreen(new ShOverlayHudEditorScreen(this));
            }
            return true;
        }
        if (buttons.done().contains(event.x(), event.y())) {
            this.onClose();
            return true;
        }

        int index = rowIndexAt(event.x(), event.y());
        if (index >= 0) {
            Row row = this.rows.get(index);
            if (row.kind == RowKind.SLIDER) {
                ShOverlayConfigLayout.Rect rowRect = ShOverlayConfigLayout.rowRect(
                        index, this.scroll, this.width, this.height);
                if (ShOverlayConfigLayout.controlRect(rowRect).contains(event.x(), event.y())) {
                    updateSlider(index, event.x());
                    this.draggingSliderIndex = index;
                    return true;
                }
                return super.mouseClicked(event, doubleClick);
            }
            if (row.kind == RowKind.TOGGLE || row.kind == RowKind.CHOICE) {
                if (row.action != null) {
                    row.action.run();
                }
            }
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (this.draggingSliderIndex >= 0) {
            updateSlider(this.draggingSliderIndex, event.x());
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (this.draggingSliderIndex >= 0 && event.button() == 0) {
            this.draggingSliderIndex = -1;
            this.config.clamp();
            this.config.save();
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        ShOverlayConfigLayout.Rect viewport = ShOverlayConfigLayout.rowsViewport(this.width, this.height);
        if (viewport.contains(mouseX, mouseY)) {
            int delta = (int) Math.round(scrollY * ShOverlayConfigLayout.rowPitch());
            this.scroll = ShOverlayConfigLayout.clampScroll(
                    this.scroll - delta, this.rows.size(), viewport.height());
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void onFilesDrop(List<Path> files) {
        if (files == null || files.isEmpty()) {
            return;
        }
        String source = ShOverlayReference.firstSupportedFile(files);
        this.activeSection = Section.REFERENCE;
        this.scroll = 0;
        if (source.isEmpty()) {
            boolean webp = false;
            for (Path file : files) {
                if (file != null && ShOverlayReference.hasWebpExtension(file.toString())) {
                    webp = true;
                    break;
                }
            }
            this.referenceNotice = tr(webp
                    ? "shoverlay.reference.error.webp"
                    : "shoverlay.reference.error.unsupported");
            rebuildRows();
            return;
        }
        ShOverlayConfig.ReferenceOverlay reference = this.config.referenceOverlay();
        String normalized = ShOverlayReference.normalizeSource(source);
        this.activeSection = ShOverlayReference.classify(normalized) == ShOverlayReference.SourceKind.LOCAL_VIDEO
                ? Section.EXPERIMENTAL
                : Section.REFERENCE;
        if (!normalized.equals(ShOverlayReference.normalizeSource(reference.source))) {
            reference.videoPositionMs = 0L;
            reference.videoPaused = false;
        }
        reference.source = normalized;
        reference.enabled = true;
        this.referenceNotice = null;
        ShOverlayReferenceManager.sync(reference);
        this.config.clamp();
        this.config.save();
        rebuildRows();
    }

    @Override
    public void onClose() {
        this.draggingSliderIndex = -1;
        this.config.save();
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }
}
