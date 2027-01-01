package com.shadowis.shoverlay;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShOverlayXaeroProfileTest {
    @Test
    void replacesExistingCurrentProfileAndKeepsOtherLines() {
        String input = "current_profile = default\nupdate_notifications = false\n"
                + "allow_wrong_world_teleport = false\n";
        String result = ShOverlayXaeroProfile.withCurrentProfile(input, "shadowis");
        assertEquals("current_profile = shadowis\nupdate_notifications = false\n"
                + "allow_wrong_world_teleport = false\n", result);
        assertFalse(result.contains("default"));
    }

    @Test
    void preservesCrlfLineEndingsAndTrailingNewline() {
        String input = "current_profile = default\r\nignored_update = 0\r\n";
        String result = ShOverlayXaeroProfile.withCurrentProfile(input, "shadowis");
        assertEquals("current_profile = shadowis\r\nignored_update = 0\r\n", result);
    }

    @Test
    void appendsCurrentProfileWhenMissing() {
        String input = "update_notifications = false\nignored_update = 0";
        String result = ShOverlayXaeroProfile.withCurrentProfile(input, "shadowis");
        assertEquals("update_notifications = false\nignored_update = 0\ncurrent_profile = shadowis", result);
        assertTrue(result.endsWith("current_profile = shadowis"));
    }

    @Test
    void createsClientConfigFromEmptyText() {
        assertEquals("current_profile = shadowis\n",
                ShOverlayXaeroProfile.withCurrentProfile("", "shadowis"));
        assertEquals("current_profile = shadowis\n",
                ShOverlayXaeroProfile.withCurrentProfile(null, " shadowis "));
    }

    @Test
    void replacesOnlyFirstMatchingLineAndKeepsComments() {
        String input = "# comment\nprofile_name = Shadowis\n  current_profile = old  \ncurrent_profile = second\n";
        String result = ShOverlayXaeroProfile.withCurrentProfile(input, "shadowis");
        assertEquals("# comment\nprofile_name = Shadowis\ncurrent_profile = shadowis\ncurrent_profile = second\n", result);
    }
}
