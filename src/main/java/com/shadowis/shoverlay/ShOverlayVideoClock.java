package com.shadowis.shoverlay;

/**
 * Монотонные часы показа видео, привязанные к {@code System.nanoTime()}.
 * Позиция считается как {@code baseMs + (nowNs - anchorNs) / 1_000_000},
 * поэтому она не накапливает ошибку от редких тиков и не зависит от FPS.
 * Чистый класс без зависимостей от Minecraft/Fabric, покрывается JUnit 5.
 */
public final class ShOverlayVideoClock {
    private long baseMs;
    private long anchorNs;
    private boolean running;

    /** Текущая сохранённая позиция в миллисекундах (без учёта хода часов). */
    public long positionMs() {
        return baseMs;
    }

    public boolean isRunning() {
        return running;
    }

    /** Устанавливает позицию и останавливает часы (перемотка/старт/конец). */
    public void setPosition(long positionMs) {
        this.baseMs = Math.max(0L, positionMs);
        this.anchorNs = 0L;
        this.running = false;
    }

    /** Запускает ход часов от текущей позиции; повторный вызов ничего не меняет. */
    public void start(long nowNs) {
        if (!running) {
            this.anchorNs = nowNs;
            this.running = true;
        }
    }

    /** Останавливает часы в текущей позиции и возвращает её. */
    public long pause(long nowNs) {
        if (running) {
            baseMs = positionAt(nowNs);
            anchorNs = 0L;
            running = false;
        }
        return baseMs;
    }

    /** Позиция на момент {@code nowNs} без изменения состояния часов. */
    public long positionAt(long nowNs) {
        if (!running) {
            return baseMs;
        }
        long elapsedNs = nowNs - anchorNs;
        if (elapsedNs <= 0L) {
            return baseMs;
        }
        return baseMs + elapsedNs / 1_000_000L;
    }
}
