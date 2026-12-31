package com.shadowis.shoverlay.compat;

import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OptimizationStackCompatTest {
    @Test
    void containsFullVerifiedOptimizationStack() {
        Set<String> ids = OptimizationStackCompat.INTEGRATIONS.stream()
                .map(OptimizationStackCompat.Integration::modId)
                .collect(Collectors.toSet());
        assertEquals(Set.of(
                "sodium",
                "lithium",
                "ferritecore",
                "entityculling",
                "zakoopt",
                "immediatelyfast",
                "modmenu",
                "placeholder-api",
                "ok_zoomer",
                "zoomify",
                "appleskin",
                "iris",
                "xaerominimap",
                "resourcify",
                "jei",
                "mezzconfig",
                "fabric-language-kotlin"), ids);
    }

    @Test
    void declaresTestedMinimumVersions() {
        assertEquals("0.8.15", minimumVersion("sodium"));
        assertEquals("0.21.4", minimumVersion("lithium"));
        assertEquals("8.2.0", minimumVersion("ferritecore"));
        assertEquals("1.12.3", minimumVersion("entityculling"));
        assertEquals("2.1.12", minimumVersion("zakoopt"));
        assertEquals("1.14.5", minimumVersion("immediatelyfast"));
        assertEquals("17.1.0", minimumVersion("modmenu"));
        assertEquals("2.8.2", minimumVersion("placeholder-api"));
        assertEquals("16.0.0", minimumVersion("ok_zoomer"));
        assertEquals("2.15.2", minimumVersion("zoomify"));
        assertEquals("Zoomify", displayName("zoomify"));
        assertEquals("3.0.8", minimumVersion("appleskin"));
        assertEquals("AppleSkin", displayName("appleskin"));
        assertEquals("1.10.8", minimumVersion("iris"));
        assertEquals("Iris Shaders", displayName("iris"));
        assertEquals("26.6.2", minimumVersion("xaerominimap"));
        assertEquals("Xaero's Minimap", displayName("xaerominimap"));
        assertEquals("*", minimumVersion("resourcify"));
        assertEquals("Resourcify", displayName("resourcify"));
        assertEquals("27.55.0.122", minimumVersion("jei"));
        assertEquals("Just Enough Items", displayName("jei"));
        assertEquals("*", minimumVersion("mezzconfig"));
        assertEquals("MezzConfig", displayName("mezzconfig"));
        assertEquals("*", minimumVersion("fabric-language-kotlin"));
        assertEquals("Fabric Language Kotlin", displayName("fabric-language-kotlin"));
    }

    private static String minimumVersion(String modId) {
        return OptimizationStackCompat.INTEGRATIONS.stream()
                .filter(integration -> integration.modId().equals(modId))
                .map(OptimizationStackCompat.Integration::minimumVersion)
                .findFirst()
                .orElseThrow();
    }

    private static String displayName(String modId) {
        return OptimizationStackCompat.INTEGRATIONS.stream()
                .filter(integration -> integration.modId().equals(modId))
                .map(OptimizationStackCompat.Integration::displayName)
                .findFirst()
                .orElseThrow();
    }
}
