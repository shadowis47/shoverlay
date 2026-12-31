package com.shadowis.shoverlay.compat;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppleSkinCompatTest {
    private static final class FakeFoodOverlayTextComponent {
    }

    @Test
    void modIdMatchesAppleSkinMetadata() {
        assertEquals("appleskin", AppleSkinCompat.MOD_ID);
        assertEquals("FoodOverlayTextComponent", AppleSkinCompat.FOOD_OVERLAY_CLASS_MARKER);
    }

    @Test
    void appleSkinAbsentInUnitTestEnvironment() {
        assertFalse(AppleSkinCompat.isLoaded());
        assertTrue(AppleSkinCompat.version().isEmpty());
    }

    @Test
    void detectsAppleSkinFoodOverlayLineByClassName() {
        assertFalse(AppleSkinCompat.isAppleSkinFoodLine(null));
        assertFalse(AppleSkinCompat.isAppleSkinFoodLine("plain line"));
        assertTrue(AppleSkinCompat.isAppleSkinFoodLine(new FakeFoodOverlayTextComponent()));
    }

    @Test
    void insertionIndexPlacesDurabilityBeforeFoodOverlayOrAtEnd() {
        List<String> lines = new ArrayList<>(List.of("line 1", "line 2", "FoodOverlayTextComponent", "line 4"));
        assertEquals(2, AppleSkinCompat.insertionIndex(lines, value -> value.contains("FoodOverlayTextComponent")));
        assertEquals(2, AppleSkinCompat.insertionIndex(
                List.of("line 1", "line 2"), value -> value.contains("FoodOverlayTextComponent")));
        assertEquals(0, AppleSkinCompat.insertionIndex(List.of(), value -> true));
        assertEquals(0, AppleSkinCompat.insertionIndex(null, value -> true));

        // Несколько строк FoodOverlay — вставка перед первой.
        List<String> multiple = List.of("a", "FoodOverlayTextComponent", "FoodOverlayTextComponent");
        assertEquals(1, AppleSkinCompat.insertionIndex(
                multiple, value -> value.equals("FoodOverlayTextComponent")));
        assertEquals(1, AppleSkinCompat.insertionIndexForLines(
                List.of("a", new FakeFoodOverlayTextComponent(), "b")));
        assertEquals(3, AppleSkinCompat.insertionIndexForLines(List.of("a", "b", "c")));
    }
}
