package com.shadowis.shoverlay.compat;

import com.shadowis.shoverlay.ShOverlayConfig;
import com.shadowis.shoverlay.compat.fixture.FakeZoomify;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ZoomifyCompatTest {
    @Test
    void hidesHudOnlyWhenZoomHidingIsEnabledAndZoomifyIsZooming() {
        assertTrue(ZoomifyCompat.shouldHideHud(true, true));
        assertFalse(ZoomifyCompat.shouldHideHud(false, true));
        assertFalse(ZoomifyCompat.shouldHideHud(true, false));
        assertFalse(ZoomifyCompat.shouldHideHud(false, false));
    }

    @Test
    void reflectionDetectionIsSafeWhenZoomifyIsAbsent() {
        assertFalse(ZoomifyCompat.isZoomApiAvailable());
        assertFalse(ZoomifyCompat.isZooming());
        assertFalse(ZoomifyCompat.isHudHidden(true));
        assertFalse(ZoomifyCompat.isHudHidden(false));
    }

    @Test
    void configDefaultsToHidingHudOnZoomify() {
        assertTrue(new ShOverlayConfig().hideHudOnZoomify);
    }

    @Test
    void modIdAndVersionMatchZoomifyMetadata() {
        assertEquals("zoomify", ZoomifyCompat.MOD_ID);
        assertTrue(ZakoOptCompat.satisfiesMinimumVersion("2.15.2+1.21.11", ZoomifyCompat.MINIMUM_ZOOMIFY_VERSION));
        assertTrue(ZakoOptCompat.satisfiesMinimumVersion("2.16.0+1.21.11", ZoomifyCompat.MINIMUM_ZOOMIFY_VERSION));
        assertFalse(ZakoOptCompat.satisfiesMinimumVersion("2.14.9+1.21.11", ZoomifyCompat.MINIMUM_ZOOMIFY_VERSION));
        assertTrue(ZoomifyCompat.ZOOMIFY_CLASS_CANDIDATES.contains("dev.isxander.zoomify.Zoomify"));
    }

    @Test
    void bindingReadsPrimaryAndSecondaryZoomFlagsFromZoomifyApi() {
        ZoomifyCompat.Binding binding = ZoomifyCompat.probeBinding(
                ZoomifyCompat.class.getClassLoader(), FakeZoomify.class.getName());
        assertNotNull(binding);
        assertNull(ZoomifyCompat.probeBinding(
                ZoomifyCompat.class.getClassLoader(), "missing.package.Zoomify"));
        assertFalse(ZoomifyCompat.readZooming(null));

        FakeZoomify fake = FakeZoomify.INSTANCE;
        try {
            fake.setZooming(false);
            fake.setSecondaryZooming(false);
            assertFalse(ZoomifyCompat.readZooming(binding));

            fake.setZooming(true);
            assertTrue(ZoomifyCompat.readZooming(binding));

            fake.setZooming(false);
            fake.setSecondaryZooming(true);
            assertTrue(ZoomifyCompat.readZooming(binding));
        } finally {
            fake.setZooming(false);
            fake.setSecondaryZooming(false);
        }
    }
}
