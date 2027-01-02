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
 * Экран ввода источника референса: в разделе «Референс» — локальный путь (PNG/JPG/GIF)
 * или URL (прямая ссылка на изображение либо страница Pinterest с og:image);
 * в разделе «Экспериментальное» — локальный путь к видео (MP4/MOV, H.264).
 * Поддерживает вставку пути и перетаскивание файла в окно.
 */
public class ShOverlayReferenceSourceScreen extends Screen {
    private static final int BACKDROP_COLOR = 0xB80B0E12;
    private static final int TEXT_COLOR = 0xFFE8ECF1;
    private static final int MUTED_COLOR = 0xFF98A2AE;
    private static final int ERROR_COLOR = 0xFFFF8A8A;
    private static final int ACCENT_COLOR = 0xFF7DD3FC;
    private static final String[] REFERENCE_HELP = {
            "shoverlay.reference.source.help1",
            "shoverlay.reference.source.help2",
            "shoverlay.reference.source.help3"
    };
    private static final String[] EXPERIMENTAL_HELP = {
            "shoverlay.experimental.source.help1",
            "shoverlay.experimental.source.help2",
            "shoverlay.experimental.source.help3"
    };

    private final Screen parent;
    private final ShOverlayConfig config;
    private final boolean videoMode;
    private EditBox input;
    private Component error;
    private int dialogWidth;
    private int editY;

    public ShOverlayReferenceSourceScreen(Screen parent, ShOverlayConfig config) {
        this(parent, config, false);
    }

    public ShOverlayReferenceSourceScreen(Screen parent, ShOverlayConfig config, boolean videoMode) {
        super(Component.translatable(videoMode
                ? "shoverlay.experimental.source.title"
                : "shoverlay.reference.source.title"));
        this.parent = parent;
        this.config = config;
        this.videoMode = videoMode;
    }

    private static Component tr(String key) {
        return Component.translatable(key);
    }

    @Override
    protected void init() {
        this.dialogWidth = Math.max(200, Math.min(360, this.width - 40));
        int left = (this.width - this.dialogWidth) / 2;
        this.editY = Math.max(40, this.height / 2 - 48);

        String hintKey = videoMode
                ? "shoverlay.experimental.source.hint"
                : "shoverlay.reference.source.hint";
        this.input = new EditBox(this.font, left, this.editY, this.dialogWidth, 20,
                tr(hintKey));
        this.input.setMaxLength(2048);
        this.input.setHint(tr(hintKey));
        String currentSource = this.config.referenceOverlay().source == null
                ? "" : ShOverlayReference.normalizeSource(this.config.referenceOverlay().source);
        ShOverlayReference.SourceKind currentKind = ShOverlayReference.classify(currentSource);
        boolean compatible = currentSource.isEmpty()
                || (videoMode
                ? currentKind == ShOverlayReference.SourceKind.LOCAL_VIDEO
                : currentKind != ShOverlayReference.SourceKind.LOCAL_VIDEO
                && currentKind != ShOverlayReference.SourceKind.REMOTE_VIDEO);
        this.input.setValue(compatible ? currentSource : "");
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
        ShOverlayReference.SourceKind kind = ShOverlayReference.classify(source);
        if (!videoMode && (kind == ShOverlayReference.SourceKind.LOCAL_VIDEO
                || kind == ShOverlayReference.SourceKind.REMOTE_VIDEO)) {
            this.error = tr("shoverlay.reference.error.image_only");
            return;
        }
        if (videoMode && !source.isEmpty() && kind != ShOverlayReference.SourceKind.LOCAL_VIDEO) {
            this.error = tr("shoverlay.experimental.error.video_only");
            return;
        }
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
        guiGraphics.drawCenteredString(this.font, tr(videoMode
                        ? "shoverlay.experimental.source.subtitle"
                        : "shoverlay.reference.source.subtitle"), this.width / 2,
                Math.max(24, this.editY - 16), TEXT_COLOR);

        super.render(guiGraphics, mouseX, mouseY, partialTick);

        int helpY = Math.max(0, this.editY + 142);
        int maxY = this.height - 12;
        for (String key : videoMode ? EXPERIMENTAL_HELP : REFERENCE_HELP) {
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
        String supported = ShOverlayReference.firstSupportedFile(files, videoMode);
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
        if (webp) {
            this.error = tr("shoverlay.reference.error.webp");
        } else {
            this.error = tr(videoMode
                    ? "shoverlay.experimental.error.video_required"
                    : "shoverlay.reference.error.image_required");
        }
    }

    @Override
    public void onClose() {
        this.config.save();
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }
}
