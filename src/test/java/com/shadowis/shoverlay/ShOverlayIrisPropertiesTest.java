package com.shadowis.shoverlay;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShOverlayIrisPropertiesTest {
    private static final String SAMPLE = """
            #This file stores configuration options for Iris, such as the currently active shaderpack
            #Fri Jan 01 12:54:15 MSK 2027
            allowUnknownShaders=false
            colorSpace=SRGB
            enableShaders=true
            maxShadowRenderDistance=32
            shaderPack=photon_v1.4.zip
            """;

    @Test
    void updatesExistingKeysAndPreservesCommentsAndOtherKeys() {
        String result = ShOverlayIrisProperties.withSettings(SAMPLE, false, "complementary.zip");
        assertTrue(result.contains("enableShaders=false"));
        assertTrue(result.contains("shaderPack=complementary.zip"));
        assertTrue(result.contains("#This file stores configuration options for Iris"));
        assertTrue(result.contains("allowUnknownShaders=false"));
        assertTrue(result.contains("colorSpace=SRGB"));
        assertTrue(result.contains("maxShadowRenderDistance=32"));
        assertFalse(result.contains("photon_v1.4.zip"));
        assertFalse(result.contains("enableShaders=true"));
    }

    @Test
    void blankShaderPackLeavesExistingShaderPackUntouched() {
        String result = ShOverlayIrisProperties.withSettings(SAMPLE, true, "");
        assertTrue(result.contains("shaderPack=photon_v1.4.zip"));
        assertTrue(result.contains("enableShaders=true"));
    }

    @Test
    void appendsMissingKeys() {
        String input = "#Iris\ncolorSpace=SRGB\n";
        String result = ShOverlayIrisProperties.withSettings(input, true, "photon_v1.4.zip");
        assertEquals("#Iris\ncolorSpace=SRGB\nenableShaders=true\nshaderPack=photon_v1.4.zip\n", result);
    }

    @Test
    void createsPropertiesFromEmptyText() {
        assertEquals("enableShaders=false\nshaderPack=photon_v1.4.zip\n",
                ShOverlayIrisProperties.withSettings("", false, "photon_v1.4.zip"));
        assertEquals("enableShaders=true\n",
                ShOverlayIrisProperties.withSettings(null, true, null));
    }

    @Test
    void preservesCrlfLineEndings() {
        String input = "#Iris\r\nenableShaders=true\r\nshaderPack=pack.zip\r\n";
        String result = ShOverlayIrisProperties.withSettings(input, false, "pack2.zip");
        assertEquals("#Iris\r\nenableShaders=false\r\nshaderPack=pack2.zip\r\n", result);
    }
}
