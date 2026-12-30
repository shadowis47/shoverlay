package com.shadowis.shoverlay;

import com.shadowis.shoverlay.compat.OptimizationStackCompat;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

/**
 * Экран настроек ShOverlay (открывается через Mod Menu или кнопкой «Настройки ShOverlay»
 * на экране настроек Sodium).
 * Слева — вкладки: «FPS», «Счётчики», «Подсказки», «Графика» и «О моде».
 * Справа — превью FPS и счётчиков предметов (перетаскиваются мышью) и настройки внизу,
 * на вкладке «Подсказки» — пример строки прочности в описании предмета и её переключатель,
 * на вкладке «Графика» — текущие значения Minecraft, переключатель языка RU / EN
 * и кнопки пяти пресетов графики от минимума до максимума.
 */
public class ShOverlayConfigScreen extends Screen {
    private static final int PREVIEW_FPS = 120;
    private static final int CONTROL_HEIGHT = 20;
    private static final int ROW_GAP = 6;
    private static final int COLUMN_GAP = 8;
    private static final int SIDEBAR_X = 10;
    private static final int SIDEBAR_WIDTH = 110;
    private static final int TAB_GAP = 4;
    private static final int TAB_TOP = 32;
    private static final int HINT_GAP = 12;
    private static final int HOVER_PADDING_X = 4;
    private static final int HOVER_PADDING_Y = 2;

    private static final int TITLE_COLOR = 0xFF7DD3FC;
    private static final int TEXT_COLOR = 0xFFFFFFFF;
    private static final int MUTED_COLOR = 0xFFA0A0A0;
    private static final int TAB_ACTIVE_BG = 0xCC2B4A5E;
    private static final int TAB_INACTIVE_BG = 0x66000000;
    private static final int TAB_ACTIVE_BORDER = 0xFF7DD3FC;
    private static final int TAB_INACTIVE_BORDER = 0x33FFFFFF;
    private static final int TAB_HOVER_BORDER = 0x99FFFFFF;

    private static final int DIM_ALPHA = 0x66000000;

    private enum Tab {
        FPS("shoverlay.tab.fps"),
        COUNTERS("shoverlay.tab.counters"),
        TOOLTIPS("shoverlay.tab.tooltips"),
        GRAPHICS("shoverlay.tab.graphics"),
        ABOUT("shoverlay.tab.about");

        final String translationKey;

        Tab(String translationKey) {
            this.translationKey = translationKey;
        }
    }

    private final Screen parent;
    private final ShOverlayConfig config;

    private Tab activeTab = Tab.FPS;

    private boolean draggingFps;
    private ShOverlayItemCounter draggingCounter;
    private double grabOffsetX; // mouseX - центр индикатора в момент захвата
    private double grabOffsetY; // mouseY - верх индикатора в момент захвата

    public ShOverlayConfigScreen(Screen parent) {
        super(Component.translatable("shoverlay.config.title"));
        this.parent = parent;
        this.config = ShOverlayConfig.get();
    }

    private static String modVersion() {
        return FabricLoader.getInstance()
                .getModContainer(ShOverlay.MOD_ID)
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
    }

    private int sidebarRight() {
        return SIDEBAR_X + SIDEBAR_WIDTH;
    }

    private int mainLeft() {
        return sidebarRight() + 14;
    }

    private int mainRight() {
        return this.width - 10;
    }

    private int columnWidth() {
        return (mainRight() - mainLeft() - COLUMN_GAP) / 2;
    }

    private int rightColumnX() {
        return mainLeft() + columnWidth() + COLUMN_GAP;
    }

    private int tabY(Tab tab) {
        return TAB_TOP + tab.ordinal() * (CONTROL_HEIGHT + TAB_GAP);
    }

    private boolean isPreviewDragging() {
        return this.draggingFps || this.draggingCounter != null;
    }

    private boolean showHudPreview() {
        return this.activeTab == Tab.FPS || this.activeTab == Tab.COUNTERS;
    }

    private ShOverlayConfig.ItemCounters counters() {
        return this.config.counters();
    }

    @Override
    protected void init() {
        // Кнопка «Готово» внизу боковой панели — видна на всех вкладках
        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> this.onClose())
                .bounds(SIDEBAR_X, this.height - 28, SIDEBAR_WIDTH, CONTROL_HEIGHT).build());

        if (this.activeTab == Tab.ABOUT) {
            return;
        }

        // Кнопка «Сбросить» над «Готово»
        this.addRenderableWidget(Button.builder(Component.translatable("shoverlay.config.reset"), button -> {
            this.config.resetToDefaults();
            this.config.save();
            this.draggingFps = false;
            this.draggingCounter = null;
            this.rebuildWidgets();
        }).bounds(SIDEBAR_X, this.height - 28 - CONTROL_HEIGHT - 5, SIDEBAR_WIDTH, CONTROL_HEIGHT).build());

        if (this.activeTab == Tab.FPS) {
            initFpsControls();
        } else if (this.activeTab == Tab.COUNTERS) {
            initCounterControls();
        } else if (this.activeTab == Tab.TOOLTIPS) {
            initTooltipControls();
        } else if (this.activeTab == Tab.GRAPHICS) {
            initGraphicsControls();
        }
    }

    private void initFpsControls() {
        int left = mainLeft();
        int right = rightColumnX();
        int colW = columnWidth();
        int fullWidth = mainRight() - left;
        int row2 = this.height - 28 - CONTROL_HEIGHT;
        int row1 = row2 - CONTROL_HEIGHT - ROW_GAP;
        int row0 = row1 - CONTROL_HEIGHT - ROW_GAP;
        int autoHideRow = row0 - CONTROL_HEIGHT - ROW_GAP;

        // Верхняя строка: авто-скрытие FPS при оверлее ZakoOpt (F6)
        this.addRenderableWidget(Button.builder(
                toggleLabel("shoverlay.config.autoHideFpsOnZakoOpt", this.config.autoHideFpsOnZakoOpt), button -> {
                    this.config.autoHideFpsOnZakoOpt = !this.config.autoHideFpsOnZakoOpt;
                    button.setMessage(toggleLabel("shoverlay.config.autoHideFpsOnZakoOpt", this.config.autoHideFpsOnZakoOpt));
                    this.config.save();
                }).bounds(left, autoHideRow, fullWidth, CONTROL_HEIGHT).build());

        // Строка 0: показывать FPS | цвет
        this.addRenderableWidget(Button.builder(toggleLabel("shoverlay.config.enabled", this.config.enabled), button -> {
            this.config.enabled = !this.config.enabled;
            button.setMessage(toggleLabel("shoverlay.config.enabled", this.config.enabled));
            this.config.save();
        }).bounds(left, row0, colW, CONTROL_HEIGHT).build());

        this.addRenderableWidget(CycleButton.<ShOverlayColor>builder(ShOverlayColor::displayName, this.config.color)
                .withValues(ShOverlayColor.values())
                .create(right, row0, colW, CONTROL_HEIGHT, Component.translatable("shoverlay.config.color"),
                        (button, value) -> {
                            this.config.color = value;
                            this.config.save();
                        }));

        // Строка 1: размер | тень
        this.addRenderableWidget(CycleButton.<Integer>builder(value -> Component.literal(value + "%"), this.config.scalePercent)
                .withValues(ShOverlayConfig.scaleOptions())
                .create(left, row1, colW, CONTROL_HEIGHT, Component.translatable("shoverlay.config.scale"),
                        (button, value) -> {
                            this.config.scalePercent = value;
                            this.config.save();
                        }));

        this.addRenderableWidget(Button.builder(toggleLabel("shoverlay.config.shadow", this.config.shadow), button -> {
            this.config.shadow = !this.config.shadow;
            button.setMessage(toggleLabel("shoverlay.config.shadow", this.config.shadow));
            this.config.save();
        }).bounds(right, row1, colW, CONTROL_HEIGHT).build());

        // Строка 2: подпись | фон
        this.addRenderableWidget(Button.builder(toggleLabel("shoverlay.config.showLabel", this.config.showLabel), button -> {
            this.config.showLabel = !this.config.showLabel;
            button.setMessage(toggleLabel("shoverlay.config.showLabel", this.config.showLabel));
            this.config.save();
        }).bounds(left, row2, colW, CONTROL_HEIGHT).build());

        this.addRenderableWidget(Button.builder(toggleLabel("shoverlay.config.background", this.config.background), button -> {
            this.config.background = !this.config.background;
            button.setMessage(toggleLabel("shoverlay.config.background", this.config.background));
            this.config.save();
        }).bounds(right, row2, colW, CONTROL_HEIGHT).build());
    }

    private void initCounterControls() {
        ShOverlayConfig.ItemCounters style = counters();
        int left = mainLeft();
        int right = rightColumnX();
        int fullWidth = mainRight() - left;
        int colW = columnWidth();
        int bottomRow = this.height - 28 - CONTROL_HEIGHT;
        int styleRow = bottomRow - CONTROL_HEIGHT - ROW_GAP;
        int firstToggleRow = styleRow - 4 * (CONTROL_HEIGHT + ROW_GAP);

        // 4 строки: включение каждого счётчика (на всю ширину)
        ShOverlayItemCounter[] counters = ShOverlayItemCounter.values();
        for (int i = 0; i < counters.length; i++) {
            ShOverlayItemCounter counter = counters[i];
            int y = firstToggleRow + i * (CONTROL_HEIGHT + ROW_GAP);
            this.addRenderableWidget(Button.builder(
                    toggleLabel(counter.translationKey, this.config.isCounterEnabled(counter)), button -> {
                        boolean value = !this.config.isCounterEnabled(counter);
                        this.config.setCounterEnabled(counter, value);
                        button.setMessage(toggleLabel(counter.translationKey, value));
                        this.config.save();
                    }).bounds(left, y, fullWidth, CONTROL_HEIGHT).build());
        }

        // Строка стиля: цвет | размер
        this.addRenderableWidget(CycleButton.<ShOverlayColor>builder(ShOverlayColor::displayName, style.color)
                .withValues(ShOverlayColor.values())
                .create(left, styleRow, colW, CONTROL_HEIGHT, Component.translatable("shoverlay.config.counterColor"),
                        (button, value) -> {
                            style.color = value;
                            this.config.save();
                        }));

        this.addRenderableWidget(CycleButton.<Integer>builder(value -> Component.literal(value + "%"), style.scalePercent)
                .withValues(ShOverlayConfig.scaleOptions())
                .create(right, styleRow, colW, CONTROL_HEIGHT, Component.translatable("shoverlay.config.counterScale"),
                        (button, value) -> {
                            style.scalePercent = value;
                            this.config.save();
                        }));

        // Нижняя строка стиля: тень | фон
        this.addRenderableWidget(Button.builder(toggleLabel("shoverlay.config.counterShadow", style.shadow), button -> {
            style.shadow = !style.shadow;
            button.setMessage(toggleLabel("shoverlay.config.counterShadow", style.shadow));
            this.config.save();
        }).bounds(left, bottomRow, colW, CONTROL_HEIGHT).build());

        this.addRenderableWidget(Button.builder(toggleLabel("shoverlay.config.counterBackground", style.background), button -> {
            style.background = !style.background;
            button.setMessage(toggleLabel("shoverlay.config.counterBackground", style.background));
            this.config.save();
        }).bounds(right, bottomRow, colW, CONTROL_HEIGHT).build());
    }

    private void initTooltipControls() {
        int left = mainLeft();
        int fullWidth = mainRight() - left;
        int bottomRow = this.height - 28 - CONTROL_HEIGHT;
        this.addRenderableWidget(Button.builder(
                toggleLabel("shoverlay.config.durabilityTooltip", this.config.durabilityTooltip), button -> {
                    this.config.durabilityTooltip = !this.config.durabilityTooltip;
                    button.setMessage(toggleLabel("shoverlay.config.durabilityTooltip", this.config.durabilityTooltip));
                    this.config.save();
                }).bounds(left, bottomRow, fullWidth, CONTROL_HEIGHT).build());
    }

    private void initGraphicsControls() {
        int left = mainLeft();
        int fullWidth = mainRight() - left;

        // Быстрый переключатель языка игры RU / EN штатным механизмом Minecraft
        this.addRenderableWidget(Button.builder(languageSwitchLabel(), button -> {
            ShOverlayLanguageSwitcher.toggle(this.minecraft);
            this.rebuildWidgets();
        }).bounds(left, graphicsLanguageY(), fullWidth, CONTROL_HEIGHT).build());

        int columns = graphicsPresetColumns();
        int gap = graphicsRowGap();
        int colW = (fullWidth - gap * (columns - 1)) / columns;
        int buttonsY = graphicsButtonsY();
        ShOverlayGraphicsPreset[] presets = ShOverlayGraphicsPreset.values();
        for (int i = 0; i < presets.length; i++) {
            ShOverlayGraphicsPreset preset = presets[i];
            int row = i / columns;
            int col = i % columns;
            int countInRow = Math.min(columns, presets.length - row * columns);
            int rowWidth = countInRow * colW + gap * (countInRow - 1);
            int rowStartX = left + (fullWidth - rowWidth) / 2;
            int x = rowStartX + col * (colW + gap);
            int y = buttonsY + row * (CONTROL_HEIGHT + gap);
            this.addRenderableWidget(Button.builder(
                    Component.translatable(preset.translationKey()), button -> {
                        ShOverlayGraphics.apply(this.minecraft, preset);
                    }).bounds(x, y, colW, CONTROL_HEIGHT).build());
        }
    }

    private boolean compactGraphicsLayout() {
        return this.height < 200;
    }

    private int graphicsTitleY() {
        return compactGraphicsLayout() ? 8 : 16;
    }

    private int graphicsInfoLineY(int index) {
        return compactGraphicsLayout() ? 18 + index * 10 : 32 + index * 12;
    }

    private int graphicsCloudsNoteY() {
        return compactGraphicsLayout() ? 58 : 82;
    }

    private int graphicsLanguageY() {
        return compactGraphicsLayout() ? 68 : 94;
    }

    private int graphicsButtonsY() {
        return Math.max(graphicsLanguageY() + CONTROL_HEIGHT + 4, this.height / 2 - 44);
    }

    private static int graphicsPresetColumns() {
        return 3;
    }

    private static int graphicsRowGap() {
        return 4;
    }

    private int graphicsPresetRows() {
        int columns = graphicsPresetColumns();
        return (ShOverlayGraphicsPreset.values().length + columns - 1) / columns;
    }

    private int graphicsDescriptionY() {
        return graphicsButtonsY()
                + graphicsPresetRows() * (CONTROL_HEIGHT + graphicsRowGap()) + 4;
    }

    private Component languageSwitchLabel() {
        ShOverlayLanguage.Option current = ShOverlayLanguage.Option.fromCode(
                ShOverlayLanguageSwitcher.currentLanguageCode(this.minecraft));
        return Component.translatable("shoverlay.graphics.language",
                Component.translatable(current.translationKey()));
    }

    private static Component onOff(boolean value) {
        return Component.translatable(value ? "shoverlay.config.on" : "shoverlay.config.off");
    }

    private static Component toggleLabel(String key, boolean value) {
        return Component.translatable(key, onOff(value));
    }

    private boolean isOverTab(double mouseX, double mouseY, Tab tab) {
        int y = tabY(tab);
        return mouseX >= SIDEBAR_X && mouseX < sidebarRight()
                && mouseY >= y && mouseY < y + CONTROL_HEIGHT;
    }

    private void selectTab(Tab tab) {
        if (tab == this.activeTab) {
            return;
        }
        this.activeTab = tab;
        this.draggingFps = false;
        this.draggingCounter = null;
        this.rebuildWidgets();
    }

    private String previewText() {
        return this.config.formatText(PREVIEW_FPS);
    }

    private String counterPreviewText(ShOverlayItemCounter counter) {
        return Integer.toString(counter.previewCount);
    }

    /** {x, y, ширина, высота, отступ рамки X, отступ рамки Y} превью FPS в координатах экрана. */
    private int[] fpsMetrics() {
        String text = previewText();
        float scale = this.config.scale();
        int textWidth = ShOverlay.scaledWidth(this.font, text, scale);
        int textHeight = ShOverlay.scaledHeight(this.font, scale);
        int x = this.config.textX(this.width, textWidth);
        int y = this.config.textY(this.height, textHeight);
        int bgPadX = this.config.background ? ShOverlay.paddingX(scale) : 0;
        int bgPadY = this.config.background ? ShOverlay.paddingY(scale) : 0;
        return new int[]{x, y, textWidth, textHeight, HOVER_PADDING_X + bgPadX, HOVER_PADDING_Y + bgPadY};
    }

    /** {x, y, ширина, высота, отступ рамки X, отступ рамки Y} превью счётчика предметов. */
    private int[] counterMetrics(ShOverlayItemCounter counter) {
        ShOverlayConfig.ItemCounters style = counters();
        String text = counterPreviewText(counter);
        float scale = style.scale();
        int width = ShOverlay.itemScaledWidth(this.font, text, scale);
        int height = ShOverlay.itemScaledHeight(this.font, scale);
        int x = this.config.counterX(counter, this.width, width);
        int y = this.config.counterY(counter, this.height, height);
        int bgPadX = style.background ? ShOverlay.paddingX(scale) : 0;
        int bgPadY = style.background ? ShOverlay.paddingY(scale) : 0;
        return new int[]{x, y, width, height, HOVER_PADDING_X + bgPadX, HOVER_PADDING_Y + bgPadY};
    }

    private boolean isOverPreview(double mouseX, double mouseY, int[] m) {
        return mouseX >= m[0] - m[4] && mouseX <= m[0] + m[2] + m[4]
                && mouseY >= m[1] - m[5] && mouseY <= m[1] + m[3] + m[5];
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        renderSidebar(guiGraphics, mouseX, mouseY);

        if (showHudPreview()) {
            renderHudPreview(guiGraphics, mouseX, mouseY);
        } else if (this.activeTab == Tab.ABOUT) {
            renderAboutTab(guiGraphics);
        } else if (this.activeTab == Tab.GRAPHICS) {
            renderGraphicsTab(guiGraphics);
        } else {
            renderTooltipsTab(guiGraphics);
        }
    }

    private void renderSidebar(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int centerX = SIDEBAR_X + SIDEBAR_WIDTH / 2;

        // Заголовок и разделитель
        guiGraphics.drawCenteredString(this.font, Component.literal("ShOverlay"), centerX, 12, TITLE_COLOR);
        int dividerX = sidebarRight() + 6;
        guiGraphics.fill(dividerX, 10, dividerX + 1, this.height - 10, 0x33FFFFFF);

        // Вкладки
        for (Tab tab : Tab.values()) {
            int y = tabY(tab);
            boolean active = tab == this.activeTab;
            boolean hovered = isOverTab(mouseX, mouseY, tab);

            guiGraphics.fill(SIDEBAR_X, y, sidebarRight(), y + CONTROL_HEIGHT,
                    active ? TAB_ACTIVE_BG : TAB_INACTIVE_BG);
            int border = active ? TAB_ACTIVE_BORDER : (hovered ? TAB_HOVER_BORDER : TAB_INACTIVE_BORDER);
            guiGraphics.renderOutline(SIDEBAR_X, y, SIDEBAR_WIDTH, CONTROL_HEIGHT, border);

            Component label = Component.translatable(tab.translationKey);
            int textColor = active ? TEXT_COLOR : MUTED_COLOR;
            guiGraphics.drawCenteredString(this.font, label, centerX,
                    y + (CONTROL_HEIGHT - this.font.lineHeight) / 2 + 1, textColor);
        }

        // Подсказка про перетаскивание — только на вкладках с превью
        if (showHudPreview()) {
            Tab lastTab = Tab.values()[Tab.values().length - 1];
            int hintY = tabY(lastTab) + CONTROL_HEIGHT + HINT_GAP;
            List<FormattedCharSequence> lines = this.font.split(
                    Component.translatable("shoverlay.config.hint"), SIDEBAR_WIDTH);
            for (FormattedCharSequence line : lines) {
                guiGraphics.drawCenteredString(this.font, line, centerX, hintY, MUTED_COLOR);
                hintY += this.font.lineHeight + 2;
            }
        }
    }

    private void renderHudPreview(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        // Превью FPS
        int[] fm = fpsMetrics();
        if (this.draggingFps || isOverPreview(mouseX, mouseY, fm)) {
            drawPreviewOutline(guiGraphics, fm, this.draggingFps);
        }
        int fpsColor = this.config.color.argb;
        if (!this.config.enabled) {
            // При выключенном счётчике показываем полупрозрачное превью
            fpsColor = (fpsColor & 0x00FFFFFF) | DIM_ALPHA;
        }
        ShOverlay.drawCounter(guiGraphics, this.font, previewText(), this.config, fm[0], fm[1], fpsColor);

        // Превью счётчиков предметов (всегда видны, выключенные — полупрозрачное число)
        ShOverlayConfig.ItemCounters style = counters();
        for (ShOverlayItemCounter counter : ShOverlayItemCounter.values()) {
            int[] m = counterMetrics(counter);
            boolean activeDrag = this.draggingCounter == counter;
            if (activeDrag || isOverPreview(mouseX, mouseY, m)) {
                drawPreviewOutline(guiGraphics, m, activeDrag);
            }
            int color = style.color.argb;
            if (!this.config.isCounterEnabled(counter)) {
                color = (color & 0x00FFFFFF) | DIM_ALPHA;
            }
            ShOverlay.drawItemCounter(guiGraphics, this.font, counter.iconStack(), counterPreviewText(counter),
                    style, m[0], m[1], color);
        }
    }

    private void drawPreviewOutline(GuiGraphics guiGraphics, int[] m, boolean dragging) {
        int outline = dragging ? 0xCCFFFFFF : 0x88FFFFFF;
        guiGraphics.renderOutline(m[0] - m[4], m[1] - m[5],
                m[2] + m[4] * 2, m[3] + m[5] * 2, outline);
    }

    private void renderAboutTab(GuiGraphics guiGraphics) {
        int centerX = (mainLeft() + mainRight()) / 2;
        int top = 16;

        guiGraphics.drawCenteredString(this.font, Component.literal("ShOverlay"), centerX, top, TITLE_COLOR);
        guiGraphics.drawCenteredString(this.font, Component.translatable("shoverlay.config.credit"),
                centerX, top + 14, MUTED_COLOR);
        guiGraphics.drawCenteredString(this.font, Component.translatable("shoverlay.config.version", modVersion()),
                centerX, top + 28, TEXT_COLOR);

        int maxWidth = Math.max(80, mainRight() - mainLeft() - 16);
        List<FormattedCharSequence> lines = this.font.split(
                Component.translatable("shoverlay.about.description"), maxWidth);
        int y = top + 42;
        for (FormattedCharSequence line : lines) {
            guiGraphics.drawCenteredString(this.font, line, centerX, y, MUTED_COLOR);
            y += this.font.lineHeight + 1;
        }

        y += 4;
        guiGraphics.drawCenteredString(this.font, Component.translatable("shoverlay.about.integrations"),
                centerX, y, TITLE_COLOR);
        y += this.font.lineHeight + 3;
        for (OptimizationStackCompat.Integration integration : OptimizationStackCompat.INTEGRATIONS) {
            renderIntegrationStatus(guiGraphics, centerX, y, integration.displayName(), integration.modId());
            y += this.font.lineHeight + 1;
        }
    }

    private void renderIntegrationStatus(GuiGraphics guiGraphics, int centerX, int y, String name, String modId) {
        String version = OptimizationStackCompat.version(modId).orElse(null);
        if (version != null) {
            guiGraphics.drawCenteredString(this.font,
                    Component.translatable("shoverlay.about.integration.installed", name, version),
                    centerX, y, TEXT_COLOR);
        } else {
            guiGraphics.drawCenteredString(this.font,
                    Component.translatable("shoverlay.about.integration.missing", name),
                    centerX, y, MUTED_COLOR);
        }
    }

    private void renderGraphicsTab(GuiGraphics guiGraphics) {
        if (this.minecraft == null) {
            return;
        }
        Options options = this.minecraft.options;
        int left = mainLeft();
        int right = mainRight();
        int centerX = (left + right) / 2;

        guiGraphics.drawCenteredString(this.font, Component.translatable("shoverlay.graphics.current.title"),
                centerX, graphicsTitleY(), TITLE_COLOR);

        Component graphicsName = Component.translatable(options.graphicsPreset().get().getKey());
        Component cloudsName = options.cloudStatus().get().caption();
        Component framerate = options.framerateLimit().get() >= 260
                ? Component.translatable("shoverlay.graphics.unlimited", options.framerateLimit().get())
                : Component.literal(Integer.toString(options.framerateLimit().get()));
        int biomeBlendSize = options.biomeBlendRadius().get() * 2 + 1;

        guiGraphics.drawCenteredString(this.font, Component.translatable(
                "shoverlay.graphics.current.distances",
                options.renderDistance().get(), options.simulationDistance().get()),
                centerX, graphicsInfoLineY(0), TEXT_COLOR);
        guiGraphics.drawCenteredString(this.font, Component.translatable(
                "shoverlay.graphics.current.graphics", graphicsName, cloudsName),
                centerX, graphicsInfoLineY(1), TEXT_COLOR);
        guiGraphics.drawCenteredString(this.font, Component.translatable(
                "shoverlay.graphics.current.performance",
                onOff(options.enableVsync().get()), framerate, options.mipmapLevels().get()),
                centerX, graphicsInfoLineY(2), TEXT_COLOR);
        guiGraphics.drawCenteredString(this.font, Component.translatable(
                "shoverlay.graphics.current.world",
                biomeBlendSize, biomeBlendSize, onOff(options.ambientOcclusion().get()),
                onOff(options.entityShadows().get())),
                centerX, graphicsInfoLineY(3), TEXT_COLOR);
        guiGraphics.drawCenteredString(this.font, Component.translatable("shoverlay.graphics.cloudsOffNote"),
                centerX, graphicsCloudsNoteY(), TITLE_COLOR);

        int fullWidth = right - left;
        ShOverlayGraphicsPreset currentPreset = ShOverlayGraphics.currentPreset(this.minecraft);
        List<FormattedCharSequence> lines = this.font.split(
                Component.translatable(currentPreset.descriptionKey()), fullWidth);
        int y = graphicsDescriptionY();
        int maxY = this.height - (this.height > 220 ? 24 : 6);
        for (FormattedCharSequence line : lines) {
            if (y + this.font.lineHeight > maxY) {
                break;
            }
            guiGraphics.drawCenteredString(this.font, line, centerX, y, MUTED_COLOR);
            y += this.font.lineHeight + 1;
        }

        if (this.height > 220) {
            guiGraphics.drawCenteredString(this.font, Component.translatable("shoverlay.graphics.hint"),
                    centerX, this.height - 16, MUTED_COLOR);
        }
    }

    private void renderTooltipsTab(GuiGraphics guiGraphics) {
        int centerX = (mainLeft() + mainRight()) / 2;
        int centerY = this.height / 2;
        guiGraphics.drawCenteredString(this.font, Component.translatable("shoverlay.tooltip.previewTitle"),
                centerX, centerY - 50, TITLE_COLOR);

        // Примеры строки для полной, средней и низкой прочности
        int[][] samples = {{1234, 1561}, {700, 1561}, {123, 1561}};
        int sampleY = centerY - 30;
        for (int[] sample : samples) {
            int remaining = sample[0];
            int maxDamage = sample[1];
            if (this.config.durabilityTooltip) {
                guiGraphics.drawCenteredString(this.font,
                        ShOverlayDurability.formatLine(remaining, maxDamage),
                        centerX, sampleY, TEXT_COLOR);
            } else {
                int percent = (int) Math.floor(remaining * 100.0 / maxDamage);
                guiGraphics.drawCenteredString(this.font,
                        Component.translatable("shoverlay.tooltip.durability", remaining, maxDamage, percent),
                        centerX, sampleY, MUTED_COLOR);
            }
            sampleY += this.font.lineHeight + 2;
        }

        int maxWidth = Math.max(80, mainRight() - mainLeft() - 16);
        List<FormattedCharSequence> lines = this.font.split(
                Component.translatable("shoverlay.config.durabilityTooltip.hint"), maxWidth);
        int hintY = sampleY + 8;
        for (FormattedCharSequence line : lines) {
            guiGraphics.drawCenteredString(this.font, line, centerX, hintY, MUTED_COLOR);
            hintY += this.font.lineHeight + 2;
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            for (Tab tab : Tab.values()) {
                if (isOverTab(event.x(), event.y(), tab)) {
                    selectTab(tab);
                    return true;
                }
            }
        }

        // Сначала кнопки и переключатели, чтобы перетащенный на них счётчик не перехватывал клики
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }

        if (event.button() == 0 && showHudPreview()) {
            // Счётчики предметов рисуются поверх FPS, поэтому проверяем их первыми (с последнего)
            ShOverlayItemCounter[] counters = ShOverlayItemCounter.values();
            for (int i = counters.length - 1; i >= 0; i--) {
                ShOverlayItemCounter counter = counters[i];
                int[] m = counterMetrics(counter);
                if (isOverPreview(event.x(), event.y(), m)) {
                    this.draggingFps = false;
                    this.draggingCounter = counter;
                    this.grabOffsetX = event.x() - (m[0] + m[2] / 2.0);
                    this.grabOffsetY = event.y() - m[1];
                    return true;
                }
            }

            int[] m = fpsMetrics();
            if (isOverPreview(event.x(), event.y(), m)) {
                this.draggingFps = true;
                this.draggingCounter = null;
                this.grabOffsetX = event.x() - (m[0] + m[2] / 2.0);
                this.grabOffsetY = event.y() - m[1];
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (this.draggingFps) {
            this.config.posX = (event.x() - this.grabOffsetX) / this.width;
            this.config.posY = (event.y() - this.grabOffsetY) / this.height;
            this.config.clamp();
            return true;
        }
        if (this.draggingCounter != null) {
            this.config.setCounterPosX(this.draggingCounter, (event.x() - this.grabOffsetX) / this.width);
            this.config.setCounterPosY(this.draggingCounter, (event.y() - this.grabOffsetY) / this.height);
            this.config.clamp();
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == 0 && isPreviewDragging()) {
            if (this.draggingFps) {
                // сохраняем позицию уже с учётом ограничений экрана
                int[] m = fpsMetrics();
                this.config.posX = (m[0] + m[2] / 2.0) / this.width;
                this.config.posY = m[1] / (double) this.height;
                this.draggingFps = false;
            } else if (this.draggingCounter != null) {
                ShOverlayItemCounter counter = this.draggingCounter;
                int[] m = counterMetrics(counter);
                this.config.setCounterPosX(counter, (m[0] + m[2] / 2.0) / this.width);
                this.config.setCounterPosY(counter, m[1] / (double) this.height);
                this.draggingCounter = null;
            }
            this.config.clamp();
            this.config.save();
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public void onClose() {
        this.config.save();
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }
}
