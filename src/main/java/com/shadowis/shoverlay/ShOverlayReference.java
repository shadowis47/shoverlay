package com.shadowis.shoverlay;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Чистая логика оверлея референсов (без зависимостей от Minecraft/Fabric):
 * классификация источников (локальный файл / URL / страница Pinterest),
 * извлечение {@code og:image}, определение формата по сигнатуре, имя файла
 * кэша по SHA-256, расчёт размеров отображения и ограничения.
 */
public final class ShOverlayReference {
    /** Позиция референса по умолчанию: центр по горизонтали, верхняя четверть. */
    public static final double DEFAULT_POS_X = 0.5;
    public static final double DEFAULT_POS_Y = 0.25;

    public static final int MIN_SCALE_PERCENT = 10;
    public static final int MAX_SCALE_PERCENT = 200;
    public static final int SCALE_STEP = 5;

    public static final int MIN_OPACITY_PERCENT = 10;
    public static final int MAX_OPACITY_PERCENT = 100;
    public static final int OPACITY_STEP = 5;

    /** Доля экрана (по ширине и высоте), в которую вписывается референс при масштабе 100%. */
    public static final double BASE_SCREEN_FRACTION = 0.5;

    /** Максимальный размер стороны декодируемого изображения (защита от гигантских картинок). */
    public static final int MAX_IMAGE_DIMENSION = 2048;
    /** Абсолютный предел пикселей файла изображения до декодирования. */
    public static final long MAX_SOURCE_PIXELS = 64_000_000L;
    /** Максимальный размер стороны кадра видео/GIF-анимации после уменьшения. */
    public static final int MAX_ANIMATED_DIMENSION = 1024;
    public static final int MAX_VIDEO_DIMENSION = 1280;
    /** Максимум кадров анимированного GIF. */
    public static final int MAX_GIF_FRAMES = 300;
    /** Максимум суммарного числа пикселей всех кадров GIF (24 млн ≈ 96 МБ ARGB). */
    public static final long MAX_GIF_TOTAL_PIXELS = 24_000_000L;
    /** Максимальный размер скачиваемого файла (25 МБ). */
    public static final long MAX_REMOTE_BYTES = 25L * 1024 * 1024;
    /** Максимальный размер HTML-страницы для разбора og:image (2 МБ). */
    public static final long MAX_HTML_BYTES = 2L * 1024 * 1024;
    /** Расширение файлов кэша изображений. */
    public static final String CACHE_EXTENSION = ".cache";

    public static final int MIN_VIDEO_SIZE_BYTES = 128;

    private static final Pattern META_TAG = Pattern.compile("(?is)<meta\\b[^>]*>");
    private static final Pattern META_ATTR = Pattern.compile(
            "(?is)(property|name|content)\\s*=\\s*(?:\"([^\"]*)\"|'([^']*)'|([^\\s>]+))");

    private ShOverlayReference() {
    }

    /** Тип источника референса. */
    public enum SourceKind {
        NONE,
        LOCAL_IMAGE,
        LOCAL_VIDEO,
        REMOTE_IMAGE,
        REMOTE_VIDEO,
        REMOTE_PAGE,
        UNSUPPORTED
    }

    /** Формат изображения, определённый по сигнатуре. */
    public enum ImageFormat {
        PNG,
        JPEG,
        GIF,
        WEBP,
        UNKNOWN
    }

    /** Убирает пробелы и обрамляющие кавычки, нормализует file:// в обычный путь. */
    public static String normalizeSource(String raw) {
        if (raw == null) {
            return "";
        }
        String source = raw.trim();
        if (source.length() >= 2) {
            char first = source.charAt(0);
            char last = source.charAt(source.length() - 1);
            if ((first == '"' && last == '"') || (first == '\'' && last == '\'')) {
                source = source.substring(1, source.length() - 1).trim();
            }
        }
        if (source.regionMatches(true, 0, "file://", 0, 7)) {
            try {
                Path path = Path.of(URI.create(source));
                return path.toString();
            } catch (RuntimeException ignored) {
                String plain = source.substring(7);
                return plain.startsWith("/") && plain.length() > 2 && plain.charAt(2) == ':'
                        ? plain.substring(1)
                        : plain;
            }
        }
        return source;
    }

    public static boolean isHttpUrl(String source) {
        if (source == null) {
            return false;
        }
        String lower = source.toLowerCase(Locale.ROOT);
        return lower.startsWith("http://") || lower.startsWith("https://");
    }

    public static SourceKind classify(String rawSource) {
        String source = normalizeSource(rawSource);
        if (source.isEmpty()) {
            return SourceKind.NONE;
        }
        if (isHttpUrl(source)) {
            String ext = extensionOfUrl(source);
            if (isVideoExtension(ext)) {
                return SourceKind.REMOTE_VIDEO;
            }
            if (isImageExtension(ext)) {
                return SourceKind.REMOTE_IMAGE;
            }
            return SourceKind.REMOTE_PAGE;
        }
        String ext = extensionOfPath(source);
        if (isVideoExtension(ext)) {
            return (ext.equals("mp4") || ext.equals("m4v") || ext.equals("mov"))
                    ? SourceKind.LOCAL_VIDEO
                    : SourceKind.UNSUPPORTED;
        }
        if (isImageExtension(ext)) {
            return SourceKind.LOCAL_IMAGE;
        }
        return SourceKind.UNSUPPORTED;
    }

    public static boolean isImageExtension(String ext) {
        return switch (ext) {
            case "png", "jpg", "jpeg", "gif" -> true;
            default -> false;
        };
    }

    /** Разделитель видео: поддерживается только MP4/MOV (H.264) локально. */
    public static boolean isVideoExtension(String ext) {
        return switch (ext) {
            case "mp4", "m4v", "mov", "webm", "mkv", "avi" -> true;
            default -> false;
        };
    }

    /** Источник ссылается на локальный файл или URL с расширением .webp. */
    public static boolean hasWebpExtension(String rawSource) {
        String source = normalizeSource(rawSource);
        if (source.isEmpty()) {
            return false;
        }
        String ext = isHttpUrl(source) ? extensionOfUrl(source) : extensionOfPath(source);
        return "webp".equals(ext);
    }

    public static String extensionOfUrl(String url) {
        String cleaned = stripQueryAndFragment(url);
        int slash = Math.max(cleaned.lastIndexOf('/'), cleaned.lastIndexOf('\\'));
        String name = slash >= 0 ? cleaned.substring(slash + 1) : cleaned;
        return extensionOfFileName(name);
    }

    public static String extensionOfPath(String path) {
        String cleaned = stripQueryAndFragment(path);
        int slash = Math.max(cleaned.lastIndexOf('/'), cleaned.lastIndexOf('\\'));
        String name = slash >= 0 ? cleaned.substring(slash + 1) : cleaned;
        return extensionOfFileName(name);
    }

    private static String extensionOfFileName(String name) {
        int dot = name.lastIndexOf('.');
        if (dot < 0 || dot == name.length() - 1) {
            return "";
        }
        return name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    public static String stripQueryAndFragment(String value) {
        if (value == null) {
            return "";
        }
        int cut = value.length();
        int query = value.indexOf('?');
        if (query >= 0) {
            cut = Math.min(cut, query);
        }
        int fragment = value.indexOf('#');
        if (fragment >= 0) {
            cut = Math.min(cut, fragment);
        }
        return value.substring(0, cut);
    }

    /** Хост относится к Pinterest (включая региональные домены и pin.it). */
    public static boolean isPinterestUrl(String url) {
        String host = hostOf(url);
        if (host.isEmpty()) {
            return false;
        }
        return host.equals("pin.it")
                || host.equals("pinterest.com")
                || host.endsWith(".pinterest.com")
                || host.startsWith("pinterest.");
    }

    public static String hostOf(String url) {
        if (!isHttpUrl(url)) {
            return "";
        }
        try {
            String host = URI.create(url).getHost();
            return host == null ? "" : host.toLowerCase(Locale.ROOT);
        } catch (RuntimeException e) {
            return "";
        }
    }

    /**
     * Best-effort извлечение {@code og:image} (или {@code og:image:secure_url},
     * {@code twitter:image}) из HTML страницы Pinterest/pin.
     *
     * @return абсолютный URL картинки или {@code null}, если не найден
     */
    public static String extractOgImage(String html) {
        if (html == null || html.isEmpty()) {
            return null;
        }
        String fallbackOg = null;
        String fallbackTwitter = null;
        Matcher tag = META_TAG.matcher(html);
        while (tag.find()) {
            String metaTag = tag.group();
            String key = null;
            String content = null;
            Matcher attr = META_ATTR.matcher(metaTag);
            while (attr.find()) {
                String name = attr.group(1).toLowerCase(Locale.ROOT);
                String value = attr.group(2) != null ? attr.group(2)
                        : attr.group(3) != null ? attr.group(3) : attr.group(4);
                if (value == null) {
                    continue;
                }
                if (name.equals("property") || name.equals("name")) {
                    key = value.trim().toLowerCase(Locale.ROOT);
                } else if (name.equals("content")) {
                    content = decodeHtmlEntities(value.trim());
                }
            }
            if (key == null || content == null || content.isEmpty()) {
                continue;
            }
            if (key.equals("og:image") || key.equals("og:image:url")) {
                String resolved = resolveUrl(content, "https://www.pinterest.com");
                if (resolved != null) {
                    return resolved;
                }
            } else if (key.equals("og:image:secure_url") && fallbackOg == null) {
                fallbackOg = resolveUrl(content, "https://www.pinterest.com");
            } else if (key.equals("twitter:image") && fallbackTwitter == null) {
                fallbackTwitter = resolveUrl(content, "https://www.pinterest.com");
            }
        }
        return fallbackOg != null ? fallbackOg : fallbackTwitter;
    }

    private static String resolveUrl(String value, String base) {
        String url = value.replace("\\/", "/").trim();
        if (url.isEmpty()) {
            return null;
        }
        if (isHttpUrl(url)) {
            return url;
        }
        if (url.startsWith("//")) {
            return "https:" + url;
        }
        if (url.startsWith("/")) {
            return base + url;
        }
        return null;
    }

    public static String decodeHtmlEntities(String value) {
        if (value == null || value.indexOf('&') < 0) {
            return value;
        }
        return value.replace("&amp;", "&")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&apos;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">");
    }

    /** Поддерживаемый ли это локальный файл для референса (PNG/JPG/GIF/MP4). */
    public static boolean isSupportedLocalFile(Path path) {
        if (path == null) {
            return false;
        }
        SourceKind kind = classify(path.toString());
        return kind == SourceKind.LOCAL_IMAGE || kind == SourceKind.LOCAL_VIDEO;
    }

    /** Определение формата изображения по первым байтам файла. */
    public static ImageFormat sniffImageFormat(byte[] data, int length) {
        if (data == null || length <= 0) {
            return ImageFormat.UNKNOWN;
        }
        int len = Math.min(length, data.length);
        if (len >= 8
                && (data[0] & 0xFF) == 0x89 && data[1] == 'P' && data[2] == 'N' && data[3] == 'G'
                && data[4] == 0x0D && data[5] == 0x0A && data[6] == 0x1A && data[7] == 0x0A) {
            return ImageFormat.PNG;
        }
        if (len >= 3
                && (data[0] & 0xFF) == 0xFF && (data[1] & 0xFF) == 0xD8 && (data[2] & 0xFF) == 0xFF) {
            return ImageFormat.JPEG;
        }
        if (len >= 6
                && data[0] == 'G' && data[1] == 'I' && data[2] == 'F' && data[3] == '8'
                && (data[4] == '7' || data[4] == '9') && data[5] == 'a') {
            return ImageFormat.GIF;
        }
        if (len >= 12
                && data[0] == 'R' && data[1] == 'I' && data[2] == 'F' && data[3] == 'F'
                && data[8] == 'W' && data[9] == 'E' && data[10] == 'B' && data[11] == 'P') {
            return ImageFormat.WEBP;
        }
        return ImageFormat.UNKNOWN;
    }

    public static ImageFormat sniffImageFormat(byte[] data) {
        return sniffImageFormat(data, data == null ? 0 : data.length);
    }

    /** SHA-256 в hex (нижний регистр). */
    public static String sha256Hex(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest((value == null ? "" : value).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                sb.append(Character.forDigit((b >>> 4) & 0xF, 16));
                sb.append(Character.forDigit(b & 0xF, 16));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    /** Имя файла кэша изображения для URL/источника: SHA-256 + расширение .cache. */
    public static String cacheFileName(String source) {
        return sha256Hex(normalizeSource(source)) + CACHE_EXTENSION;
    }

    /**
     * Вписывает прямоугольник srcW×srcH в maxW×maxH с сохранением пропорций,
     * допуская увеличение (для отображения референса на экране).
     */
    public static int[] containSize(int srcW, int srcH, int maxW, int maxH) {
        if (srcW <= 0 || srcH <= 0 || maxW <= 0 || maxH <= 0) {
            return new int[]{0, 0};
        }
        double scale = Math.min(maxW / (double) srcW, maxH / (double) srcH);
        int w = Math.max(1, (int) Math.round(srcW * scale));
        int h = Math.max(1, (int) Math.round(srcH * scale));
        return new int[]{Math.min(maxW, w), Math.min(maxH, h)};
    }

    /** Уменьшает прямоугольник до maxW×maxH, если он больше; меньшие не увеличивает. */
    public static int[] shrinkToFit(int srcW, int srcH, int maxW, int maxH) {
        if (srcW <= 0 || srcH <= 0 || maxW <= 0 || maxH <= 0) {
            return new int[]{0, 0};
        }
        if (srcW <= maxW && srcH <= maxH) {
            return new int[]{srcW, srcH};
        }
        return containSize(srcW, srcH, maxW, maxH);
    }

    /**
     * Размер референса на экране: при 100% изображение вписывается в половину
     * ширины и половину высоты GUI, затем умножается на scalePercent.
     */
    public static int[] displaySize(int imageW, int imageH, int guiW, int guiH, int scalePercent) {
        int baseMaxW = Math.max(1, (int) Math.round(guiW * BASE_SCREEN_FRACTION));
        int baseMaxH = Math.max(1, (int) Math.round(guiH * BASE_SCREEN_FRACTION));
        int[] base = containSize(imageW, imageH, baseMaxW, baseMaxH);
        double scale = snapScalePercent(scalePercent) / 100.0;
        int w = Math.max(1, (int) Math.round(base[0] * scale));
        int h = Math.max(1, (int) Math.round(base[1] * scale));
        return new int[]{w, h};
    }

    public static int snapScalePercent(int value) {
        return snapPercent(value, MIN_SCALE_PERCENT, MAX_SCALE_PERCENT, SCALE_STEP);
    }

    public static int snapOpacityPercent(int value) {
        return snapPercent(value, MIN_OPACITY_PERCENT, MAX_OPACITY_PERCENT, OPACITY_STEP);
    }

    private static int snapPercent(int value, int min, int max, int step) {
        int clamped = Math.max(min, Math.min(max, value));
        int snapped = Math.round(clamped / (float) step) * step;
        return Math.max(min, Math.min(max, snapped));
    }

    /** Целевая позиция перемотки в миллисекундах по доле 0..1 длительности. */
    public static long seekMs(long durationMs, double fraction) {
        if (durationMs <= 0) {
            return 0;
        }
        double clamped = Math.max(0.0, Math.min(1.0, fraction));
        long target = Math.round(durationMs * clamped);
        return Math.max(0, Math.min(Math.max(0, durationMs - 1), target));
    }

    /** Ограничение усилия звука видео диапазоном 0..1 (как ползунок мастера Minecraft). */
    public static float clampGain(float gain) {
        if (Float.isNaN(gain)) {
            return 0.0f;
        }
        return Math.max(0.0f, Math.min(1.0f, gain));
    }

    /**
     * Масштабирует PCM-данные видео на усиление мастера. Поддерживает 8- и 16-битный
     * PCM (signed/unsigned, little/big endian); усиление плавно меняется от
     * {@code startGain} к {@code endGain} по кадрам, чтобы не было щелчков.
     */
    public static float applyPcmGain(byte[] data, int offset, int length, int sampleSizeBits,
                                     boolean signed, boolean bigEndian, int channels,
                                     float startGain, float endGain) {
        float from = clampGain(startGain);
        float to = clampGain(endGain);
        if (data == null || channels <= 0 || length <= 0 || offset < 0 || offset >= data.length) {
            return to;
        }
        if (sampleSizeBits != 8 && sampleSizeBits != 16) {
            return to;
        }
        int bytesPerSample = sampleSizeBits / 8;
        int frameSize = bytesPerSample * channels;
        int available = Math.min(length, data.length - offset);
        int frames = available / frameSize;
        if (frames <= 0) {
            return to;
        }
        if (from == 1.0f && to == 1.0f) {
            return to;
        }
        for (int frame = 0; frame < frames; frame++) {
            float t = frames == 1 ? 1.0f : frame / (float) (frames - 1);
            float gain = from + (to - from) * t;
            int frameStart = offset + frame * frameSize;
            for (int ch = 0; ch < channels; ch++) {
                int pos = frameStart + ch * bytesPerSample;
                if (bytesPerSample == 2) {
                    int sample;
                    if (bigEndian) {
                        sample = (short) (((data[pos] & 0xFF) << 8) | (data[pos + 1] & 0xFF));
                    } else {
                        sample = (short) (((data[pos + 1] & 0xFF) << 8) | (data[pos] & 0xFF));
                    }
                    int scaled = Math.round(sample * gain);
                    if (scaled > 32767) {
                        scaled = 32767;
                    } else if (scaled < -32768) {
                        scaled = -32768;
                    }
                    if (bigEndian) {
                        data[pos] = (byte) (scaled >> 8);
                        data[pos + 1] = (byte) scaled;
                    } else {
                        data[pos] = (byte) scaled;
                        data[pos + 1] = (byte) (scaled >> 8);
                    }
                } else if (signed) {
                    int scaled = Math.round(((byte) data[pos]) * gain);
                    if (scaled > 127) {
                        scaled = 127;
                    } else if (scaled < -128) {
                        scaled = -128;
                    }
                    data[pos] = (byte) scaled;
                } else {
                    int scaled = Math.round((((data[pos] & 0xFF) - 128) * gain)) + 128;
                    if (scaled > 255) {
                        scaled = 255;
                    } else if (scaled < 0) {
                        scaled = 0;
                    }
                    data[pos] = (byte) scaled;
                }
            }
        }
        return to;
    }

    /** Нужно ли временно выключать штатную музыку Minecraft, пока показано видео. */
    public static boolean shouldMuteMusicForVideo(boolean videoReady, boolean enabled, boolean previewActive) {
        return videoReady && (enabled || previewActive);
    }

    /**
     * Упаковывает непрозрачный пиксель RGB в формат ABGR (int-пиксель NativeImage/Little-Endian RGBA).
     */
    public static int packAbgr(int red, int green, int blue) {
        int r = Math.max(0, Math.min(255, red));
        int g = Math.max(0, Math.min(255, green));
        int b = Math.max(0, Math.min(255, blue));
        return 0xFF000000 | (b << 16) | (g << 8) | r;
    }

    /**
     * Быстрое билинейное масштабирование непрозрачных кадров ABGR без AWT/BufferedImage.
     * Выполняется в потоке декодера; {@code dst} должен иметь длину не меньше {@code dstW * dstH}.
     */
    public static void scaleAbgr(int[] src, int srcW, int srcH, int[] dst, int dstW, int dstH) {
        if (src == null || dst == null || srcW <= 0 || srcH <= 0 || dstW <= 0 || dstH <= 0) {
            return;
        }
        if (src.length < srcW * srcH || dst.length < dstW * dstH) {
            return;
        }
        if (srcW == dstW && srcH == dstH) {
            System.arraycopy(src, 0, dst, 0, srcW * srcH);
            return;
        }
        int maxX = srcW - 1;
        int maxY = srcH - 1;
        for (int y = 0; y < dstH; y++) {
            int sy = dstH == 1 ? 0 : (int) ((long) y * maxY * 65536L / (dstH - 1));
            int y0 = sy >>> 16;
            if (y0 > maxY) {
                y0 = maxY;
            }
            int y1 = Math.min(maxY, y0 + 1);
            int fy = sy & 0xFFFF;
            int row0 = y0 * srcW;
            int row1 = y1 * srcW;
            int outRow = y * dstW;
            for (int x = 0; x < dstW; x++) {
                int sx = dstW == 1 ? 0 : (int) ((long) x * maxX * 65536L / (dstW - 1));
                int x0 = sx >>> 16;
                if (x0 > maxX) {
                    x0 = maxX;
                }
                int x1 = Math.min(maxX, x0 + 1);
                int fx = sx & 0xFFFF;
                int c00 = src[row0 + x0];
                int c01 = src[row0 + x1];
                int c10 = src[row1 + x0];
                int c11 = src[row1 + x1];
                int rTop = lerpChannel(c00 & 0xFF, c01 & 0xFF, fx);
                int gTop = lerpChannel((c00 >>> 8) & 0xFF, (c01 >>> 8) & 0xFF, fx);
                int bTop = lerpChannel((c00 >>> 16) & 0xFF, (c01 >>> 16) & 0xFF, fx);
                int rBottom = lerpChannel(c10 & 0xFF, c11 & 0xFF, fx);
                int gBottom = lerpChannel((c10 >>> 8) & 0xFF, (c11 >>> 8) & 0xFF, fx);
                int bBottom = lerpChannel((c10 >>> 16) & 0xFF, (c11 >>> 16) & 0xFF, fx);
                int r = lerpChannel(rTop, rBottom, fy);
                int g = lerpChannel(gTop, gBottom, fy);
                int b = lerpChannel(bTop, bBottom, fy);
                dst[outRow + x] = 0xFF000000 | (b << 16) | (g << 8) | r;
            }
        }
    }

    private static int lerpChannel(int from, int to, int fraction16) {
        return (from * (65536 - fraction16) + to * fraction16) >>> 16;
    }

    /** Разбор списка аргументов командной строки/путей для drag-and-drop: первый поддерживаемый файл. */
    public static String firstSupportedFile(List<Path> files) {
        return firstSupportedFile(files, null);
    }

    /**
     * Первый поддерживаемый файл из списка. {@code videoOnly = true} — только локальное видео,
     * {@code false} — только изображения, {@code null} — любой поддерживаемый тип.
     */
    public static String firstSupportedFile(List<Path> files, Boolean videoOnly) {
        if (files == null || videoOnly == null) {
            if (files == null) {
                return "";
            }
            List<String> names = new ArrayList<>();
            for (Path path : files) {
                if (isSupportedLocalFile(path)) {
                    names.add(path.toString());
                }
            }
            return names.isEmpty() ? "" : names.get(0);
        }
        for (Path path : files) {
            if (path == null) {
                continue;
            }
            SourceKind kind = classify(path.toString());
            if (videoOnly ? kind == SourceKind.LOCAL_VIDEO : kind == SourceKind.LOCAL_IMAGE) {
                return path.toString();
            }
        }
        return "";
    }
}
