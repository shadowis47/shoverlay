package com.shadowis.shoverlay;

/**
 * Пресеты графики ShOverlay: пять ступеней от абсолютного минимума до максимума.
 * Таблица значений без зависимостей от Minecraft/Fabric, чтобы её можно было проверить
 * обычными JUnit-тестами.
 * <p>
 * Применение к настройкам игры находится в {@link ShOverlayGraphics}.
 * Облака отключены во всех пресетах.
 */
public enum ShOverlayGraphicsPreset {
    MINIMAL("minimal", 2, 5, GraphicsMode.FAST, false, ParticleMode.MINIMAL, false, 0,
            Boolean.FALSE, 260, 0),
    LOW("low", 6, 5, GraphicsMode.FAST, false, ParticleMode.MINIMAL, false, 1,
            Boolean.FALSE, 260, 1),
    MEDIUM("medium", 12, 8, GraphicsMode.FANCY, true, ParticleMode.DECREASED, true, 2,
            Boolean.FALSE, 260, 2),
    HIGH("high", 16, 10, GraphicsMode.FANCY, true, ParticleMode.ALL, true, 4,
            Boolean.FALSE, 260, 3),
    MAX("max", 24, 16, GraphicsMode.FABULOUS, true, ParticleMode.ALL, true, 7,
            Boolean.FALSE, 260, 4);

    /** Уровень графики Minecraft (в 1.21.11 — GraphicsPreset). */
    public enum GraphicsMode {
        FAST, FANCY, FABULOUS
    }

    /** Режим частиц Minecraft (ParticleStatus). */
    public enum ParticleMode {
        MINIMAL, DECREASED, ALL
    }

    private final String id;
    private final int renderDistance;
    private final int simulationDistance;
    private final GraphicsMode graphicsMode;
    private final boolean ambientOcclusion;
    private final ParticleMode particles;
    private final boolean entityShadows;
    private final int biomeBlendRadius;
    private final Boolean enableVsync;
    private final Integer framerateLimit;
    private final int mipmapLevels;

    ShOverlayGraphicsPreset(String id, int renderDistance, int simulationDistance,
                           GraphicsMode graphicsMode, boolean ambientOcclusion,
                           ParticleMode particles, boolean entityShadows, int biomeBlendRadius,
                           Boolean enableVsync, Integer framerateLimit, int mipmapLevels) {
        this.id = id;
        this.renderDistance = renderDistance;
        this.simulationDistance = simulationDistance;
        this.graphicsMode = graphicsMode;
        this.ambientOcclusion = ambientOcclusion;
        this.particles = particles;
        this.entityShadows = entityShadows;
        this.biomeBlendRadius = biomeBlendRadius;
        this.enableVsync = enableVsync;
        this.framerateLimit = framerateLimit;
        this.mipmapLevels = mipmapLevels;
    }

    public String id() {
        return id;
    }

    public String translationKey() {
        return "shoverlay.graphics.preset." + id;
    }

    public String descriptionKey() {
        return "shoverlay.graphics.preset." + id + ".desc";
    }

    public int renderDistance() {
        return renderDistance;
    }

    public int simulationDistance() {
        return simulationDistance;
    }

    public GraphicsMode graphicsMode() {
        return graphicsMode;
    }

    public boolean ambientOcclusion() {
        return ambientOcclusion;
    }

    /** Облака выключены во всех пресетах. */
    public boolean cloudsEnabled() {
        return false;
    }

    public ParticleMode particles() {
        return particles;
    }

    public boolean entityShadows() {
        return entityShadows;
    }

    public int biomeBlendRadius() {
        return biomeBlendRadius;
    }

    /** Размер области сглаживания биомов: радиус 1 -> 3×3, радиус 7 -> 15×15. */
    public int biomeBlendSize() {
        return biomeBlendRadius * 2 + 1;
    }

    /** Желаемое значение V-Sync или {@code null}, если пресет его не меняет. */
    public Boolean enableVsync() {
        return enableVsync;
    }

    /** Желаемый лимит FPS или {@code null}, если пресет его не меняет. */
    public Integer framerateLimit() {
        return framerateLimit;
    }

    public int mipmapLevels() {
        return mipmapLevels;
    }

    /**
     * Проверяет совпадение всех параметров, которые ShOverlay задаёт пресету напрямую.
     * Чистая функция без зависимостей от Minecraft, чтобы её можно было проверить тестами.
     */
    public boolean matchesCore(int renderDistance, int simulationDistance, boolean ambientOcclusion,
                               boolean cloudsOff, ParticleMode particles, boolean entityShadows,
                               int biomeBlendRadius, int mipmapLevels,
                               boolean vsyncMatches, boolean framerateLimitMatches) {
        return this.renderDistance == renderDistance
                && this.simulationDistance == simulationDistance
                && this.ambientOcclusion == ambientOcclusion
                && cloudsOff
                && this.particles == particles
                && this.entityShadows == entityShadows
                && this.biomeBlendRadius == biomeBlendRadius
                && this.mipmapLevels == mipmapLevels
                && vsyncMatches
                && framerateLimitMatches;
    }
}
