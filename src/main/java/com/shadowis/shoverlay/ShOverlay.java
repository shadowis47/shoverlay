package com.shadowis.shoverlay;

import com.shadowis.shoverlay.compat.AppleSkinCompat;
import com.shadowis.shoverlay.compat.IrisShadersCompat;
import com.shadowis.shoverlay.compat.OkZoomerCompat;
import com.shadowis.shoverlay.compat.OptimizationStackCompat;
import com.shadowis.shoverlay.compat.SodiumCompat;
import com.shadowis.shoverlay.compat.XaeroMinimapZoomCompat;
import com.shadowis.shoverlay.compat.ZakoOptCompat;
import com.shadowis.shoverlay.compat.ZoomifyCompat;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * ShOverlay by shadowis47 — главный класс клиентской части мода.
 * FPS-счётчик и счётчики предметов на HUD
 * (стрелы, тотемы, золотые и зачарованные яблоки, эндер-жемчуг, фейерверки и золотые морковки), прочность предмета
 * в его описании (подсказке), пять пресетов графики Minecraft («Минимум»,
 * «Низкие», «Средние», «Высокие», «Максимум»), клавиша H (по умолчанию, переназначается
 * в «Управлении») открывает экран настроек, совместимость с Sodium
 * (опционально, настройки также на экране Sodium 0.8.12+), ZakoOpt 2.1.12+
 * (кэширование HUD и авто-скрытие FPS при оверлее F6), ImmediatelyFast,
 * Ok Zoomer 16.0.0+ и Zoomify 2.15.2+ (скрытие HUD ShOverlay и Xaero's Minimap при зуме), AppleSkin
 * (строка прочности перед FoodOverlay), Iris Shaders, Xaero's Minimap, JEI,
 * MezzConfig и Fabric Language Kotlin.
 */
public class ShOverlay implements ClientModInitializer {
    public static final String MOD_ID = "shoverlay";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final Identifier FPS_HUD_ID = Identifier.fromNamespaceAndPath(MOD_ID, "fps");

    /** Размер иконки предмета в GUI-пикселях (без масштаба). */
    public static final int ICON_SIZE = 16;
    /** Отступ между иконкой и числом под ней (без масштаба). */
    public static final int ICON_GAP = 1;

    private static final ShOverlayItemCounter[] COUNTERS = ShOverlayItemCounter.values();

    /** Клавиша временного скрытия/показа HUD (по умолчанию F8). */
    public static final int DEFAULT_TOGGLE_HUD_KEY = GLFW.GLFW_KEY_F8;
    /** Клавиша показа/скрытия оверлея референса (по умолчанию Right Alt). */
    public static final int DEFAULT_TOGGLE_REFERENCE_KEY = GLFW.GLFW_KEY_RIGHT_ALT;

    @Override
    public void onInitializeClient() {
        // Загружаем конфиг при старте (создаёт config/shoverlay.json при первом запуске)
        ShOverlayConfig startupConfig = ShOverlayConfig.get();

        // Авто-применение настроек Iris Shaders: пишем iris.properties при старте и один раз
        // применяем в уже загруженный Iris, когда появился первый экран (титульный).
        if (startupConfig.irisShaders().autoApply && IrisShadersCompat.isInstalled()) {
            IrisShadersCompat.writeConfig(startupConfig.irisShaders().shadersEnabled,
                    startupConfig.irisShaders().shaderPack);
            boolean[] runtimeApplied = {false};
            ClientTickEvents.END_CLIENT_TICK.register(client -> {
                if (runtimeApplied[0] || client.screen == null) {
                    return;
                }
                runtimeApplied[0] = true;
                ShOverlayConfig.IrisShaders iris = ShOverlayConfig.get().irisShaders();
                if (iris.autoApply) {
                    IrisShadersCompat.applyRuntime(iris.shadersEnabled, iris.shaderPack);
                }
            });
        }

        // Регистрируем элемент HUD, который рисуется поверх остального интерфейса
        HudElementRegistry.addLast(FPS_HUD_ID, (guiGraphics, deltaTracker) -> renderHud(guiGraphics));

        // Прочность предмета в его описании (подсказке)
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipFlag, lines) ->
                ShOverlayDurability.appendTooltip(stack, lines));

        // Клавиша H по умолчанию открывает экран настроек; переназначается в «Управлении» → ShOverlay
        KeyMapping.Category keyCategory = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main"));
        KeyMapping openSettingsKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.shoverlay.open_settings",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                keyCategory));
        KeyMapping toggleHudKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.shoverlay.toggle_hud",
                InputConstants.Type.KEYSYM,
                DEFAULT_TOGGLE_HUD_KEY,
                keyCategory));
        KeyMapping toggleReferenceKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.shoverlay.toggle_reference",
                InputConstants.Type.KEYSYM,
                DEFAULT_TOGGLE_REFERENCE_KEY,
                keyCategory));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean inWorld = client.player != null && client.level != null;
            if (!inWorld) {
                // При выходе из мира сбрасываем окна CPS и ручное скрытие HUD в новую сессию.
                ShOverlayCpsTracker.reset();
                ShOverlayHudVisibility.reset();
            }
            ShOverlayReferenceManager.sync(ShOverlayConfig.get().referenceOverlay());
            while (openSettingsKey.consumeClick()) {
                if (client.screen == null && inWorld) {
                    client.setScreen(new ShOverlayConfigScreen(null));
                }
            }
            while (toggleHudKey.consumeClick()) {
                if (client.screen == null && inWorld) {
                    ShOverlayHudVisibility.toggle();
                }
            }
            while (toggleReferenceKey.consumeClick()) {
                if (client.screen == null && inWorld) {
                    ShOverlayConfig.ReferenceOverlay reference = ShOverlayConfig.get().referenceOverlay();
                    reference.enabled = !reference.enabled;
                    ShOverlayConfig.get().save();
                }
            }
        });

        String version = FabricLoader.getInstance()
                .getModContainer(MOD_ID)
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
        LOGGER.info("ShOverlay loaded ({}): FPS, item counters, durability tooltip, graphics presets and client night vision are available.", version);

        // Опциональная совместимость: логируем версии соседних модов и готовим рефлексию ZakoOpt
        SodiumCompat.logStatus(LOGGER);
        ZakoOptCompat.logStatus(LOGGER);
        OkZoomerCompat.logStatus(LOGGER);
        ZoomifyCompat.logStatus(LOGGER);
        if (FabricLoader.getInstance().isModLoaded("xaerominimap")) {
            XaeroMinimapZoomCompat.install();
            ClientTickEvents.END_CLIENT_TICK.register(client -> XaeroMinimapZoomCompat.onClientTick());
        }
        AppleSkinCompat.logStatus(LOGGER);
        OptimizationStackCompat.logStatus(LOGGER);
    }

    /** Ширина текста с учётом масштаба. */
    public static int scaledWidth(Font font, String text, float scale) {
        return Math.max(1, Math.round(font.width(text) * scale));
    }

    /** Высота строки с учётом масштаба. */
    public static int scaledHeight(Font font, float scale) {
        return Math.max(1, Math.round(font.lineHeight * scale));
    }

    public static int paddingX(float scale) {
        return ShOverlayLayout.paddingX(scale);
    }

    public static int paddingY(float scale) {
        return ShOverlayLayout.paddingY(scale);
    }

    /** Единая геометрия подложки с padding для всех HUD-виджетов. */
    public static ShOverlayLayout.PaddedRect backgroundBounds(int x, int y, int width, int height, float scale) {
        return ShOverlayLayout.paddedBounds(x, y, width, height, scale);
    }

    private static void fillWidgetBackground(GuiGraphics guiGraphics, int x, int y, int width, int height, float scale) {
        ShOverlayLayout.PaddedRect bounds = backgroundBounds(x, y, width, height, scale);
        guiGraphics.fill(bounds.x(), bounds.y(), bounds.right(), bounds.bottom(), 0x80000000);
    }

    /** Ширина индикатора «иконка + число» без масштаба. */
    public static int itemContentWidth(Font font, String countText) {
        return Math.max(ICON_SIZE, font.width(countText));
    }

    /** Высота индикатора «иконка + число» без масштаба. */
    public static int itemUnscaledHeight(Font font) {
        return ICON_SIZE + ICON_GAP + font.lineHeight;
    }

    /** Ширина индикатора «иконка + число» с учётом масштаба. */
    public static int itemScaledWidth(Font font, String countText, float scale) {
        return Math.max(1, Math.round(itemContentWidth(font, countText) * scale));
    }

    /** Высота индикатора «иконка + число» с учётом масштаба. */
    public static int itemScaledHeight(Font font, float scale) {
        return Math.max(1, Math.round(itemUnscaledHeight(font) * scale));
    }

    /** Считает предметы в основном инвентаре (36 слотов) и левой руке. */
    public static int[] countItems(Player player) {
        int[] counts = new int[COUNTERS.length];
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            addStackToCounts(counts, stack);
        }
        addStackToCounts(counts, player.getOffhandItem());
        return counts;
    }

    private static void addStackToCounts(int[] counts, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        Item item = stack.getItem();
        for (ShOverlayItemCounter counter : COUNTERS) {
            if (counter.matches(item)) {
                counts[counter.ordinal()] += stack.getCount();
                return;
            }
        }
    }

    private static void renderHud(GuiGraphics guiGraphics) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
            return;
        }

        // Не рисуем HUD поверх открытых экранов (включая рецепты JEI и другие оверлеи),
        // без каких-либо прямых ссылок на классы JEI.
        if (client.screen != null) {
            return;
        }

        ShOverlayConfig config = ShOverlayConfig.get();
        Font font = client.font;

        // Ручное скрытие клавишей или активный зум Ok Zoomer / Zoomify скрывают весь оверлей ShOverlay.
        if (ShOverlayHudVisibility.shouldHide(
                ShOverlayHudVisibility.isHidden(),
                OkZoomerCompat.isHudHidden(config.hideHudOnOkZoomer)
                        || ZoomifyCompat.isHudHidden(config.hideHudOnZoomify))) {
            return;
        }

        renderReference(guiGraphics, config);
        renderFps(guiGraphics, config, client, font);

        int[] counts = countItems(client.player);
        ShOverlayConfig.ItemCounters style = config.counters();
        float scale = style.scale();
        for (ShOverlayItemCounter counter : COUNTERS) {
            if (!config.isCounterEnabled(counter)) {
                continue;
            }
            int count = counts[counter.ordinal()];
            if (count <= 0) {
                continue;
            }
            String text = Integer.toString(count);
            int width = itemScaledWidth(font, text, scale);
            int height = itemScaledHeight(font, scale);
            int x = config.counterX(counter, guiGraphics.guiWidth(), width);
            int y = config.counterY(counter, guiGraphics.guiHeight(), height);
            drawItemCounter(guiGraphics, font, counter.iconStack(), text, style, x, y, style.color.argb);
        }

        renderCps(guiGraphics, config, font);
        renderCoordinates(guiGraphics, config, client, font);
    }

    private static void renderReference(GuiGraphics guiGraphics, ShOverlayConfig config) {
        ShOverlayConfig.ReferenceOverlay reference = config.referenceOverlay();
        if (!reference.enabled) {
            return;
        }
        ShOverlayReferenceManager.render(guiGraphics, guiGraphics.guiWidth(), guiGraphics.guiHeight(),
                reference, 1.0f);
    }

    private static void renderCps(GuiGraphics guiGraphics, ShOverlayConfig config, Font font) {
        if (!config.cps().enabled) {
            return;
        }
        List<ShOverlayText.Line> lines = config.cpsLines(ShOverlayCpsTracker.leftCps(), ShOverlayCpsTracker.rightCps());
        ShOverlayConfig.WidgetStyle style = config.hudStyle();
        float scale = style.scale();
        int width = widgetScaledWidth(font, lines, scale);
        int height = widgetScaledHeight(font, lines.size(), scale);
        int x = config.cpsX(guiGraphics.guiWidth(), width);
        int y = config.cpsY(guiGraphics.guiHeight(), height);
        drawStyledLines(guiGraphics, font, lines, style, x, y, style.color.argb);
    }

    private static void renderCoordinates(GuiGraphics guiGraphics, ShOverlayConfig config, Minecraft client, Font font) {
        if (!config.coordinates().enabled || client.player == null) {
            return;
        }
        Player player = client.player;
        int blockX = (int) Math.floor(player.getX());
        int blockY = (int) Math.floor(player.getY());
        int blockZ = (int) Math.floor(player.getZ());
        List<ShOverlayText.Line> lines = config.coordinateTextLines(blockX, blockY, blockZ, player.getYRot());
        ShOverlayConfig.WidgetStyle style = config.hudStyle();
        float scale = style.scale();
        int width = widgetScaledWidth(font, lines, scale);
        int height = widgetScaledHeight(font, lines.size(), scale);
        int x = config.coordinatesX(guiGraphics.guiWidth(), width);
        int y = config.coordinatesY(guiGraphics.guiHeight(), height);
        drawStyledLines(guiGraphics, font, lines, style, x, y, style.color.argb);
    }

    /** Ширина одной стилизованной строки без масштаба. */
    public static int styledLineWidth(Font font, ShOverlayText.Line line) {
        int width = 0;
        for (ShOverlayText.Segment segment : line.segments()) {
            width += font.width(segment.text());
        }
        return width;
    }

    /** Ширина многострочного текста с учётом масштаба. */
    public static int widgetScaledWidth(Font font, List<ShOverlayText.Line> lines, float scale) {
        int max = 1;
        for (ShOverlayText.Line line : lines) {
            max = Math.max(max, styledLineWidth(font, line));
        }
        return Math.max(1, Math.round(max * scale));
    }

    /** Высота многострочного текста с учётом масштаба. */
    public static int widgetScaledHeight(Font font, int lineCount, float scale) {
        int lines = Math.max(1, lineCount);
        return Math.max(1, Math.round(font.lineHeight * lines * scale));
    }

    /** Рисует строку по сегментам: метки приглушённым серым, значения — переданным цветом. */
    private static void drawStyledLine(GuiGraphics guiGraphics, Font font, ShOverlayText.Line line,
                                       int x, int y, int valueColor, boolean shadow) {
        int labelColor = ShOverlayText.labelColor(valueColor);
        int cursor = x;
        for (ShOverlayText.Segment segment : line.segments()) {
            String text = segment.text();
            if (text.isEmpty()) {
                continue;
            }
            int color = segment.style() == ShOverlayText.Style.LABEL ? labelColor : valueColor;
            guiGraphics.drawString(font, text, cursor, y, color, shadow);
            cursor += font.width(text);
        }
    }

    /**
     * Единая отрисовка текстовых HUD-виджетов CPS и Координат:
     * полупрозрачный фон с единым padding в отдельной страте (для ZakoOpt и ImmediatelyFast),
     * затем двухцветный текст с тенью и масштабом.
     */
    public static void drawStyledLines(GuiGraphics guiGraphics, Font font, List<ShOverlayText.Line> lines,
                                       ShOverlayConfig.WidgetStyle style, int x, int y, int color) {
        float scale = style.scale();
        int width = widgetScaledWidth(font, lines, scale);
        int height = widgetScaledHeight(font, lines.size(), scale);

        if (style.background) {
            fillWidgetBackground(guiGraphics, x, y, width, height, scale);
            guiGraphics.nextStratum();
        }

        if (Math.abs(scale - 1.0f) < 0.001f) {
            for (int i = 0; i < lines.size(); i++) {
                drawStyledLine(guiGraphics, font, lines.get(i), x, y + i * font.lineHeight, color, style.shadow);
            }
        } else {
            var pose = guiGraphics.pose();
            pose.pushMatrix();
            pose.translate((float) x, (float) y);
            pose.scale(scale, scale);
            for (int i = 0; i < lines.size(); i++) {
                drawStyledLine(guiGraphics, font, lines.get(i), 0, i * font.lineHeight, color, style.shadow);
            }
            pose.popMatrix();
        }
    }

    private static void renderFps(GuiGraphics guiGraphics, ShOverlayConfig config, Minecraft client, Font font) {
        if (!config.enabled) {
            return;
        }

        // Если включён оверлей мониторинга ZakoOpt (F6), временно не рисуем FPS ShOverlay,
        // чтобы два счётчика не накладывались. Счётчики предметов продолжают работать.
        boolean zakoOptOverlayActive = config.autoHideFpsOnZakoOpt && ZakoOptCompat.isMonitorOverlayActive();
        if (ZakoOptCompat.shouldHideFps(config.autoHideFpsOnZakoOpt, zakoOptOverlayActive)) {
            return;
        }

        List<ShOverlayText.Line> lines = config.fpsLines(client.getFps());
        float scale = config.scale();

        int textWidth = widgetScaledWidth(font, lines, scale);
        int textHeight = widgetScaledHeight(font, lines.size(), scale);
        int x = config.textX(guiGraphics.guiWidth(), textWidth);
        int y = config.textY(guiGraphics.guiHeight(), textHeight);

        drawCounter(guiGraphics, font, lines, config, x, y, config.color.argb);
    }

    /**
     * Рисует счётчик FPS с учётом цвета, тени, размера и подложки (как в FPS Mod 1.1.0).
     * Метки рисуются приглушённым серым, значения — переданным цветом.
     * Используется и в HUD, и в превью на экране настроек.
     */
    public static void drawCounter(GuiGraphics guiGraphics, Font font, List<ShOverlayText.Line> lines,
                                   ShOverlayConfig config, int x, int y, int color) {
        float scale = config.scale();
        int width = widgetScaledWidth(font, lines, scale);
        int height = widgetScaledHeight(font, lines.size(), scale);

        if (config.background) {
            fillWidgetBackground(guiGraphics, x, y, width, height, scale);
            // Отдельная страта для подложки: текст рисуется поверх неё и не смешивается
            // с фоном при батчинге ImmediatelyFast и кэшировании HUD в ZakoOpt.
            guiGraphics.nextStratum();
        }

        if (Math.abs(scale - 1.0f) < 0.001f) {
            for (int i = 0; i < lines.size(); i++) {
                drawStyledLine(guiGraphics, font, lines.get(i), x, y + i * font.lineHeight, color, config.shadow);
            }
        } else {
            var pose = guiGraphics.pose();
            pose.pushMatrix();
            pose.translate((float) x, (float) y);
            pose.scale(scale, scale);
            for (int i = 0; i < lines.size(); i++) {
                drawStyledLine(guiGraphics, font, lines.get(i), 0, i * font.lineHeight, color, config.shadow);
            }
            pose.popMatrix();
        }
    }

    /** Совместимость: обычный текст FPS рисуется как значение выбранным цветом. */
    public static void drawCounter(GuiGraphics guiGraphics, Font font, String text, ShOverlayConfig config,
                                   int x, int y, int color) {
        ShOverlayText.Line line = new ShOverlayText.Line(List.of(
                new ShOverlayText.Segment(text == null ? "" : text, ShOverlayText.Style.VALUE)));
        drawCounter(guiGraphics, font, List.of(line), config, x, y, color);
    }

    /**
     * Рисует счётчик предмета: иконку 16×16, под ней по центру число.
     * Используется и в HUD, и в превью на экране настроек.
     */
    public static void drawItemCounter(GuiGraphics guiGraphics, Font font, ItemStack icon, String countText,
                                       ShOverlayConfig.ItemCounters style, int x, int y, int color) {
        float scale = style.scale();
        int contentWidth = itemContentWidth(font, countText);
        int scaledWidth = Math.max(1, Math.round(contentWidth * scale));
        int scaledHeight = itemScaledHeight(font, scale);

        if (style.background) {
            fillWidgetBackground(guiGraphics, x, y, scaledWidth, scaledHeight, scale);
            // Подложка в отдельной страте, чтобы иконка и число не давали артефактов
            // при батчинге ImmediatelyFast и кэшировании HUD в ZakoOpt.
            guiGraphics.nextStratum();
        }

        int iconX = (contentWidth - ICON_SIZE) / 2;
        int textX = (contentWidth - font.width(countText)) / 2;
        int textY = ICON_SIZE + ICON_GAP;

        if (Math.abs(scale - 1.0f) < 0.001f) {
            guiGraphics.renderFakeItem(icon, x + iconX, y);
            guiGraphics.drawString(font, countText, x + textX, y + textY, color, style.shadow);
        } else {
            var pose = guiGraphics.pose();
            pose.pushMatrix();
            pose.translate((float) x, (float) y);
            pose.scale(scale, scale);
            guiGraphics.renderFakeItem(icon, iconX, 0);
            guiGraphics.drawString(font, countText, textX, textY, color, style.shadow);
            pose.popMatrix();
        }
    }
}
