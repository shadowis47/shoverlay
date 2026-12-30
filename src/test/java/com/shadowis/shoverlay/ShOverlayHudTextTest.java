package com.shadowis.shoverlay;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShOverlayHudTextTest {
    @Test
    void compactLabelsFormatFpsWithoutColonAndKeepLabelMuted() {
        List<ShOverlayText.Line> labeled = ShOverlayText.fps(120, true, true);
        assertEquals(1, labeled.size());
        assertEquals("FPS 120", labeled.get(0).plainText());
        assertTrue(labeled.get(0).hasLabel());
        assertEquals(List.of(
                new ShOverlayText.Segment("FPS", ShOverlayText.Style.LABEL),
                new ShOverlayText.Segment(" ", ShOverlayText.Style.LABEL),
                new ShOverlayText.Segment("120", ShOverlayText.Style.VALUE)
        ), labeled.get(0).segments());

        List<ShOverlayText.Line> unlabeled = ShOverlayText.fps(120, false, true);
        assertEquals("120", unlabeled.get(0).plainText());
        assertFalse(unlabeled.get(0).hasLabel());
        assertEquals(List.of(new ShOverlayText.Segment("120", ShOverlayText.Style.VALUE)),
                unlabeled.get(0).segments());
    }

    @Test
    void classicLabelsUseColonWhenCompactLabelsAreOff() {
        assertEquals("FPS: 120", ShOverlayText.plainText(ShOverlayText.fps(120, true, false)));
        assertEquals("CPS: 12 | 8", ShOverlayText.plainText(ShOverlayText.cps(12, 8, true, false)));
        assertEquals("Ping: 24 ms", ShOverlayText.plainText(ShOverlayText.ping(24, false)));
        assertEquals("XYZ: 120, 64, -340", ShOverlayText.xyzLine(120, 64, -340, false).plainText());
        assertEquals("Facing: N", ShOverlayText.facingLine(180.0, true, false).plainText());
    }

    @Test
    void compactCpsPingAndCoordinatesUseSpaceAfterLabel() {
        assertEquals("CPS 12 | 8", ShOverlayText.plainText(ShOverlayText.cps(12, 8, true, true)));
        assertEquals("CPS 12", ShOverlayText.plainText(ShOverlayText.cps(12, 8, false, true)));
        assertEquals("Ping 24 ms", ShOverlayText.plainText(ShOverlayText.ping(24, true)));
        assertEquals("Ping 0 ms", ShOverlayText.plainText(ShOverlayText.ping(-7, true)));
        assertEquals("XYZ 120, 64, -340", ShOverlayText.xyzLine(120, 64, -340, true).plainText());
        assertEquals("Facing N", ShOverlayText.facingLine(180.0, true, true).plainText());
        assertEquals("Facing E", ShOverlayText.facingLine(270.0, true, true).plainText());
        assertEquals("Facing W", ShOverlayText.facingLine(90.0, false, true).plainText());
    }

    @Test
    void cpsSeparatorAndNumbersHaveDistinctStyles() {
        ShOverlayText.Line line = ShOverlayText.cps(12, 8, true, true).get(0);
        assertEquals(List.of(
                new ShOverlayText.Segment("CPS", ShOverlayText.Style.LABEL),
                new ShOverlayText.Segment(" ", ShOverlayText.Style.LABEL),
                new ShOverlayText.Segment("12", ShOverlayText.Style.VALUE),
                new ShOverlayText.Segment(" | ", ShOverlayText.Style.LABEL),
                new ShOverlayText.Segment("8", ShOverlayText.Style.VALUE)
        ), line.segments());
    }

    @Test
    void coordinatesCombineOrSplitLinesAndBothLabelsAreMuted() {
        List<ShOverlayText.Line> combined = ShOverlayText.coordinates(
                120, 64, -340, 180.0, true, true, false, true);
        assertEquals(1, combined.size());
        assertEquals("XYZ 120, 64, -340 | Facing N", combined.get(0).plainText());
        long labels = combined.get(0).segments().stream()
                .filter(segment -> segment.style() == ShOverlayText.Style.LABEL)
                .map(ShOverlayText.Segment::text)
                .filter(text -> text.equals("XYZ") || text.equals("Facing"))
                .count();
        assertEquals(2, labels);

        List<ShOverlayText.Line> split = ShOverlayText.coordinates(
                120, 64, -340, 180.0, true, true, true, true);
        assertEquals(2, split.size());
        assertEquals("XYZ 120, 64, -340", split.get(0).plainText());
        assertEquals("Facing N", split.get(1).plainText());

        List<ShOverlayText.Line> noFacing = ShOverlayText.coordinates(
                120, 64, -340, 180.0, false, true, false, false);
        assertEquals(1, noFacing.size());
        assertEquals("XYZ: 120, 64, -340", noFacing.get(0).plainText());

        List<ShOverlayText.Line> classic = ShOverlayText.coordinates(
                120, 64, -340, 180.0, true, true, false, false);
        assertEquals("XYZ: 120, 64, -340 | Facing: N", classic.get(0).plainText());
    }

    @Test
    void labelColorUsesMutedGrayButKeepsAlphaForDimmedPreview() {
        assertEquals(0xFFA0A0A0, ShOverlayText.labelColor(0xFFFF5555));
        assertEquals(0xFFA0A0A0, ShOverlayText.labelColor(0xFF55FF55));
        assertEquals(0x66A0A0A0, ShOverlayText.labelColor(0x66FF5555));
        assertEquals(0x00A0A0A0, ShOverlayText.labelColor(0x00FFFFFF));
    }

    @Test
    void configDefaultsToCompactLabelsAndStoresItPerProfile() {
        ShOverlayConfig config = new ShOverlayConfig();
        assertTrue(config.compactLabels);
        assertEquals("FPS 120", config.formatText(120));
        assertEquals("CPS 12 | 8", config.formatCps(12, 8));
        assertEquals("Ping 24 ms", config.formatPing(24));
        assertEquals(List.of("XYZ 120, 64, -340 | Facing N"),
                config.coordinateLines(120, 64, -340, 180.0));

        config.coordinates().twoLines = true;
        assertEquals(List.of("XYZ 120, 64, -340", "Facing N"),
                config.coordinateLines(120, 64, -340, 180.0));

        config.compactLabels = false;
        assertEquals("FPS: 120", config.formatText(120));
        assertEquals(List.of("XYZ: 120, 64, -340", "Facing: N"),
                config.coordinateLines(120, 64, -340, 180.0));

        ShOverlayConfig.LayoutProfile profile = new ShOverlayConfig.LayoutProfile();
        assertTrue(profile.compactLabels);
        ShOverlayConfig.LayoutProfile snapshot = new ShOverlayConfig.LayoutProfile().copyFrom(config);
        assertFalse(snapshot.compactLabels);
        config.compactLabels = true;
        snapshot.applyTo(config);
        assertFalse(config.compactLabels);
    }

    @Test
    void legacyStaticFormattersKeepColonFormatAndProvideCompactOverloads() {
        assertEquals("XYZ: 1, 2, 3", ShOverlayConfig.formatXyz(1, 2, 3));
        assertEquals("XYZ 1, 2, 3", ShOverlayConfig.formatXyz(1, 2, 3, true));
        assertEquals("Facing: N", ShOverlayConfig.formatFacing(180.0, true));
        assertEquals("Facing N", ShOverlayConfig.formatFacing(180.0, true, true));
    }
}
