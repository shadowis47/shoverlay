package com.shadowis.shoverlay;

import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShOverlayReferenceTest {
    @Test
    void normalizeSourceTrimsQuotesAndFileUri() {
        assertEquals("", ShOverlayReference.normalizeSource(null));
        assertEquals("", ShOverlayReference.normalizeSource("   "));
        assertEquals("C:\\refs\\a.png", ShOverlayReference.normalizeSource("  \"C:\\refs\\a.png\"  "));
        assertEquals("/tmp/a b.png", ShOverlayReference.normalizeSource("'/tmp/a b.png'"));
        String fileUri = ShOverlayReference.normalizeSource("file:///C:/refs/pin.jpg");
        assertFalse(fileUri.startsWith("file:"));
        assertTrue(fileUri.endsWith("pin.jpg"));
    }

    @Test
    void classifySupportsLocalImagesVideosAndRemoteSources() {
        assertEquals(ShOverlayReference.SourceKind.NONE, ShOverlayReference.classify(""));
        assertEquals(ShOverlayReference.SourceKind.NONE, ShOverlayReference.classify("  "));
        assertEquals(ShOverlayReference.SourceKind.LOCAL_IMAGE, ShOverlayReference.classify("C:\\a\\ref.PNG"));
        assertEquals(ShOverlayReference.SourceKind.LOCAL_IMAGE, ShOverlayReference.classify("C:\\a\\ref.jpeg"));
        assertEquals(ShOverlayReference.SourceKind.LOCAL_IMAGE, ShOverlayReference.classify("C:\\a\\ref.gif"));
        assertEquals(ShOverlayReference.SourceKind.LOCAL_VIDEO, ShOverlayReference.classify("C:\\a\\clip.mp4"));
        assertEquals(ShOverlayReference.SourceKind.LOCAL_VIDEO, ShOverlayReference.classify("C:\\a\\clip.mov"));
        assertEquals(ShOverlayReference.SourceKind.LOCAL_VIDEO, ShOverlayReference.classify("C:\\a\\clip.m4v"));
        assertEquals(ShOverlayReference.SourceKind.UNSUPPORTED, ShOverlayReference.classify("C:\\a\\clip.mkv"));
        assertEquals(ShOverlayReference.SourceKind.UNSUPPORTED, ShOverlayReference.classify("C:\\a\\clip.webm"));
        assertEquals(ShOverlayReference.SourceKind.UNSUPPORTED, ShOverlayReference.classify("C:\\a\\ref.webp"));
        assertEquals(ShOverlayReference.SourceKind.UNSUPPORTED, ShOverlayReference.classify("C:\\a\\notes.txt"));
        assertEquals(ShOverlayReference.SourceKind.REMOTE_IMAGE,
                ShOverlayReference.classify("https://i.pinimg.com/a/b.jpg?width=736"));
        assertEquals(ShOverlayReference.SourceKind.REMOTE_IMAGE,
                ShOverlayReference.classify("http://example.com/a.gif#fragment"));
        assertEquals(ShOverlayReference.SourceKind.REMOTE_VIDEO,
                ShOverlayReference.classify("https://example.com/video.mp4"));
        assertEquals(ShOverlayReference.SourceKind.REMOTE_PAGE,
                ShOverlayReference.classify("https://www.pinterest.com/pin/123456789/"));
        assertEquals(ShOverlayReference.SourceKind.REMOTE_PAGE,
                ShOverlayReference.classify("https://pin.it/abc"));
    }

    @Test
    void pinterestHostsAreDetected() {
        assertTrue(ShOverlayReference.isPinterestUrl("https://www.pinterest.com/pin/1/"));
        assertTrue(ShOverlayReference.isPinterestUrl("https://ru.pinterest.com/pin/1/"));
        assertTrue(ShOverlayReference.isPinterestUrl("https://pin.it/abc"));
        assertTrue(ShOverlayReference.isPinterestUrl("https://pinterest.co.uk/pin/1/"));
        assertFalse(ShOverlayReference.isPinterestUrl("https://notpinterest.com/pin/1/"));
        assertFalse(ShOverlayReference.isPinterestUrl("https://example.com/pinterest.com"));
        assertFalse(ShOverlayReference.isPinterestUrl("C:\\pinterest\\a.png"));
    }

    @Test
    void extractOgImageHandlesAttributeOrderQuotesAndEntities() {
        String html = "<html><head>"
                + "<meta content=\"https://i.pinimg.com/originals/a/b.jpg?x=1&amp;y=2\" property=\"og:image\">"
                + "</head></html>";
        assertEquals("https://i.pinimg.com/originals/a/b.jpg?x=1&y=2",
                ShOverlayReference.extractOgImage(html));

        String singleQuotes = "<meta property='og:image' content='https://example.com/pic.png'/>";
        assertEquals("https://example.com/pic.png", ShOverlayReference.extractOgImage(singleQuotes));

        String escapedSlashes = "<meta property=\"og:image\" content=\"https:\\/\\/example.com\\/a.png\">";
        assertEquals("https://example.com/a.png", ShOverlayReference.extractOgImage(escapedSlashes));
    }

    @Test
    void extractOgImageResolvesRelativeUrlsAndFallsBack() {
        String protocolRelative = "<meta property=\"og:image\" content=\"//i.pinimg.com/x.jpg\">";
        assertEquals("https://i.pinimg.com/x.jpg", ShOverlayReference.extractOgImage(protocolRelative));

        String relative = "<meta property=\"og:image\" content=\"/images/x.jpg\">";
        assertEquals("https://www.pinterest.com/images/x.jpg", ShOverlayReference.extractOgImage(relative));

        String secureFallback = "<meta property=\"og:image:secure_url\" content=\"https://i.pinimg.com/s.jpg\">"
                + "<meta name=\"twitter:image\" content=\"https://i.pinimg.com/t.jpg\">";
        assertEquals("https://i.pinimg.com/s.jpg", ShOverlayReference.extractOgImage(secureFallback));

        String twitterOnly = "<meta name=\"twitter:image\" content=\"https://i.pinimg.com/t.jpg\">";
        assertEquals("https://i.pinimg.com/t.jpg", ShOverlayReference.extractOgImage(twitterOnly));

        assertNull(ShOverlayReference.extractOgImage("<html><head><title>no image</title></head></html>"));
        assertNull(ShOverlayReference.extractOgImage(""));
        assertNull(ShOverlayReference.extractOgImage(null));
    }

    @Test
    void sniffsImageFormatsBySignature() {
        assertEquals(ShOverlayReference.ImageFormat.PNG, ShOverlayReference.sniffImageFormat(
                new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0}));
        assertEquals(ShOverlayReference.ImageFormat.JPEG, ShOverlayReference.sniffImageFormat(
                new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0}));
        assertEquals(ShOverlayReference.ImageFormat.GIF, ShOverlayReference.sniffImageFormat(
                "GIF89a".getBytes()));
        assertEquals(ShOverlayReference.ImageFormat.GIF, ShOverlayReference.sniffImageFormat(
                "GIF87a".getBytes()));
        assertEquals(ShOverlayReference.ImageFormat.WEBP, ShOverlayReference.sniffImageFormat(
                "RIFF1234WEBP".getBytes()));
        assertEquals(ShOverlayReference.ImageFormat.UNKNOWN, ShOverlayReference.sniffImageFormat(
                "GIF88a".getBytes()));
        assertEquals(ShOverlayReference.ImageFormat.UNKNOWN, ShOverlayReference.sniffImageFormat(
                new byte[]{(byte) 0x89, 'P', 'N'}));
        assertEquals(ShOverlayReference.ImageFormat.UNKNOWN, ShOverlayReference.sniffImageFormat((byte[]) null));
        assertEquals(ShOverlayReference.ImageFormat.UNKNOWN,
                ShOverlayReference.sniffImageFormat(new byte[0], 0));
    }

    @Test
    void cacheFileNameUsesSha256OfNormalizedSource() {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                ShOverlayReference.sha256Hex("abc"));
        String expected = ShOverlayReference.sha256Hex("https://example.com/a.png")
                + ShOverlayReference.CACHE_EXTENSION;
        assertEquals(expected, ShOverlayReference.cacheFileName("https://example.com/a.png"));
        assertEquals(expected, ShOverlayReference.cacheFileName("  \"https://example.com/a.png\"  "));
        assertEquals(ShOverlayReference.sha256Hex(""), ShOverlayReference.sha256Hex(null));
    }

    @Test
    void containAndShrinkSizeHelpersPreserveAspectRatio() {
        assertArrayEquals(new int[]{0, 0}, ShOverlayReference.containSize(0, 10, 10, 10));
        assertArrayEquals(new int[]{0, 0}, ShOverlayReference.containSize(10, 10, 0, 10));
        assertArrayEquals(new int[]{400, 200}, ShOverlayReference.containSize(1000, 500, 400, 300));
        assertArrayEquals(new int[]{100, 400}, ShOverlayReference.containSize(100, 400, 400, 400));
        assertArrayEquals(new int[]{400, 100}, ShOverlayReference.containSize(200, 50, 400, 400));

        assertArrayEquals(new int[]{100, 50}, ShOverlayReference.shrinkToFit(100, 50, 400, 400));
        assertArrayEquals(new int[]{400, 200}, ShOverlayReference.shrinkToFit(1000, 500, 400, 400));
        assertArrayEquals(new int[]{200, 400}, ShOverlayReference.shrinkToFit(1000, 2000, 400, 400));
    }

    @Test
    void displaySizeFitsHalfScreenThenAppliesScale() {
        assertArrayEquals(new int[]{400, 200},
                ShOverlayReference.displaySize(1000, 500, 800, 600, 100));
        assertArrayEquals(new int[]{200, 100},
                ShOverlayReference.displaySize(1000, 500, 800, 600, 50));
        assertArrayEquals(new int[]{800, 400},
                ShOverlayReference.displaySize(1000, 500, 800, 600, 200));
        assertArrayEquals(new int[]{40, 16},
                ShOverlayReference.displaySize(1000, 400, 800, 600, 10));
    }

    @Test
    void scaleOpacityAndSeekValuesSnapAndClamp() {
        assertEquals(10, ShOverlayReference.snapScalePercent(-50));
        assertEquals(10, ShOverlayReference.snapScalePercent(10));
        assertEquals(105, ShOverlayReference.snapScalePercent(104));
        assertEquals(110, ShOverlayReference.snapScalePercent(108));
        assertEquals(200, ShOverlayReference.snapScalePercent(999));

        assertEquals(10, ShOverlayReference.snapOpacityPercent(0));
        assertEquals(45, ShOverlayReference.snapOpacityPercent(44));
        assertEquals(100, ShOverlayReference.snapOpacityPercent(100));
        assertEquals(100, ShOverlayReference.snapOpacityPercent(250));

        assertEquals(0L, ShOverlayReference.seekMs(0L, 0.5));
        assertEquals(0L, ShOverlayReference.seekMs(10_000L, -1.0));
        assertEquals(5_000L, ShOverlayReference.seekMs(10_000L, 0.5));
        assertEquals(9_999L, ShOverlayReference.seekMs(10_000L, 1.0));
        assertEquals(9_999L, ShOverlayReference.seekMs(10_000L, 5.0));
    }

    @Test
    void firstSupportedFilePicksFirstImageOrVideo() {
        assertEquals("", ShOverlayReference.firstSupportedFile(null));
        assertEquals("", ShOverlayReference.firstSupportedFile(List.of()));
        assertEquals("", ShOverlayReference.firstSupportedFile(List.of(Path.of("notes.txt"))));
        assertEquals("C:\\refs\\a.mp4", ShOverlayReference.firstSupportedFile(List.of(
                Path.of("notes.txt"), Path.of("C:\\refs\\a.mp4"), Path.of("C:\\refs\\b.png"))));
        assertEquals("C:\\refs\\b.png", ShOverlayReference.firstSupportedFile(List.of(
                Path.of("C:\\refs\\nope.webp"), Path.of("C:\\refs\\b.png"))));
        assertTrue(ShOverlayReference.isSupportedLocalFile(Path.of("C:\\refs\\a.GIF")));
        assertFalse(ShOverlayReference.isSupportedLocalFile(Path.of("C:\\refs\\a.webp")));
        assertNotNull(ShOverlayReference.firstSupportedFile(List.of(Path.of("C:\\refs\\a.jpg"))));

        List<Path> mixed = List.of(Path.of("C:\\refs\\a.mp4"), Path.of("C:\\refs\\b.png"));
        assertEquals("C:\\refs\\b.png", ShOverlayReference.firstSupportedFile(mixed, false));
        assertEquals("C:\\refs\\a.mp4", ShOverlayReference.firstSupportedFile(mixed, true));
        assertEquals("", ShOverlayReference.firstSupportedFile(
                List.of(Path.of("C:\\refs\\a.mp4")), false));
        assertEquals("", ShOverlayReference.firstSupportedFile(
                List.of(Path.of("C:\\refs\\b.png")), true));
    }

    @Test
    void clampGainAndPcmScalingFollowMasterVolume() {
        assertEquals(0.0f, ShOverlayReference.clampGain(-1.0f));
        assertEquals(0.0f, ShOverlayReference.clampGain(Float.NaN));
        assertEquals(0.5f, ShOverlayReference.clampGain(0.5f));
        assertEquals(1.0f, ShOverlayReference.clampGain(2.0f));

        byte[] data = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN)
                .putShort((short) 1000).putShort((short) -1000)
                .putShort((short) 32767).putShort((short) -32768)
                .array();
        float target = ShOverlayReference.applyPcmGain(data, 0, data.length,
                16, true, false, 2, 0.5f, 0.5f);
        assertEquals(0.5f, target);
        ByteBuffer out = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
        assertEquals(500, out.getShort());
        assertEquals(-500, out.getShort());
        assertEquals(16384, out.getShort());
        assertEquals(-16384, out.getShort());

        byte[] bigEndian = ByteBuffer.allocate(2).order(ByteOrder.BIG_ENDIAN)
                .putShort((short) 2000).array();
        ShOverlayReference.applyPcmGain(bigEndian, 0, bigEndian.length,
                16, true, true, 1, 0.5f, 0.5f);
        assertEquals(1000, ByteBuffer.wrap(bigEndian).order(ByteOrder.BIG_ENDIAN).getShort());

        byte[] ramp = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN)
                .putShort((short) 1000).putShort((short) 1000).array();
        ShOverlayReference.applyPcmGain(ramp, 0, ramp.length,
                16, true, false, 1, 0.0f, 1.0f);
        ByteBuffer rampOut = ByteBuffer.wrap(ramp).order(ByteOrder.LITTLE_ENDIAN);
        assertEquals(0, rampOut.getShort());
        assertEquals(1000, rampOut.getShort());

        byte[] muted = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN)
                .putShort((short) 1234).putShort((short) -1234).array();
        ShOverlayReference.applyPcmGain(muted, 0, muted.length,
                16, true, false, 1, 0.0f, 0.0f);
        assertEquals(0, ByteBuffer.wrap(muted).order(ByteOrder.LITTLE_ENDIAN).getShort());
        assertEquals(0, ByteBuffer.wrap(muted).order(ByteOrder.LITTLE_ENDIAN).getShort(2));

        byte[] full = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN)
                .putShort((short) -777).array();
        ShOverlayReference.applyPcmGain(full, 0, full.length,
                16, true, false, 1, 1.0f, 1.0f);
        assertEquals(-777, ByteBuffer.wrap(full).order(ByteOrder.LITTLE_ENDIAN).getShort());

        byte[] unsigned8 = new byte[]{(byte) 128, (byte) 228};
        ShOverlayReference.applyPcmGain(unsigned8, 0, unsigned8.length,
                8, false, false, 1, 0.5f, 0.5f);
        assertEquals(128, unsigned8[0] & 0xFF);
        assertEquals(178, unsigned8[1] & 0xFF);
    }

    @Test
    void musicMuteOnlyAppliesWhileVideoIsShown() {
        assertFalse(ShOverlayReference.shouldMuteMusicForVideo(false, true, false));
        assertFalse(ShOverlayReference.shouldMuteMusicForVideo(false, false, true));
        assertTrue(ShOverlayReference.shouldMuteMusicForVideo(true, true, false));
        assertTrue(ShOverlayReference.shouldMuteMusicForVideo(true, false, true));
        assertTrue(ShOverlayReference.shouldMuteMusicForVideo(true, true, true));
        assertFalse(ShOverlayReference.shouldMuteMusicForVideo(true, false, false));
    }

    @Test
    void webpExtensionDetectionCoversLocalPathsAndUrls() {
        assertTrue(ShOverlayReference.hasWebpExtension("C:\\refs\\a.webp"));
        assertTrue(ShOverlayReference.hasWebpExtension("  \"C:\\refs\\a.WEBP\"  "));
        assertTrue(ShOverlayReference.hasWebpExtension("https://example.com/a.webp?x=1#frag"));
        assertFalse(ShOverlayReference.hasWebpExtension("C:\\refs\\a.png"));
        assertFalse(ShOverlayReference.hasWebpExtension("https://example.com/a.jpg"));
        assertFalse(ShOverlayReference.hasWebpExtension(""));
        assertFalse(ShOverlayReference.hasWebpExtension(null));
    }
}
