package com.shadowis.shoverlay;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Path;
import java.util.List;

/**
 * Экран ввода источника референса: локальный путь (PNG/JPG/GIF/MP4) или URL
 * (прямая ссылка на изображение либо страница Pinterest с og:image).
 * Поддерживает вставку пути и перетаскивание файла в окно.
 */
public class ShOverlayReferenceSourceScreen extends Screen {
    private static final int BACKDROP_COLOR = 0xB80B0E12;
    private static final int TEXT_COLOR = 0xFFE8ECF1;
    private static final int MUTED_COLOR = 0xFF98A2AE;
    private static final int ERROR_COLOR = 0xFFFF8A8A;
    private static final int ACCENT_COLOR = 0xFF7DD3FC;

    private final Screen parent;
    private final ShOverlayConfig config;
    private EditBox input;
    private Component error;
    private int dialogWidth;
    private int editY;

    public ShOverlayReferenceSourceScreen(Screen parent, ShOverlayConfig config) {
        super(Component.translatable("shoverlay.reference.source.title"));
        this.parent = parent;
        this.config = config;
    }

    private static Component tr(String key) {
        return Component.translatable(key);
    }

    @Override
    protected void init() {
        this.dialogWidth = Math.max(200, Math.min(360, this.width - 40));
        int left = (this.width - this.dialogWidth) / 2;
        this.editY = Math.max(40, this.height / 2 - 48);

        this.input = new EditBox(this.font, left, this.editY, this.dialogWidth, 20,
                tr("shoverlay.reference.source.hint"));
        this.input.setMaxLength(2048);
        this.input.setHint(tr("shoverlay.reference.source.hint"));
        this.input.setValue(this.config.referenceOverlay().source == null
                ? "" : this.config.referenceOverlay().source);
        this.addRenderableWidget(this.input);
        this.setInitialFocus(this.input);
        this.input.moveCursorToEnd(false);

        int gap = 6;
        int buttonWidth = Math.max(40, (this.dialogWidth - gap * 2) / 3);
        int buttonY = Math.max(0, this.editY + 112);
        int applyX = left;
        int clearX = applyX + buttonWidth + gap;
        int cancelX = clearX + buttonWidth + gap;
        int cancelWidth = Math.max(20, left + this.dialogWidth - cancelX);

        this.addRenderableWidget(Button.builder(tr("shoverlay.reference.source.apply"),
                        button -> applySource(this.input.getValue()))
                .bounds(applyX, buttonY, buttonWidth, 20).build());
        this.addRenderableWidget(Button.builder(tr("shoverlay.reference.source.clear"),
                        button -> applySource(""))
                .bounds(clearX, buttonY, buttonWidth, 20).build());
        this.addRenderableWidget(Button.builder(tr("gui.cancel"), button -> this.onClose())
                .bounds(cancelX, buttonY, cancelWidth, 20).build());
    }

    private void applySource(String raw) {
        ShOverlayConfig.ReferenceOverlay reference = this.config.referenceOverlay();
        String source = ShOverlayReference.normalizeSource(raw);
        if (!source.equals(ShOverlayReference.normalizeSource(reference.source))) {
            reference.videoPositionMs = 0L;
            reference.videoPaused = false;
        }
        reference.source = source;
        reference.enabled = !source.isEmpty();
        ShOverlayReferenceManager.sync(reference);
        this.config.clamp();
        this.onClose();
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // Собственная тёмная подложка без размытия.
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.fill(0, 0, this.width, this.height, BACKDROP_COLOR);
        int left = (this.width - this.dialogWidth) / 2;
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2,
                Math.max(12, this.editY - 30), ACCENT_COLOR);
        guiGraphics.drawCenteredString(this.font, tr("shoverlay.reference.source.subtitle"), this.width / 2,
                Math.max(24, this.editY - 16), TEXT_COLOR);

        super.render(guiGraphics, mouseX, mouseY, partialTick);

        int helpY = Math.max(0, this.editY + 142);
        int maxY = this.height - 12;
        for (String key : new String[]{
                "shoverlay.reference.source.help1",
                "shoverlay.reference.source.help2",
                "shoverlay.reference.source.help3"}) {
            List<net.minecraft.util.FormattedCharSequence> lines = this.font.split(tr(key), this.dialogWidth);
            for (net.minecraft.util.FormattedCharSequence line : lines) {
                if (helpY > maxY) {
                    break;
                }
                guiGraphics.drawString(this.font, line, left, helpY, MUTED_COLOR, false);
                helpY += this.font.lineHeight + 2;
            }
            helpY += 2;
        }
        if (this.error != null) {
            guiGraphics.drawString(this.font, this.error, left, Math.min(maxY, helpY + 4), ERROR_COLOR, false);
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_ENTER || event.key() == GLFW.GLFW_KEY_KP_ENTER) {
            if (this.input != null) {
                applySource(this.input.getValue());
                return true;
            }
        }
        return super.keyPressed(event);
    }

    @Override
    public void onFilesDrop(List<Path> files) {
        if (files == null || files.isEmpty() || this.input == null) {
            return;
        }
        String supported = ShOverlayReference.firstSupportedFile(files);
        if (!supported.isEmpty()) {
            this.input.setValue(supported);
            this.error = null;
            applySource(supported);
            return;
        }
        boolean webp = false;
        for (Path file : files) {
            if (file != null && ShOverlayReference.hasWebpExtension(file.toString())) {
                webp = true;
                break;
            }
        }
        Path first = files.get(0);
        if (first != null) {
            this.input.setValue(first.toString());
        }
        this.error = tr(webp ? "shoverlay.reference.error.webp" : "shoverlay.reference.error.unsupported");
    }

    @Override
    public void onClose() {
        this.config.save();
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }
}
