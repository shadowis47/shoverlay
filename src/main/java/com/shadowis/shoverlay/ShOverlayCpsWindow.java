package com.shadowis.shoverlay;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Чистое скользящее окно подсчёта CPS: хранит временные метки кликов в миллисекундах
 * и считает, сколько из них попадает в последние {@code windowMillis} миллисекунд.
 * Не зависит от Minecraft и покрывается JUnit 5-тестами.
 */
public final class ShOverlayCpsWindow {
    public static final long DEFAULT_WINDOW_MILLIS = 1000L;

    private final long windowMillis;
    private final Deque<Long> clicks = new ArrayDeque<>();

    public ShOverlayCpsWindow() {
        this(DEFAULT_WINDOW_MILLIS);
    }

    public ShOverlayCpsWindow(long windowMillis) {
        if (windowMillis <= 0L) {
            throw new IllegalArgumentException("windowMillis must be positive");
        }
        this.windowMillis = windowMillis;
    }

    public long windowMillis() {
        return windowMillis;
    }

    /** Добавляет клик в момент времени {@code timestampMillis}. */
    public void record(long timestampMillis) {
        // Время должно идти не назад: защищает окно от случайных отрицательных сдвигов.
        if (!clicks.isEmpty() && timestampMillis < clicks.peekLast()) {
            timestampMillis = clicks.peekLast();
        }
        clicks.addLast(timestampMillis);
    }

    /**
     * Убирает устаревшие клики и возвращает количество кликов в окне
     * {@code (now - windowMillis, now]}.
     */
    public int count(long nowMillis) {
        long cutoff = nowMillis - windowMillis;
        while (!clicks.isEmpty() && clicks.peekFirst() <= cutoff) {
            clicks.removeFirst();
        }
        return clicks.size();
    }

    public void clear() {
        clicks.clear();
    }
}
