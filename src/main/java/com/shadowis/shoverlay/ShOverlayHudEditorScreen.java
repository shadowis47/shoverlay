package com.shadowis.shoverlay;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * Отдельный чистый экран расстановки HUD-виджетов ShOverlay (FPS, CPS,
 * Координаты, Счётчики). Открывается кнопкой «Редактировать HUD» из настроек.
 * На экране видны только игровой мир, живые виджеты, магнитная сетка и направляющие
 * выравнивания; внизу по центру — компактная плавающая панель из трёх кнопок:
 * «Сетка: ВКЛ/ВЫКЛ», «Сбросить позиции» и «Назад».
 */
public class ShOverlayHudEditorScreen extends Screen {
    private static final int CONTROL_HEIGHT = 20;
    private static final int HOVER_PADDING_X = 4;
    private static final int HOVER_PADDING_Y = 2;
    private static final double ALIGN_THRESHOLD = 4.0;
    private static final int GUIDE_COLOR = 0xCC7DD3FC;
    private static final int GRID_COLOR = 0x20FFFFFF;
    private static final int DIM_ALPHA = 0x66000000;
    private static final int PANEL_BG = 0xCC0E1116;
    private static final int PANEL_BORDER = 0x44FFFFFF;

    private static final int PREVIEW_FPS = 120;
    private static final int PREVIEW_CPS_LEFT = 12;
    private static final int PREVIEW_CPS_RIGHT = 8;

    private enum DragKind {
        NONE, FPS, COUNTER, CPS, COORDINATES, REFERENCE
    }

    private final Screen parent;
    private final ShOverlayConfig config;

    private DragKind dragKind = DragKind.NONE;
    private ShOverlayItemCounter draggingCounter;
    private List<ShOverlayGridSnap.Guide> guides = List.of();
    private double grabOffsetX;
    private double grabOffsetY;
    private ShOverlayHudEditorLayout.PanelLayout panelLayout;
    private int[] liveCounts = new int[ShOverlayItemCounter.values().length];

    public ShOverlayHudEditorScreen(Screen parent) {
        super(Component.translatable("shoverlay.editor.title"));
        this.parent = parent;
        this.config = ShOverlayConfig.get();
        for (ShOverlayItemCounter counter : ShOverlayItemCounter.values()) {
            this.liveCounts[counter.ordinal()] = counter.previewCount;
        }
    }

    private static Component onOff(boolean value) {
        return Component.translatable(value ? "shoverlay.config.on" : "shoverlay.config.off");
    }

    @Override
    protected void init() {
        if (this.config == null) {
            return;
        }
        Component gridLabel = Component.translatable("shoverlay.editor.grid", onOff(this.config.gridSnap));
        Component resetLabel = Component.translatable("shoverlay.editor.resetPositions");
        Component backLabel = Component.translatable("shoverlay.editor.back");

        this.panelLayout = ShOverlayHudEditorLayout.panelLayout(
                this.width, this.height,
                this.font.width(gridLabel), this.font.width(resetLabel), this.font.width(backLabel));
        ShOverlayHudEditorLayout.PanelLayout layout = this.panelLayout;

        this.addRenderableWidget(Button.builder(gridLabel, button -> {
            this.config.gridSnap = !this.config.gridSnap;
            this.config.save();
            this.guides = List.of();
            this.rebuildWidgets();
        }).bounds(layout.gridButton().x(), layout.gridButton().y(),
                layout.gridButton().width(), layout.gridButton().height()).build());

        this.addRenderableWidget(Button.builder(resetLabel, button -> {
            this.config.resetHudPositions();
            this.guides = List.of();
            this.dragKind = DragKind.NONE;
            this.draggingCounter = null;
        }).bounds(layout.resetButton().x(), layout.resetButton().y(),
                layout.resetButton().width(), layout.resetButton().height()).build());

        this.addRenderableWidget(Button.builder(backLabel, button -> this.onClose())
                .bounds(layout.backButton().x(), layout.backButton().y(),
                        layout.backButton().width(), layout.backButton().height()).build());
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // Намеренно ничего не рисуем: игровой мир должен оставаться полностью видимым.
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        updateLiveCounts();
        ShOverlayReferenceManager.setPreviewActive(true);
        if (this.config.gridSnap) {
            renderGrid(guiGraphics);
        }
        renderHudPreview(guiGraphics, mouseX, mouseY);

        if (this.panelLayout != null) {
            ShOverlayHudEditorLayout.Rect panel = this.panelLayout.panel();
            guiGraphics.fill(panel.x(), panel.y(), panel.right(), panel.bottom(), PANEL_BG);
            guiGraphics.renderOutline(panel.x(), panel.y(), panel.width(), panel.height(), PANEL_BORDER);
        }

        super.render(guiGraphics, mouseX, mouseY, partialTick);

        if (this.dragKind != DragKind.NONE && !this.guides.isEmpty()) {
            renderGuides(guiGraphics);
        }
    }

    private void renderGrid(GuiGraphics guiGraphics) {
        int step = this.config.gridStep > 0 ? this.config.gridStep : ShOverlayGridSnap.DEFAULT_GRID_STEP;
        for (int x : ShOverlayHudEditorLayout.gridPositions(this.width, step)) {
            guiGraphics.fill(x, 0, Math.min(this.width, x + 1), this.height, GRID_COLOR);
        }
        for (int y : ShOverlayHudEditorLayout.gridPositions(this.height, step)) {
            guiGraphics.fill(0, y, this.width, Math.min(this.height, y + 1), GRID_COLOR);
        }
    }

    private void renderGuides(GuiGraphics guiGraphics) {
        for (ShOverlayGridSnap.Guide guide : this.guides) {
            int pos = (int) Math.round(guide.position());
            if (guide.vertical()) {
                guiGraphics.fill(pos, 0, pos + 1, this.height, GUIDE_COLOR);
            } else {
                guiGraphics.fill(0, pos, this.width, pos + 1, GUIDE_COLOR);
            }
        }
    }

    private void updateLiveCounts() {
        if (this.minecraft != null && this.minecraft.player != null) {
            this.liveCounts = ShOverlay.countItems(this.minecraft.player);
        }
    }

    private boolean isLiveWorld() {
        return this.minecraft != null && this.minecraft.player != null;
    }

    private int liveFps() {
        return isLiveWorld() ? this.minecraft.getFps() : PREVIEW_FPS;
    }

    private List<ShOverlayText.Line> fpsPreviewLines() {
        return this.config.fpsLines(liveFps());
    }

    private String counterText(ShOverlayItemCounter counter) {
        return Integer.toString(this.liveCounts[counter.ordinal()]);
    }

    private List<ShOverlayText.Line> cpsPreviewLines() {
        int left = isLiveWorld() ? ShOverlayCpsTracker.leftCps() : PREVIEW_CPS_LEFT;
        int right = isLiveWorld() ? ShOverlayCpsTracker.rightCps() : PREVIEW_CPS_RIGHT;
        return this.config.cpsLines(left, right);
    }

    private List<ShOverlayText.Line> coordinatesPreviewLines() {
        if (isLiveWorld()) {
            var player = this.minecraft.player;
            return this.config.coordinateTextLines(
                    (int) Math.floor(player.getX()),
                    (int) Math.floor(player.getY()),
                    (int) Math.floor(player.getZ()),
                    player.getYRot());
        }
        return this.config.coordinateTextLines(120, 64, -340, 180.0);
    }

    private int[] metricsWithBackground(int x, int y, int width, int height, float scale, boolean background) {
        int padX = 0;
        int padY = 0;
        if (background) {
            ShOverlayLayout.PaddedRect bg = ShOverlay.backgroundBounds(x, y, width, height, scale);
            padX = x - bg.x();
            padY = y - bg.y();
        }
        return new int[]{x, y, width, height, HOVER_PADDING_X + padX, HOVER_PADDING_Y + padY};
    }

    private int[] fpsMetrics() {
        List<ShOverlayText.Line> lines = fpsPreviewLines();
        float scale = this.config.scale();
        int textWidth = ShOverlay.widgetScaledWidth(this.font, lines, scale);
        int textHeight = ShOverlay.widgetScaledHeight(this.font, lines.size(), scale);
        int x = this.config.textX(this.width, textWidth);
        int y = this.config.textY(this.height, textHeight);
        return metricsWithBackground(x, y, textWidth, textHeight, scale, this.config.background);
    }

    private int[] counterMetrics(ShOverlayItemCounter counter) {
        ShOverlayConfig.ItemCounters style = this.config.counters();
        String text = counterText(counter);
        float scale = style.scale();
        int width = ShOverlay.itemScaledWidth(this.font, text, scale);
        int height = ShOverlay.itemScaledHeight(this.font, scale);
        int x = this.config.counterX(counter, this.width, width);
        int y = this.config.counterY(counter, this.height, height);
        return metricsWithBackground(x, y, width, height, scale, style.background);
    }

    private int[] styledMetrics(List<ShOverlayText.Line> lines, ShOverlayConfig.WidgetStyle style,
                                double posX, double posY) {
        float scale = style.scale();
        int width = ShOverlay.widgetScaledWidth(this.font, lines, scale);
        int height = ShOverlay.widgetScaledHeight(this.font, lines.size(), scale);
        int x = ShOverlayConfig.positionX(posX, this.width, width);
        int y = ShOverlayConfig.positionY(posY, this.height, height);
        return metricsWithBackground(x, y, width, height, scale, style.background);
    }

    private int[] cpsMetrics() {
        ShOverlayConfig.Cps cps = this.config.cps();
        return styledMetrics(cpsPreviewLines(), this.config.hudStyle(), cps.posX, cps.posY);
    }

    private int[] coordinatesMetrics() {
        ShOverlayConfig.Coordinates coordinates = this.config.coordinates();
        return styledMetrics(coordinatesPreviewLines(), this.config.hudStyle(), coordinates.posX, coordinates.posY);
    }

    private int[] referenceMetrics() {
        int[] m = ShOverlayReferenceManager.metrics(this.width, this.height, this.config.referenceOverlay());
        return new int[]{m[0], m[1], m[2], m[3], HOVER_PADDING_X, HOVER_PADDING_Y};
    }

    private int[] metricsFor(DragKind kind, ShOverlayItemCounter counter) {
        return switch (kind) {
            case FPS -> fpsMetrics();
            case COUNTER -> counterMetrics(counter);
            case CPS -> cpsMetrics();
            case COORDINATES -> coordinatesMetrics();
            case REFERENCE -> referenceMetrics();
            case NONE -> new int[]{0, 0, 0, 0, 0, 0};
        };
    }

    private static boolean isOverPreview(double mouseX, double mouseY, int[] m) {
        return mouseX >= m[0] - m[4] && mouseX <= m[0] + m[2] + m[4]
                && mouseY >= m[1] - m[5] && mouseY <= m[1] + m[3] + m[5];
    }

    private void renderHudPreview(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int[] rm = referenceMetrics();
        boolean referenceDrag = this.dragKind == DragKind.REFERENCE;
        if (referenceDrag || isOverPreview(mouseX, mouseY, rm)) {
            drawPreviewOutline(guiGraphics, rm, referenceDrag);
        }
        ShOverlayConfig.ReferenceOverlay reference = this.config.referenceOverlay();
        boolean referenceDrawn = ShOverlayReferenceManager.render(guiGraphics, this.width, this.height,
                reference, reference.enabled ? 1.0f : 0.5f);
        if (!referenceDrawn) {
            guiGraphics.fill(rm[0], rm[1], rm[0] + rm[2], rm[1] + rm[3], 0x55000000);
            guiGraphics.renderOutline(rm[0], rm[1], rm[2], rm[3], 0x88FFFFFF);
            String status = Component.translatable(ShOverlayReferenceManager.statusKey()).getString();
            String clipped = this.font.plainSubstrByWidth(status, Math.max(0, rm[2] - 8));
            guiGraphics.drawCenteredString(this.font, clipped,
                    rm[0] + rm[2] / 2, rm[1] + rm[3] / 2 - this.font.lineHeight / 2 + 1, 0xCCFFFFFF);
        }

        int[] fm = fpsMetrics();
        if (this.dragKind == DragKind.FPS || isOverPreview(mouseX, mouseY, fm)) {
            drawPreviewOutline(guiGraphics, fm, this.dragKind == DragKind.FPS);
        }
        int fpsColor = this.config.color.argb;
        if (!this.config.enabled) {
            fpsColor = (fpsColor & 0x00FFFFFF) | DIM_ALPHA;
        }
        ShOverlay.drawCounter(guiGraphics, this.font, fpsPreviewLines(), this.config, fm[0], fm[1], fpsColor);

        ShOverlayConfig.ItemCounters style = this.config.counters();
        for (ShOverlayItemCounter counter : ShOverlayItemCounter.values()) {
            int[] m = counterMetrics(counter);
            boolean activeDrag = this.dragKind == DragKind.COUNTER && this.draggingCounter == counter;
            if (activeDrag || isOverPreview(mouseX, mouseY, m)) {
                drawPreviewOutline(guiGraphics, m, activeDrag);
            }
            int color = style.color.argb;
            if (!this.config.isCounterEnabled(counter)) {
                color = (color & 0x00FFFFFF) | DIM_ALPHA;
            }
            ShOverlay.drawItemCounter(guiGraphics, this.font, counter.iconStack(), counterText(counter),
                    style, m[0], m[1], color);
        }

        ShOverlayConfig.WidgetStyle hudStyle = this.config.hudStyle();
        renderStyledPreview(guiGraphics, mouseX, mouseY, DragKind.CPS, cpsMetrics(),
                cpsPreviewLines(), hudStyle, this.config.cps().enabled);
        renderStyledPreview(guiGraphics, mouseX, mouseY, DragKind.COORDINATES, coordinatesMetrics(),
                coordinatesPreviewLines(), hudStyle, this.config.coordinates().enabled);
    }

    private void renderStyledPreview(GuiGraphics guiGraphics, int mouseX, int mouseY, DragKind kind, int[] m,
                                     List<ShOverlayText.Line> lines, ShOverlayConfig.WidgetStyle style, boolean enabled) {
        boolean activeDrag = this.dragKind == kind;
        if (activeDrag || isOverPreview(mouseX, mouseY, m)) {
            drawPreviewOutline(guiGraphics, m, activeDrag);
        }
        int color = style.color.argb;
        if (!enabled) {
            color = (color & 0xFFFFFF) | DIM_ALPHA;
        }
        ShOverlay.drawStyledLines(guiGraphics, this.font, lines, style, m[0], m[1], color);
    }

    private static void drawPreviewOutline(GuiGraphics guiGraphics, int[] m, boolean dragging) {
        int outline = dragging ? 0xCCFFFFFF : 0x88FFFFFF;
        guiGraphics.renderOutline(m[0] - m[4], m[1] - m[5],
                m[2] + m[4] * 2, m[3] + m[5] * 2, outline);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }
        if (event.button() != 0) {
            return false;
        }
        if (this.panelLayout != null && this.panelLayout.panel().contains(event.x(), event.y())) {
            return true;
        }

        int[] m = coordinatesMetrics();
        if (isOverPreview(event.x(), event.y(), m)) {
            startDrag(DragKind.COORDINATES, null, event.x(), event.y(), m);
            return true;
        }
        m = cpsMetrics();
        if (isOverPreview(event.x(), event.y(), m)) {
            startDrag(DragKind.CPS, null, event.x(), event.y(), m);
            return true;
        }

        ShOverlayItemCounter[] counters = ShOverlayItemCounter.values();
        for (int i = counters.length - 1; i >= 0; i--) {
            ShOverlayItemCounter counter = counters[i];
            m = counterMetrics(counter);
            if (isOverPreview(event.x(), event.y(), m)) {
                startDrag(DragKind.COUNTER, counter, event.x(), event.y(), m);
                return true;
            }
        }

        m = fpsMetrics();
        if (isOverPreview(event.x(), event.y(), m)) {
            startDrag(DragKind.FPS, null, event.x(), event.y(), m);
            return true;
        }

        m = referenceMetrics();
        if (isOverPreview(event.x(), event.y(), m)) {
            startDrag(DragKind.REFERENCE, null, event.x(), event.y(), m);
            return true;
        }
        return false;
    }

    private void startDrag(DragKind kind, ShOverlayItemCounter counter, double mouseX, double mouseY, int[] metrics) {
        this.dragKind = kind;
        this.draggingCounter = counter;
        this.guides = List.of();
        this.grabOffsetX = mouseX - (metrics[0] + metrics[2] / 2.0);
        this.grabOffsetY = mouseY - metrics[1];
    }

    private List<ShOverlayGridSnap.Rect> otherWidgetRects(DragKind draggedKind, ShOverlayItemCounter draggedCounter) {
        List<ShOverlayGridSnap.Rect> rects = new ArrayList<>();
        if (draggedKind != DragKind.FPS) {
            addRect(rects, fpsMetrics());
        }
        for (ShOverlayItemCounter counter : ShOverlayItemCounter.values()) {
            if (draggedKind == DragKind.COUNTER && draggedCounter == counter) {
                continue;
            }
            addRect(rects, counterMetrics(counter));
        }
        if (draggedKind != DragKind.CPS) {
            addRect(rects, cpsMetrics());
        }
        if (draggedKind != DragKind.COORDINATES) {
            addRect(rects, coordinatesMetrics());
        }
        if (draggedKind != DragKind.REFERENCE) {
            addRect(rects, referenceMetrics());
        }
        return rects;
    }

    private static void addRect(List<ShOverlayGridSnap.Rect> rects, int[] m) {
        rects.add(new ShOverlayGridSnap.Rect(m[0], m[1], m[2], m[3]));
    }

    private boolean isShiftDown() {
        if (this.minecraft == null) {
            return false;
        }
        return InputConstants.isKeyDown(this.minecraft.getWindow(), GLFW.GLFW_KEY_LEFT_SHIFT)
                || InputConstants.isKeyDown(this.minecraft.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (this.dragKind != DragKind.NONE) {
            int[] current = metricsFor(this.dragKind, this.draggingCounter);
            double widthPx = current[2];
            double heightPx = current[3];
            double rawX = event.x() - this.grabOffsetX - widthPx / 2.0;
            double rawY = event.y() - this.grabOffsetY;

            boolean snapEnabled = this.config.gridSnap && !isShiftDown();
            double threshold = Math.max(ALIGN_THRESHOLD, this.config.gridStep / 2.0);
            List<ShOverlayGridSnap.Rect> others = otherWidgetRects(this.dragKind, this.draggingCounter);
            ShOverlayGridSnap.Result snapped = ShOverlayGridSnap.snap(
                    rawX, rawY, widthPx, heightPx, this.width, this.height,
                    this.config.gridStep, snapEnabled, others, threshold);
            this.guides = snapped.guides();

            double posX = (snapped.x() + widthPx / 2.0) / this.width;
            double posY = snapped.y() / this.height;
            switch (this.dragKind) {
                case FPS -> {
                    this.config.posX = posX;
                    this.config.posY = posY;
                }
                case COUNTER -> {
                    this.config.setCounterPosX(this.draggingCounter, posX);
                    this.config.setCounterPosY(this.draggingCounter, posY);
                }
                case CPS -> {
                    this.config.cps().posX = posX;
                    this.config.cps().posY = posY;
                }
                case COORDINATES -> {
                    this.config.coordinates().posX = posX;
                    this.config.coordinates().posY = posY;
                }
                case REFERENCE -> {
                    this.config.referenceOverlay().posX = posX;
                    this.config.referenceOverlay().posY = posY;
                }
                default -> {
                }
            }
            this.config.clamp();
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == 0 && this.dragKind != DragKind.NONE) {
            this.dragKind = DragKind.NONE;
            this.draggingCounter = null;
            this.guides = List.of();
            this.config.clamp();
            this.config.save();
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public void onClose() {
        ShOverlayReferenceManager.setPreviewActive(false);
        this.config.save();
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }
}
