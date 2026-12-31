package com.shadowis.shoverlay.compat.fixture;

/**
 * Тестовая фикстура, повторяющая публичный API Kotlin-объекта Zoomify:
 * статическое поле {@code INSTANCE} и методы {@code getZooming()}/{@code getSecondaryZooming()}.
 */
public final class FakeZoomify {
    public static final FakeZoomify INSTANCE = new FakeZoomify();

    private boolean zooming;
    private boolean secondaryZooming;

    private FakeZoomify() {
    }

    public boolean getZooming() {
        return this.zooming;
    }

    public boolean getSecondaryZooming() {
        return this.secondaryZooming;
    }

    public void setZooming(boolean zooming) {
        this.zooming = zooming;
    }

    public void setSecondaryZooming(boolean secondaryZooming) {
        this.secondaryZooming = secondaryZooming;
    }
}
