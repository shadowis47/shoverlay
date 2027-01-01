package com.shadowis.shoverlay;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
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
 * FPS-счётчик, счётчики предметов, CPS, Координаты (XYZ / Facing), прочность
 * в описании предмета, авто-скрытие FPS при оверлее ZakoOpt, магнитная сетка
 * на экране настроек и три профиля раскладки HUD (PvP, Строительство, Минимализм).
 * Клавиша открытия экрана настроек хранится в стандартных настройках управления Minecraft.
 * Если остался старый config/fpsmod.json от FPS Mod, при первом запуске
 * значения FPS переносятся из него в новый файл.
 */
public final class ShOverlayConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String CONFIG_FILE = "shoverlay.json";
    private static final String LEGACY_FILE = "fpsmod.json";

    private static final double DEFAULT_POS_X = ShOverlayLayout.DEFAULT_POS_X;
    private static final double DEFAULT_POS_Y = ShOverlayLayout.DEFAULT_POS_Y;

    public static final double DEFAULT_COUNTER_POS_X = ShOverlayLayout.DEFAULT_COUNTER_POS_X;
    public static final double DEFAULT_ARROWS_POS_Y = 0.50;
    public static final double DEFAULT_TOTEMS_POS_Y = 0.62;
    public static final double DEFAULT_GOLDEN_APPLES_POS_Y = 0.75;
    public static final double DEFAULT_ENCHANTED_GOLDEN_APPLES_POS_Y = 0.87;

    public static final double DEFAULT_CPS_POS_X = ShOverlayLayout.DEFAULT_CPS_POS_X;
    public static final double DEFAULT_CPS_POS_Y = ShOverlayLayout.DEFAULT_CPS_POS_Y;
    public static final double DEFAULT_COORDINATES_POS_X = ShOverlayLayout.DEFAULT_COORDINATES_POS_X;
    public static final double DEFAULT_COORDINATES_POS_Y = ShOverlayLayout.DEFAULT_COORDINATES_POS_Y;

    public static final int DEFAULT_GRID_STEP = ShOverlayGridSnap.DEFAULT_GRID_STEP;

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

    /** Тень текста FPS. */
    public boolean shadow = true;

    /** Полупрозрачная подложка под FPS. */
    public boolean background = false;

    /** Показывать ли подпись «FPS:» перед числом. */
    public boolean showLabel = true;

    /**
     * Компактные подписи без двоеточия: «FPS 120», «CPS 12 | 8»,
     * «XYZ 120, 64, -340», «Facing N». Если выключено — классический формат с «: ».
     * Метки всегда рисуются приглушённым серым, значения — выбранным цветом.
     */
    public boolean compactLabels = true;

    /** Показывать прочность предмета в его описании (подсказке). */
    public boolean durabilityTooltip = true;

    /** Временно скрывать FPS ShOverlay, пока включён оверлей мониторинга ZakoOpt (F6). */
    public boolean autoHideFpsOnZakoOpt = true;

    /** Скрывать весь HUD ShOverlay, пока активен зум Ok Zoomer. */
    public boolean hideHudOnOkZoomer = true;
    public boolean hideHudOnZoomify = true;

    /**
     * Клиентское ночное зрение (эффект Night Vision, не гамма): включает яркость
     * ночного зрения только на этом клиенте без зелья и без изменения настроек игры.
     */
    public boolean nightVision = false;

    /** Цвет текста FPS. */
    public ShOverlayColor color = ShOverlayColor.WHITE;

    /** Размер текста FPS в процентах (50..200, шаг 25). */
    public int scalePercent = 100;

    /** Счётчики предметов: общий для них стиль и позиции каждого счётчика. */
    public ItemCounters itemCounters = new ItemCounters();

    /** Настройки счётчика CPS (ЛКМ / ПКМ). */
    public Cps cps = new Cps();

    /** Настройки координат и направления взгляда. */
    public Coordinates coordinates = new Coordinates();

    /** Общий стиль отрисовки CPS и Координат. */
    public WidgetStyle hudStyle = new WidgetStyle();

    /** Магнитная привязка к сетке при перетаскивании на экране настроек. */
    public boolean gridSnap = true;

    /** Шаг магнитной сетки в пикселях GUI (4, 8 или 16). */
    public int gridStep = DEFAULT_GRID_STEP;

    /** Id активного профиля раскладки HUD. */
    public String activeProfile = ShOverlayProfile.PVP.id;

    /** Сохранённые раскладки трёх профилей (null в старом конфиге 0.0.1 — повод для миграции). */
    public Profiles profiles;

    /** Настройки главного меню (TitleScreen). */
    public MainMenu mainMenu = new MainMenu();

    /** Настройки интеграции с Iris Shaders (config/iris.properties). */
    public IrisShaders irisShaders = new IrisShaders();

    /** Настройки скрытия элементов ванильного интерфейса. */
    public InterfaceTweaks interfaceTweaks = new InterfaceTweaks();

    /** Служебный флаг миграции: в старом shoverlay.json не было блока mainMenu. */
    private transient boolean mainMenuMissingInFile;

    /** Запрет записи, если повреждённый конфиг не удалось сохранить в резервную копию. */
    private transient boolean saveDisabled;

    /** Настройки оформления главного меню. */
    public static final class MainMenu {
        public boolean enabled = false;
        public boolean leftAlignButtons = true;
        public boolean hideLogo = true;
        public boolean hideSplash = true;
        public boolean hideVersion = true;
        public boolean hideCopyright = true;
        public boolean hideRealms = true;
        public ShOverlayMainMenuBackground blockBackground = ShOverlayMainMenuBackground.RANDOM;

        public MainMenu copy() {
            MainMenu copy = new MainMenu();
            copy.copyFrom(this);
            return copy;
        }

        public MainMenu copyFrom(MainMenu other) {
            if (other == null) {
                return this;
            }
            enabled = other.enabled;
            leftAlignButtons = other.leftAlignButtons;
            hideLogo = other.hideLogo;
            hideSplash = other.hideSplash;
            hideVersion = other.hideVersion;
            hideCopyright = other.hideCopyright;
            hideRealms = other.hideRealms;
            blockBackground = other.blockBackground;
            return this;
        }
    }

    /** Настройки интеграции с Iris Shaders. */
    public static final class IrisShaders {
        public boolean autoApply = false;
        public boolean shadersEnabled = true;
        public String shaderPack = "";

        public IrisShaders copy() {
            IrisShaders copy = new IrisShaders();
            copy.copyFrom(this);
            return copy;
        }

        public IrisShaders copyFrom(IrisShaders other) {
            if (other == null) {
                return this;
            }
            autoApply = other.autoApply;
            shadersEnabled = other.shadersEnabled;
            shaderPack = other.shaderPack == null ? "" : other.shaderPack;
            return this;
        }
    }

    /** Настройки скрытия элементов ванильного интерфейса (по умолчанию выключены). */
    public static final class InterfaceTweaks {
        /** Скрывать кнопки «Собираемые данные...» и «Титры и атрибуции...» в настройках. */
        public boolean hideOptionsExtraButtons = false;
        /** Пропускать меню бэкапа при входе в мир (версия/экспериментальные настройки). */
        public boolean skipWorldBackupPrompt = false;
        /** Скрывать встроенные ресурспаки High Contrast и Programmer Art из «Доступных». */
        public boolean hideBuiltInResourcePacks = false;
        /** Убирать красную подсветку и подтверждение выбора несовместимых ресурспаков. */
        public boolean hideIncompatiblePackHighlight = false;
        /** Полностью отключать функцию диктора (Narrator) в Minecraft. */
        public boolean removeNarrator = false;

        public InterfaceTweaks copy() {
            InterfaceTweaks copy = new InterfaceTweaks();
            copy.copyFrom(this);
            return copy;
        }

        public InterfaceTweaks copyFrom(InterfaceTweaks other) {
            if (other == null) {
                return this;
            }
            hideOptionsExtraButtons = other.hideOptionsExtraButtons;
            skipWorldBackupPrompt = other.skipWorldBackupPrompt;
            hideBuiltInResourcePacks = other.hideBuiltInResourcePacks;
            hideIncompatiblePackHighlight = other.hideIncompatiblePackHighlight;
            removeNarrator = other.removeNarrator;
            return this;
        }
    }

    /** Настройки счётчиков предметов (отдельные от стиля FPS). */
    public static final class ItemCounters {
        public ShOverlayColor color = ShOverlayColor.WHITE;
        public int scalePercent = 100;
        public boolean shadow = true;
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

        public float scale() {
            return scalePercent / 100.0f;
        }

        public ItemCounters copy() {
            ItemCounters copy = new ItemCounters();
            copy.copyFrom(this);
            return copy;
        }

        public ItemCounters copyFrom(ItemCounters other) {
            if (other == null) {
                return this;
            }
            color = other.color;
            scalePercent = other.scalePercent;
            shadow = other.shadow;
            background = other.background;
            arrowsEnabled = other.arrowsEnabled;
            arrowsPosX = other.arrowsPosX;
            arrowsPosY = other.arrowsPosY;
            totemsEnabled = other.totemsEnabled;
            totemsPosX = other.totemsPosX;
            totemsPosY = other.totemsPosY;
            goldenApplesEnabled = other.goldenApplesEnabled;
            goldenApplesPosX = other.goldenApplesPosX;
            goldenApplesPosY = other.goldenApplesPosY;
            enchantedGoldenApplesEnabled = other.enchantedGoldenApplesEnabled;
            enchantedGoldenApplesPosX = other.enchantedGoldenApplesPosX;
            enchantedGoldenApplesPosY = other.enchantedGoldenApplesPosY;
            return this;
        }
    }

    /** Общий стиль текстовых HUD-виджетов CPS и Координат. */
    public static final class WidgetStyle {
        public ShOverlayColor color = ShOverlayColor.WHITE;
        public int scalePercent = 100;
        public boolean shadow = true;
        public boolean background = false;

        public float scale() {
            return scalePercent / 100.0f;
        }

        public WidgetStyle copy() {
            WidgetStyle copy = new WidgetStyle();
            copy.copyFrom(this);
            return copy;
        }

        public WidgetStyle copyFrom(WidgetStyle other) {
            if (other == null) {
                return this;
            }
            color = other.color;
            scalePercent = other.scalePercent;
            shadow = other.shadow;
            background = other.background;
            return this;
        }
    }

    /** Счётчик кликов в секунду (левая и правая кнопки мыши). */
    public static final class Cps {
        public boolean enabled = true;
        public double posX = DEFAULT_CPS_POS_X;
        public double posY = DEFAULT_CPS_POS_Y;
        public boolean showRightButton = true;

        public Cps copy() {
            Cps copy = new Cps();
            copy.copyFrom(this);
            return copy;
        }

        public Cps copyFrom(Cps other) {
            if (other == null) {
                return this;
            }
            enabled = other.enabled;
            posX = other.posX;
            posY = other.posY;
            showRightButton = other.showRightButton;
            return this;
        }
    }

    /** Координаты игрока и направление взгляда. */
    public static final class Coordinates {
        public boolean enabled = false;
        public double posX = DEFAULT_COORDINATES_POS_X;
        public double posY = DEFAULT_COORDINATES_POS_Y;
        public boolean showFacing = true;
        public boolean eightDirections = true;
        public boolean twoLines = false;

        public Coordinates copy() {
            Coordinates copy = new Coordinates();
            copy.copyFrom(this);
            return copy;
        }

        public Coordinates copyFrom(Coordinates other) {
            if (other == null) {
                return this;
            }
            enabled = other.enabled;
            posX = other.posX;
            posY = other.posY;
            showFacing = other.showFacing;
            eightDirections = other.eightDirections;
            twoLines = other.twoLines;
            return this;
        }
    }

    /** Три сохранённых профиля раскладки и видимости HUD. */
    public static final class Profiles {
        public LayoutProfile pvp;
        public LayoutProfile building;
        public LayoutProfile minimal;
    }

    /** Полный снимок HUD-настроек одного профиля. */
    public static final class LayoutProfile {
        public boolean enabled = true;
        public double posX = DEFAULT_POS_X;
        public double posY = DEFAULT_POS_Y;
        public boolean shadow = true;
        public boolean background = false;
        public boolean showLabel = true;
        public boolean compactLabels = true;
        public ShOverlayColor color = ShOverlayColor.WHITE;
        public int scalePercent = 100;
        public ItemCounters itemCounters = new ItemCounters();
        public Cps cps = new Cps();
        public Coordinates coordinates = new Coordinates();
        public WidgetStyle hudStyle = new WidgetStyle();

        public static LayoutProfile defaults(ShOverlayProfile profile) {
            LayoutProfile layout = new LayoutProfile();
            switch (profile) {
                case PVP -> {
                    // По умолчанию включены FPS, CPS и все счётчики предметов; координаты выключены.
                }
                case BUILDING -> {
                    layout.cps.enabled = false;
                    layout.coordinates.enabled = true;
                    layout.coordinates.showFacing = true;
                    layout.itemCounters.arrowsEnabled = false;
                    layout.itemCounters.totemsEnabled = false;
                    layout.itemCounters.goldenApplesEnabled = false;
                    layout.itemCounters.enchantedGoldenApplesEnabled = false;
                }
                case MINIMAL -> {
                    layout.enabled = true;
                    layout.posX = ShOverlayLayout.DEFAULT_MINIMAL_FPS_POS_X;
                    layout.posY = ShOverlayLayout.DEFAULT_MINIMAL_FPS_POS_Y;
                    layout.scalePercent = 75;
                    layout.showLabel = false;
                    layout.background = false;
                    layout.cps.enabled = false;
                    layout.coordinates.enabled = false;
                    layout.itemCounters.arrowsEnabled = false;
                    layout.itemCounters.totemsEnabled = false;
                    layout.itemCounters.goldenApplesEnabled = false;
                    layout.itemCounters.enchantedGoldenApplesEnabled = false;
                }
            }
            return layout;
        }

        public LayoutProfile copyFrom(ShOverlayConfig config) {
            enabled = config.enabled;
            posX = config.posX;
            posY = config.posY;
            shadow = config.shadow;
            background = config.background;
            showLabel = config.showLabel;
            compactLabels = config.compactLabels;
            color = config.color;
            scalePercent = config.scalePercent;
            itemCounters = config.counters().copy();
            cps = config.cps().copy();
            coordinates = config.coordinates().copy();
            hudStyle = config.hudStyle().copy();
            return this;
        }

        public void applyTo(ShOverlayConfig config) {
            config.enabled = enabled;
            config.posX = posX;
            config.posY = posY;
            config.shadow = shadow;
            config.background = background;
            config.showLabel = showLabel;
            config.compactLabels = compactLabels;
            config.color = color;
            config.scalePercent = scalePercent;
            config.itemCounters = itemCounters == null ? new ItemCounters() : itemCounters.copy();
            config.cps = cps == null ? new Cps() : cps.copy();
            config.coordinates = coordinates == null ? new Coordinates() : coordinates.copy();
            config.hudStyle = hudStyle == null ? new WidgetStyle() : hudStyle.copy();
        }
    }

    public static ShOverlayConfig get() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    /** Настройки главного меню (всегда не null). */
    public MainMenu mainMenu() {
        if (mainMenu == null) {
            mainMenu = new MainMenu();
        }
        return mainMenu;
    }

    /** Настройки интеграции с Iris Shaders (всегда не null). */
    public IrisShaders irisShaders() {
        if (irisShaders == null) {
            irisShaders = new IrisShaders();
        }
        return irisShaders;
    }

    /** Настройки скрытия элементов ванильного интерфейса (всегда не null). */
    public InterfaceTweaks interfaceTweaks() {
        if (interfaceTweaks == null) {
            interfaceTweaks = new InterfaceTweaks();
        }
        return interfaceTweaks;
    }

    /** Настройки счётчиков предметов (всегда не null). */
    public ItemCounters counters() {
        if (itemCounters == null) {
            itemCounters = new ItemCounters();
        }
        return itemCounters;
    }

    public Cps cps() {
        if (cps == null) {
            cps = new Cps();
        }
        return cps;
    }

    public Coordinates coordinates() {
        if (coordinates == null) {
            coordinates = new Coordinates();
        }
        return coordinates;
    }

    public WidgetStyle hudStyle() {
        if (hudStyle == null) {
            hudStyle = new WidgetStyle();
        }
        return hudStyle;
    }

    public ShOverlayProfile activeProfileEnum() {
        ShOverlayProfile profile = ShOverlayProfile.fromId(activeProfile);
        return profile == null ? ShOverlayProfile.PVP : profile;
    }

    public LayoutProfile profileData(ShOverlayProfile profile) {
        if (profiles == null || profile == null) {
            return null;
        }
        return switch (profile) {
            case PVP -> profiles.pvp;
            case BUILDING -> profiles.building;
            case MINIMAL -> profiles.minimal;
        };
    }

    private void setProfileData(ShOverlayProfile profile, LayoutProfile layout) {
        if (profiles == null) {
            profiles = new Profiles();
        }
        switch (profile) {
            case PVP -> profiles.pvp = layout;
            case BUILDING -> profiles.building = layout;
            case MINIMAL -> profiles.minimal = layout;
        }
    }

    /** Сохраняет текущие HUD-настройки в активный профиль. */
    public void captureActiveProfile() {
        if (profiles == null) {
            return;
        }
        ShOverlayProfile active = activeProfileEnum();
        LayoutProfile layout = profileData(active);
        if (layout == null) {
            layout = LayoutProfile.defaults(active);
        }
        layout.copyFrom(this);
        setProfileData(active, layout);
    }

    /** Загружает HUD-настройки указанного профиля в текущие поля. */
    public void applyProfile(ShOverlayProfile profile) {
        ShOverlayProfile target = profile == null ? ShOverlayProfile.PVP : profile;
        LayoutProfile layout = profileData(target);
        if (layout == null) {
            layout = LayoutProfile.defaults(target);
        }
        layout.applyTo(this);
    }

    /** Переключение профиля одним вызовом: сохраняет старый, применяет новый и пишет конфиг. */
    public void switchProfile(ShOverlayProfile profile) {
        ShOverlayProfile target = profile == null ? ShOverlayProfile.PVP : profile;
        if (target == activeProfileEnum() && profiles != null) {
            return;
        }
        captureActiveProfile();
        activeProfile = target.id;
        applyProfile(target);
        clamp();
        save();
    }

    /** Сбрасывает текущий профиль к стандартной раскладке и применяет его. */
    public void resetActiveProfile() {
        ShOverlayProfile active = activeProfileEnum();
        LayoutProfile defaults = LayoutProfile.defaults(active);
        setProfileData(active, defaults);
        activeProfile = active.id;
        applyProfile(active);
        clamp();
        save();
    }

    /** Сбрасывает позиции всех HUD-виджетов к стандартным позициям текущего профиля. */
    public void resetHudPositions() {
        LayoutProfile defaults = LayoutProfile.defaults(activeProfileEnum());
        posX = defaults.posX;
        posY = defaults.posY;
        ItemCounters counters = counters();
        ItemCounters defaultCounters = defaults.itemCounters;
        counters.arrowsPosX = defaultCounters.arrowsPosX;
        counters.arrowsPosY = defaultCounters.arrowsPosY;
        counters.totemsPosX = defaultCounters.totemsPosX;
        counters.totemsPosY = defaultCounters.totemsPosY;
        counters.goldenApplesPosX = defaultCounters.goldenApplesPosX;
        counters.goldenApplesPosY = defaultCounters.goldenApplesPosY;
        counters.enchantedGoldenApplesPosX = defaultCounters.enchantedGoldenApplesPosX;
        counters.enchantedGoldenApplesPosY = defaultCounters.enchantedGoldenApplesPosY;
        cps().posX = defaults.cps.posX;
        cps().posY = defaults.cps.posY;
        coordinates().posX = defaults.coordinates.posX;
        coordinates().posY = defaults.coordinates.posY;
        clamp();
        save();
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
    static final class LegacyConfig {
        Boolean enabled;
        Double posX;
        Double posY;
        Boolean shadow;
        Boolean background;
        Boolean showLabel;
        ShOverlayColor color;
        Integer scalePercent;
    }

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
            ShOverlayConfig cfg = readConfig(file);
            if (cfg != null) {
                boolean migrated = cfg.migrateLegacyProfiles();
                if (cfg.ensureMainMenuMigrated()) {
                    migrated = true;
                }
                cfg.clamp();
                if (migrated && canOverwrite) {
                    cfg.save();
                }
                return cfg;
            }
            canOverwrite = backupBrokenConfig();
        }

        Path legacyFile = legacyPath();
        LegacyConfig legacy = null;
        if (Files.exists(legacyFile)) {
            legacy = read(legacyFile, LegacyConfig.class);
        }
        ShOverlayConfig cfg = createFromLegacy(legacy);
        if (legacy != null) {
            ShOverlay.LOGGER.info("Migrated FPS settings from {} to {}", legacyFile.getFileName(), file.getFileName());
        }
        if (canOverwrite) {
            cfg.save();
        } else {
            cfg.saveDisabled = true;
            ShOverlay.LOGGER.warn("Using fallback settings in memory; {} was left untouched", file.getFileName());
        }
        return cfg;
    }

    /** Создаёт конфиг с дефолтными профилями и переносит в PvP поля старого fpsmod.json. */
    static ShOverlayConfig createFromLegacy(LegacyConfig legacy) {
        ShOverlayConfig cfg = new ShOverlayConfig();
        cfg.initDefaultProfiles();
        cfg.applyProfile(ShOverlayProfile.PVP);
        if (legacy != null) {
            applyLegacy(cfg, legacy);
        }
        cfg.clamp();
        if (legacy != null) {
            cfg.captureActiveProfile();
        }
        return cfg;
    }

    private static void applyLegacy(ShOverlayConfig cfg, LegacyConfig legacy) {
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
    }

    /**
     * Миграция старого конфига 0.0.1: если в файле ещё нет профилей, текущие
     * FPS/счётчики предметов сохраняются как профиль PvP, остальные профили
     * получают стандартные раскладки, а активным становится PvP.
     */
    boolean migrateLegacyProfiles() {
        boolean changed = false;
        if (profiles == null) {
            profiles = new Profiles();
            profiles.pvp = new LayoutProfile().copyFrom(this);
            profiles.building = LayoutProfile.defaults(ShOverlayProfile.BUILDING);
            profiles.minimal = LayoutProfile.defaults(ShOverlayProfile.MINIMAL);
            activeProfile = ShOverlayProfile.PVP.id;
            changed = true;
        } else {
            if (profiles.pvp == null) {
                profiles.pvp = LayoutProfile.defaults(ShOverlayProfile.PVP);
                changed = true;
            }
            if (profiles.building == null) {
                profiles.building = LayoutProfile.defaults(ShOverlayProfile.BUILDING);
                changed = true;
            }
            if (profiles.minimal == null) {
                profiles.minimal = LayoutProfile.defaults(ShOverlayProfile.MINIMAL);
                changed = true;
            }
        }
        if (ShOverlayProfile.fromId(activeProfile) == null) {
            activeProfile = ShOverlayProfile.PVP.id;
            changed = true;
        }
        if (mainMenu == null) {
            mainMenu = new MainMenu();
            changed = true;
        } else if (mainMenu.blockBackground == null) {
            mainMenu.blockBackground = ShOverlayMainMenuBackground.RANDOM;
            changed = true;
        }
        if (irisShaders == null) {
            irisShaders = new IrisShaders();
            changed = true;
        }
        if (interfaceTweaks == null) {
            interfaceTweaks = new InterfaceTweaks();
            changed = true;
        }
        return changed;
    }

    /** Добавляет блок mainMenu в старый конфиг (0.0.4 и раньше), где его ещё не было. */
    boolean ensureMainMenuMigrated() {
        if (!mainMenuMissingInFile) {
            return false;
        }
        if (mainMenu == null) {
            mainMenu = new MainMenu();
        }
        mainMenuMissingInFile = false;
        return true;
    }

    static ShOverlayConfig readConfig(Path path) {
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JsonElement element = JsonParser.parseReader(reader);
            if (element == null || !element.isJsonObject()) {
                return null;
            }
            ShOverlayConfig cfg = GSON.fromJson(element, ShOverlayConfig.class);
            if (cfg != null) {
                cfg.mainMenuMissingInFile = !element.getAsJsonObject().has("mainMenu");
            }
            return cfg;
        } catch (Exception e) {
            ShOverlay.LOGGER.warn("Failed to read {}, using defaults", path, e);
            return null;
        }
    }

    private void initDefaultProfiles() {
        profiles = new Profiles();
        profiles.pvp = LayoutProfile.defaults(ShOverlayProfile.PVP);
        profiles.building = LayoutProfile.defaults(ShOverlayProfile.BUILDING);
        profiles.minimal = LayoutProfile.defaults(ShOverlayProfile.MINIMAL);
        activeProfile = ShOverlayProfile.PVP.id;
    }

    private static boolean backupBrokenConfig() {
        Path current = path();
        Path backup = current.resolveSibling(current.getFileName() + ".broken-" + System.currentTimeMillis());
        try {
            Files.move(current, backup);
            ShOverlay.LOGGER.warn("Broken config {} moved to {}; defaults will be created", current.getFileName(), backup.getFileName());
            return true;
        } catch (IOException moveError) {
            try {
                Files.copy(current, backup);
                ShOverlay.LOGGER.warn("Broken config {} copied to {}; defaults will be created",
                        current.getFileName(), backup.getFileName());
                return true;
            } catch (IOException copyError) {
                moveError.addSuppressed(copyError);
                ShOverlay.LOGGER.warn("Failed to back up broken config {}", current, moveError);
                return false;
            }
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
        ShOverlayConfig defaults = new ShOverlayConfig();
        defaults.initDefaultProfiles();
        defaults.applyProfile(ShOverlayProfile.PVP);
        defaults.clamp();
        copyFrom(defaults);
        clamp();
    }

    private void copyFrom(ShOverlayConfig other) {
        enabled = other.enabled;
        posX = other.posX;
        posY = other.posY;
        shadow = other.shadow;
        background = other.background;
        showLabel = other.showLabel;
        compactLabels = other.compactLabels;
        durabilityTooltip = other.durabilityTooltip;
        autoHideFpsOnZakoOpt = other.autoHideFpsOnZakoOpt;
        hideHudOnOkZoomer = other.hideHudOnOkZoomer;
        hideHudOnZoomify = other.hideHudOnZoomify;
        nightVision = other.nightVision;
        color = other.color;
        scalePercent = other.scalePercent;
        itemCounters = other.counters().copy();
        cps = other.cps().copy();
        coordinates = other.coordinates().copy();
        hudStyle = other.hudStyle().copy();
        gridSnap = other.gridSnap;
        gridStep = other.gridStep;
        activeProfile = other.activeProfile;
        profiles = other.profiles;
        mainMenu = other.mainMenu().copy();
        irisShaders = other.irisShaders().copy();
        interfaceTweaks = other.interfaceTweaks().copy();
    }

    public void clamp() {
        posX = ShOverlayLayout.clampFraction(posX, DEFAULT_POS_X);
        posY = ShOverlayLayout.clampFraction(posY, DEFAULT_POS_Y);
        if (color == null) {
            color = ShOverlayColor.WHITE;
        }
        scalePercent = snapScale(scalePercent);

        clampItemCounters(counters());
        clampCps(cps());
        clampCoordinates(coordinates());
        clampStyle(hudStyle());

        gridStep = ShOverlayGridSnap.normalizeStep(gridStep);

        ShOverlayProfile active = ShOverlayProfile.fromId(activeProfile);
        activeProfile = (active == null ? ShOverlayProfile.PVP : active).id;

        MainMenu menu = mainMenu();
        if (menu.blockBackground == null) {
            menu.blockBackground = ShOverlayMainMenuBackground.RANDOM;
        }

        IrisShaders iris = irisShaders();
        if (iris.shaderPack == null) {
            iris.shaderPack = "";
        }

        interfaceTweaks();

        if (profiles != null) {
            if (profiles.pvp == null) {
                profiles.pvp = LayoutProfile.defaults(ShOverlayProfile.PVP);
            }
            if (profiles.building == null) {
                profiles.building = LayoutProfile.defaults(ShOverlayProfile.BUILDING);
            }
            if (profiles.minimal == null) {
                profiles.minimal = LayoutProfile.defaults(ShOverlayProfile.MINIMAL);
            }
            clampLayoutProfile(profiles.pvp);
            clampLayoutProfile(profiles.building);
            clampLayoutProfile(profiles.minimal);
        }
    }

    private static void clampItemCounters(ItemCounters counters) {
        if (counters.color == null) {
            counters.color = ShOverlayColor.WHITE;
        }
        counters.scalePercent = snapScale(counters.scalePercent);
        counters.arrowsPosX = ShOverlayLayout.clampFraction(counters.arrowsPosX, DEFAULT_COUNTER_POS_X);
        counters.arrowsPosY = ShOverlayLayout.clampFraction(counters.arrowsPosY, DEFAULT_ARROWS_POS_Y);
        counters.totemsPosX = ShOverlayLayout.clampFraction(counters.totemsPosX, DEFAULT_COUNTER_POS_X);
        counters.totemsPosY = ShOverlayLayout.clampFraction(counters.totemsPosY, DEFAULT_TOTEMS_POS_Y);
        counters.goldenApplesPosX = ShOverlayLayout.clampFraction(counters.goldenApplesPosX, DEFAULT_COUNTER_POS_X);
        counters.goldenApplesPosY = ShOverlayLayout.clampFraction(counters.goldenApplesPosY, DEFAULT_GOLDEN_APPLES_POS_Y);
        counters.enchantedGoldenApplesPosX = ShOverlayLayout.clampFraction(counters.enchantedGoldenApplesPosX, DEFAULT_COUNTER_POS_X);
        counters.enchantedGoldenApplesPosY = ShOverlayLayout.clampFraction(counters.enchantedGoldenApplesPosY, DEFAULT_ENCHANTED_GOLDEN_APPLES_POS_Y);
    }

    private static void clampCps(Cps cps) {
        cps.posX = ShOverlayLayout.clampFraction(cps.posX, DEFAULT_CPS_POS_X);
        cps.posY = ShOverlayLayout.clampFraction(cps.posY, DEFAULT_CPS_POS_Y);
    }

    private static void clampCoordinates(Coordinates coordinates) {
        coordinates.posX = ShOverlayLayout.clampFraction(coordinates.posX, DEFAULT_COORDINATES_POS_X);
        coordinates.posY = ShOverlayLayout.clampFraction(coordinates.posY, DEFAULT_COORDINATES_POS_Y);
    }

    private static void clampStyle(WidgetStyle style) {
        if (style.color == null) {
            style.color = ShOverlayColor.WHITE;
        }
        style.scalePercent = snapScale(style.scalePercent);
    }

    private void clampLayoutProfile(LayoutProfile layout) {
        layout.posX = ShOverlayLayout.clampFraction(layout.posX, DEFAULT_POS_X);
        layout.posY = ShOverlayLayout.clampFraction(layout.posY, DEFAULT_POS_Y);
        if (layout.color == null) {
            layout.color = ShOverlayColor.WHITE;
        }
        layout.scalePercent = snapScale(layout.scalePercent);
        if (layout.itemCounters == null) {
            layout.itemCounters = new ItemCounters();
        }
        if (layout.cps == null) {
            layout.cps = new Cps();
        }
        if (layout.coordinates == null) {
            layout.coordinates = new Coordinates();
        }
        if (layout.hudStyle == null) {
            layout.hudStyle = new WidgetStyle();
        }
        clampItemCounters(layout.itemCounters);
        clampCps(layout.cps);
        clampCoordinates(layout.coordinates);
        clampStyle(layout.hudStyle);
    }

    private static int snapScale(int percent) {
        return ShOverlayLayout.snapScale(percent);
    }

    public void save() {
        if (saveDisabled) {
            ShOverlay.LOGGER.warn("Saving skipped: broken config could not be backed up");
            return;
        }
        clamp();
        captureActiveProfile();
        // Атомарная запись: сначала во временный файл рядом, затем переименование поверх shoverlay.json.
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

    public static List<Integer> scaleOptions() {
        return ShOverlayLayout.scaleOptions();
    }

    /** Строки счётчика FPS с разделением метки и значения для двухцветной отрисовки. */
    public List<ShOverlayText.Line> fpsLines(int fps) {
        return ShOverlayText.fps(fps, showLabel, compactLabels);
    }

    /** Текст счётчика для указанного значения FPS. */
    public String formatText(int fps) {
        return ShOverlayText.plainText(fpsLines(fps));
    }

    /** Строки счётчика CPS: только ЛКМ или ЛКМ + ПКМ. */
    public List<ShOverlayText.Line> cpsLines(int leftCps, int rightCps) {
        return ShOverlayText.cps(leftCps, rightCps, cps().showRightButton, compactLabels);
    }

    /** Текст счётчика CPS: только ЛКМ или ЛКМ + ПКМ. */
    public String formatCps(int leftCps, int rightCps) {
        return ShOverlayText.plainText(cpsLines(leftCps, rightCps));
    }

    /** Строка координат XYZ в классическом формате (с двоеточием). */
    public static String formatXyz(int x, int y, int z) {
        return formatXyz(x, y, z, false);
    }

    /** Строка координат XYZ с учётом компактных подписей. */
    public static String formatXyz(int x, int y, int z, boolean compactLabels) {
        return ShOverlayText.xyzLine(x, y, z, compactLabels).plainText();
    }

    /** Строка направления взгляда по yaw в классическом формате (с двоеточием). */
    public static String formatFacing(double yaw, boolean eightDirections) {
        return formatFacing(yaw, eightDirections, false);
    }

    /** Строка направления взгляда по yaw с учётом компактных подписей. */
    public static String formatFacing(double yaw, boolean eightDirections, boolean compactLabels) {
        return ShOverlayText.facingLine(yaw, eightDirections, compactLabels).plainText();
    }

    /** Строки виджета координат с разделением меток и значений для двухцветной отрисовки. */
    public List<ShOverlayText.Line> coordinateTextLines(int x, int y, int z, double yaw) {
        Coordinates coords = coordinates();
        return ShOverlayText.coordinates(x, y, z, yaw,
                coords.showFacing, coords.eightDirections, coords.twoLines, compactLabels);
    }

    /** Строки виджета координат с учётом показа направления и формата в одну/две строки. */
    public List<String> coordinateLines(int x, int y, int z, double yaw) {
        return coordinateTextLines(x, y, z, yaw).stream().map(ShOverlayText.Line::plainText).toList();
    }

    /** X-координата левого края текста FPS. */
    public int textX(int guiWidth, int textWidth) {
        return positionX(posX, guiWidth, textWidth);
    }

    /** Y-координата верхнего края текста FPS. */
    public int textY(int guiHeight, int textHeight) {
        return positionY(posY, guiHeight, textHeight);
    }

    public int counterX(ShOverlayItemCounter counter, int guiWidth, int width) {
        return positionX(counterPosX(counter), guiWidth, width);
    }

    public int counterY(ShOverlayItemCounter counter, int guiHeight, int height) {
        return positionY(counterPosY(counter), guiHeight, height);
    }

    public int cpsX(int guiWidth, int width) {
        return positionX(cps().posX, guiWidth, width);
    }

    public int cpsY(int guiHeight, int height) {
        return positionY(cps().posY, guiHeight, height);
    }

    public int coordinatesX(int guiWidth, int width) {
        return positionX(coordinates().posX, guiWidth, width);
    }

    public int coordinatesY(int guiHeight, int height) {
        return positionY(coordinates().posY, guiHeight, height);
    }

    public static int positionX(double posX, int guiWidth, int width) {
        return ShOverlayLayout.positionX(posX, guiWidth, width);
    }

    public static int positionY(double posY, int guiHeight, int height) {
        return ShOverlayLayout.positionY(posY, guiHeight, height);
    }
}
