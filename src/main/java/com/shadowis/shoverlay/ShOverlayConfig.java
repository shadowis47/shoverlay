package com.shadowis.shoverlay;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

/**
 * Настройки ShOverlay, хранятся в config/shoverlay.json.
 * Счётчик FPS (enabled, posX, posY, shadow, background, showLabel, color, scalePercent),
 * счётчики предметов (itemCounters: общий стиль и позиции стрел, тотемов, золотых и зачарованных яблок),
 * строка прочности в описании предмета (durabilityTooltip) и авто-скрытие FPS
 * при включённом оверлее мониторинга ZakoOpt (autoHideFpsOnZakoOpt).
 * Клавиша открытия экрана настроек хранится в стандартных настройках управления Minecraft (key.shoverlay.open_settings).
 * Если остался старый config/fpsmod.json от FPS Mod, при первом запуске
 * значения FPS переносятся из него в новый файл.
 */
public final class ShOverlayConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String CONFIG_FILE = "shoverlay.json";
    private static final String LEGACY_FILE = "fpsmod.json";

    private static final double DEFAULT_POS_X = ShOverlayLayout.DEFAULT_POS_X;
    private static final double DEFAULT_POS_Y = ShOverlayLayout.DEFAULT_POS_Y; // верхний край экрана

    public static final double DEFAULT_COUNTER_POS_X = ShOverlayLayout.DEFAULT_COUNTER_POS_X;
    public static final double DEFAULT_ARROWS_POS_Y = 0.50;
    public static final double DEFAULT_TOTEMS_POS_Y = 0.62;
    public static final double DEFAULT_GOLDEN_APPLES_POS_Y = 0.75;
    public static final double DEFAULT_ENCHANTED_GOLDEN_APPLES_POS_Y = 0.87;

    public static final int MIN_SCALE_PERCENT = ShOverlayLayout.MIN_SCALE_PERCENT;
    public static final int MAX_SCALE_PERCENT = ShOverlayLayout.MAX_SCALE_PERCENT;
    public static final int SCALE_STEP = ShOverlayLayout.SCALE_STEP;

    private static ShOverlayConfig instance;

    /** Показывать ли счётчик FPS. */
    public boolean enabled = true;

    /** Горизонтальная позиция центра текста: 0.0 — левый край, 1.0 — правый. */
    public double posX = DEFAULT_POS_X;

    /** Вертикальная позиция верхнего края текста: 0.0 — верх, 1.0 — низ. */
    public double posY = DEFAULT_POS_Y;

    /** Тень текста. */
    public boolean shadow = true;

    /** Полупрозрачная подложка под счётчиком. */
    public boolean background = false;

    /** Показывать ли подпись «FPS:» перед числом. */
    public boolean showLabel = true;

    /** Показывать прочность предмета в его описании (подсказке). */
    public boolean durabilityTooltip = true;

    /** Временно скрывать FPS ShOverlay, пока включён оверлей мониторинга ZakoOpt (F6). */
    public boolean autoHideFpsOnZakoOpt = true;

    /** Цвет текста. */
    public ShOverlayColor color = ShOverlayColor.WHITE;

    /** Размер текста в процентах (50..200, шаг 25). */
    public int scalePercent = 100;

    /** Счётчики предметов: общий для них стиль и позиции каждого счётчика. */
    public ItemCounters itemCounters = new ItemCounters();

    /** Настройки счётчиков предметов (отдельные от стиля FPS). */
    public static final class ItemCounters {
        /** Цвет чисел под иконками. */
        public ShOverlayColor color = ShOverlayColor.WHITE;

        /** Размер иконок и чисел в процентах (50..200, шаг 25). */
        public int scalePercent = 100;

        /** Тень чисел под иконками. */
        public boolean shadow = true;

        /** Полупрозрачная подложка под иконкой с числом. */
        public boolean background = false;

        public boolean arrowsEnabled = true;
        public double arrowsPosX = DEFAULT_COUNTER_POS_X;
        public double arrowsPosY = DEFAULT_ARROWS_POS_Y;

        public boolean totemsEnabled = true;
        public double totemsPosX = DEFAULT_COUNTER_POS_X;
        public double totemsPosY = DEFAULT_TOTEMS_POS_Y;

        public boolean goldenApplesEnabled = true;
        public double goldenApplesPosX = DEFAULT_COUNTER_POS_X;
        public double goldenApplesPosY = DEFAULT_GOLDEN_APPLES_POS_Y;

        public boolean enchantedGoldenApplesEnabled = true;
        public double enchantedGoldenApplesPosX = DEFAULT_COUNTER_POS_X;
        public double enchantedGoldenApplesPosY = DEFAULT_ENCHANTED_GOLDEN_APPLES_POS_Y;

        /** Множитель размера иконки и числа (0.5 .. 2.0). */
        public float scale() {
            return scalePercent / 100.0f;
        }
    }

    public static ShOverlayConfig get() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    /** Настройки счётчиков предметов (всегда не null). */
    public ItemCounters counters() {
        if (itemCounters == null) {
            itemCounters = new ItemCounters();
        }
        return itemCounters;
    }

    public static double defaultCounterPosY(ShOverlayItemCounter counter) {
        return switch (counter) {
            case ARROWS -> DEFAULT_ARROWS_POS_Y;
            case TOTEMS -> DEFAULT_TOTEMS_POS_Y;
            case GOLDEN_APPLES -> DEFAULT_GOLDEN_APPLES_POS_Y;
            case ENCHANTED_GOLDEN_APPLES -> DEFAULT_ENCHANTED_GOLDEN_APPLES_POS_Y;
        };
    }

    public boolean isCounterEnabled(ShOverlayItemCounter counter) {
        ItemCounters counters = counters();
        return switch (counter) {
            case ARROWS -> counters.arrowsEnabled;
            case TOTEMS -> counters.totemsEnabled;
            case GOLDEN_APPLES -> counters.goldenApplesEnabled;
            case ENCHANTED_GOLDEN_APPLES -> counters.enchantedGoldenApplesEnabled;
        };
    }

    public void setCounterEnabled(ShOverlayItemCounter counter, boolean value) {
        ItemCounters counters = counters();
        switch (counter) {
            case ARROWS -> counters.arrowsEnabled = value;
            case TOTEMS -> counters.totemsEnabled = value;
            case GOLDEN_APPLES -> counters.goldenApplesEnabled = value;
            case ENCHANTED_GOLDEN_APPLES -> counters.enchantedGoldenApplesEnabled = value;
        }
    }

    public double counterPosX(ShOverlayItemCounter counter) {
        ItemCounters counters = counters();
        return switch (counter) {
            case ARROWS -> counters.arrowsPosX;
            case TOTEMS -> counters.totemsPosX;
            case GOLDEN_APPLES -> counters.goldenApplesPosX;
            case ENCHANTED_GOLDEN_APPLES -> counters.enchantedGoldenApplesPosX;
        };
    }

    public void setCounterPosX(ShOverlayItemCounter counter, double value) {
        ItemCounters counters = counters();
        switch (counter) {
            case ARROWS -> counters.arrowsPosX = value;
            case TOTEMS -> counters.totemsPosX = value;
            case GOLDEN_APPLES -> counters.goldenApplesPosX = value;
            case ENCHANTED_GOLDEN_APPLES -> counters.enchantedGoldenApplesPosX = value;
        }
    }

    public double counterPosY(ShOverlayItemCounter counter) {
        ItemCounters counters = counters();
        return switch (counter) {
            case ARROWS -> counters.arrowsPosY;
            case TOTEMS -> counters.totemsPosY;
            case GOLDEN_APPLES -> counters.goldenApplesPosY;
            case ENCHANTED_GOLDEN_APPLES -> counters.enchantedGoldenApplesPosY;
        };
    }

    public void setCounterPosY(ShOverlayItemCounter counter, double value) {
        ItemCounters counters = counters();
        switch (counter) {
            case ARROWS -> counters.arrowsPosY = value;
            case TOTEMS -> counters.totemsPosY = value;
            case GOLDEN_APPLES -> counters.goldenApplesPosY = value;
            case ENCHANTED_GOLDEN_APPLES -> counters.enchantedGoldenApplesPosY = value;
        }
    }

    /** Поля старого fpsmod.json, которые переносим в shoverlay.json (null — поля не было). */
    private static final class LegacyConfig {
        Boolean enabled;
        Double posX;
        Double posY;
        Boolean shadow;
        Boolean background;
        Boolean showLabel;
        ShOverlayColor color;
        Integer scalePercent;
    }

    /** Пути вычисляются при обращении, чтобы загрузка класса не требовала запущенного Fabric. */
    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve(CONFIG_FILE);
    }

    private static Path legacyPath() {
        return FabricLoader.getInstance().getConfigDir().resolve(LEGACY_FILE);
    }

    private static ShOverlayConfig load() {
        Path file = path();
        boolean fileExists = Files.exists(file);
        boolean canOverwrite = true;
        if (fileExists) {
            ShOverlayConfig cfg = read(file, ShOverlayConfig.class);
            if (cfg != null) {
                cfg.clamp();
                return cfg;
            }
            // Битый или пустой конфиг не затираем молча: сохраняем копию рядом с оригиналом
            canOverwrite = backupBrokenConfig();
        }

        ShOverlayConfig cfg = new ShOverlayConfig();

        Path legacyFile = legacyPath();
        if (!fileExists && Files.exists(legacyFile)) {
            LegacyConfig legacy = read(legacyFile, LegacyConfig.class);
            if (legacy != null) {
                if (legacy.enabled != null) {
                    cfg.enabled = legacy.enabled;
                }
                if (legacy.posX != null) {
                    cfg.posX = legacy.posX;
                }
                if (legacy.posY != null) {
                    cfg.posY = legacy.posY;
                }
                if (legacy.shadow != null) {
                    cfg.shadow = legacy.shadow;
                }
                if (legacy.background != null) {
                    cfg.background = legacy.background;
                }
                if (legacy.showLabel != null) {
                    cfg.showLabel = legacy.showLabel;
                }
                if (legacy.color != null) {
                    cfg.color = legacy.color;
                }
                if (legacy.scalePercent != null) {
                    cfg.scalePercent = legacy.scalePercent;
                }
                ShOverlay.LOGGER.info("Migrated FPS settings from {} to {}", legacyFile.getFileName(), file.getFileName());
            }
        }

        cfg.clamp();
        if (canOverwrite) {
            cfg.save();
        } else {
            ShOverlay.LOGGER.warn("Using default settings in memory; {} was left untouched", file.getFileName());
        }
        return cfg;
    }

    /**
     * Переименовывает битый config/shoverlay.json в shoverlay.json.broken-&lt;время&gt;,
     * чтобы его можно было восстановить вручную.
     *
     * @return true, если файл успешно убран в резервную копию и на его месте можно создать новый
     */
    private static boolean backupBrokenConfig() {
        Path current = path();
        Path backup = current.resolveSibling(current.getFileName() + ".broken-" + System.currentTimeMillis());
        try {
            Files.move(current, backup);
            ShOverlay.LOGGER.warn("Broken config {} moved to {}; defaults will be created", current.getFileName(), backup.getFileName());
            return true;
        } catch (IOException e) {
            ShOverlay.LOGGER.warn("Failed to back up broken config {}", current, e);
            return false;
        }
    }

    private static <T> T read(Path path, Class<T> type) {
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return GSON.fromJson(reader, type);
        } catch (Exception e) {
            ShOverlay.LOGGER.warn("Failed to read {}, using defaults", path, e);
            return null;
        }
    }

    public void resetToDefaults() {
        enabled = true;
        posX = DEFAULT_POS_X;
        posY = DEFAULT_POS_Y;
        shadow = true;
        background = false;
        showLabel = true;
        durabilityTooltip = true;
        autoHideFpsOnZakoOpt = true;
        color = ShOverlayColor.WHITE;
        scalePercent = 100;
        itemCounters = new ItemCounters();
    }

    public void clamp() {
        posX = ShOverlayLayout.clampFraction(posX, DEFAULT_POS_X);
        posY = ShOverlayLayout.clampFraction(posY, DEFAULT_POS_Y);
        if (color == null) {
            color = ShOverlayColor.WHITE;
        }
        scalePercent = snapScale(scalePercent);

        ItemCounters counters = counters();
        if (counters.color == null) {
            counters.color = ShOverlayColor.WHITE;
        }
        counters.scalePercent = snapScale(counters.scalePercent);
        counters.arrowsPosX = clampFraction(counters.arrowsPosX, DEFAULT_COUNTER_POS_X);
        counters.arrowsPosY = clampFraction(counters.arrowsPosY, DEFAULT_ARROWS_POS_Y);
        counters.totemsPosX = clampFraction(counters.totemsPosX, DEFAULT_COUNTER_POS_X);
        counters.totemsPosY = clampFraction(counters.totemsPosY, DEFAULT_TOTEMS_POS_Y);
        counters.goldenApplesPosX = clampFraction(counters.goldenApplesPosX, DEFAULT_COUNTER_POS_X);
        counters.goldenApplesPosY = clampFraction(counters.goldenApplesPosY, DEFAULT_GOLDEN_APPLES_POS_Y);
        counters.enchantedGoldenApplesPosX = clampFraction(counters.enchantedGoldenApplesPosX, DEFAULT_COUNTER_POS_X);
        counters.enchantedGoldenApplesPosY = clampFraction(counters.enchantedGoldenApplesPosY, DEFAULT_ENCHANTED_GOLDEN_APPLES_POS_Y);
    }

    private static double clampFraction(double value, double fallback) {
        return ShOverlayLayout.clampFraction(value, fallback);
    }

    private static int snapScale(int percent) {
        return ShOverlayLayout.snapScale(percent);
    }

    public void save() {
        // Атомарная запись: сначала во временный файл рядом, затем переименование поверх shoverlay.json.
        // Так прерванная запись (краш, выключение ПК) не оставит битый конфиг.
        Path target = path();
        Path temp = null;
        try {
            Files.createDirectories(target.getParent());
            temp = Files.createTempFile(target.getParent(), target.getFileName().toString(), ".tmp");
            try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                GSON.toJson(this, writer);
            }
            try {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
            temp = null;
        } catch (IOException e) {
            ShOverlay.LOGGER.warn("Failed to save {}", target, e);
        } finally {
            if (temp != null) {
                try {
                    Files.deleteIfExists(temp);
                } catch (IOException e) {
                    ShOverlay.LOGGER.warn("Failed to delete temporary config file {}", temp, e);
                }
            }
        }
    }

    /** Множитель размера текста FPS (0.5 .. 2.0). */
    public float scale() {
        return scalePercent / 100.0f;
    }

    /** Доступные значения размера для кнопки-переключателя. */
    public static List<Integer> scaleOptions() {
        return ShOverlayLayout.scaleOptions();
    }

    /** Текст счётчика для указанного значения FPS. */
    public String formatText(int fps) {
        return (showLabel ? "FPS: " : "") + fps;
    }

    /** X-координата левого края текста, чтобы текст оставался в пределах экрана. */
    public int textX(int guiWidth, int textWidth) {
        return positionX(posX, guiWidth, textWidth);
    }

    /** Y-координата верхнего края текста, чтобы текст оставался в пределах экрана. */
    public int textY(int guiHeight, int textHeight) {
        return positionY(posY, guiHeight, textHeight);
    }

    /** X-координата счётчика предметов (posX — центр индикатора). */
    public int counterX(ShOverlayItemCounter counter, int guiWidth, int width) {
        return positionX(counterPosX(counter), guiWidth, width);
    }

    /** Y-координата счётчика предметов (posY — верх индикатора). */
    public int counterY(ShOverlayItemCounter counter, int guiHeight, int height) {
        return positionY(counterPosY(counter), guiHeight, height);
    }

    /** X-координата левого края по доле центра (0..1) с ограничением экраном. */
    public static int positionX(double posX, int guiWidth, int width) {
        return ShOverlayLayout.positionX(posX, guiWidth, width);
    }

    /** Y-координата верхнего края по доле (0..1) с ограничением экраном. */
    public static int positionY(double posY, int guiHeight, int height) {
        return ShOverlayLayout.positionY(posY, guiHeight, height);
    }
}
