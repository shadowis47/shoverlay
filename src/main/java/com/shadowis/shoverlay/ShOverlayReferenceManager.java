package com.shadowis.shoverlay;

import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import org.jcodec.api.FrameGrab;
import org.jcodec.api.JCodecException;
import org.jcodec.api.PictureWithMetadata;
import org.jcodec.codecs.aac.AACDecoder;
import org.jcodec.common.Codec;
import org.jcodec.common.DemuxerTrack;
import org.jcodec.common.DemuxerTrackMeta;
import org.jcodec.common.SeekableDemuxerTrack;
import org.jcodec.common.io.NIOUtils;
import org.jcodec.common.io.SeekableByteChannel;
import org.jcodec.common.model.AudioBuffer;
import org.jcodec.common.model.ColorSpace;
import org.jcodec.common.model.Packet;
import org.jcodec.common.model.Picture;
import org.jcodec.containers.mp4.demuxer.MP4Demuxer;
import org.jcodec.scale.ColorUtil;
import org.jcodec.scale.Transform;
import org.lwjgl.system.MemoryUtil;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.stream.ImageInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.SourceDataLine;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Загрузка, декодирование и отрисовка оверлея референсов.
 * Изображения (PNG/JPG/GIF) декодируются через ImageIO, локальные видео MP4 (H.264) —
 * через JCodec в фоновом потоке. Удалённые изображения кэшируются в
 * {@code config/shoverlay-references/} по SHA-256 исходного URL; для страниц
 * Pinterest best-effort извлекается {@code og:image}. Звуковая дорожка AAC видео
 * декодируется встроенным в JCodec декодером (JAAD) и воспроизводится через Java Sound
 * синхронно с видео; при отсутствии звука или аудиоустройства видео продолжает играть.
 */
public final class ShOverlayReferenceManager {
    private static final Identifier TEXTURE_ID =
            Identifier.fromNamespaceAndPath(ShOverlay.MOD_ID, "reference_preview");

    private static final String KEY_IDLE = "shoverlay.reference.status.idle";
    private static final String KEY_LOADING = "shoverlay.reference.status.loading";
    private static final String KEY_READY_IMAGE = "shoverlay.reference.status.ready_image";
    private static final String KEY_READY_GIF = "shoverlay.reference.status.ready_gif";
    private static final String KEY_READY_VIDEO = "shoverlay.reference.status.ready_video";

    private static final String KEY_ERR_UNSUPPORTED = "shoverlay.reference.error.unsupported";
    private static final String KEY_ERR_WEBP = "shoverlay.reference.error.webp";
    private static final String KEY_ERR_VIDEO_URL = "shoverlay.reference.error.video_url";
    private static final String KEY_ERR_NOT_FOUND = "shoverlay.reference.error.not_found";
    private static final String KEY_ERR_IO = "shoverlay.reference.error.io";
    private static final String KEY_ERR_HTTP = "shoverlay.reference.error.http";
    private static final String KEY_ERR_INVALID_IMAGE = "shoverlay.reference.error.invalid_image";
    private static final String KEY_ERR_NO_IMAGE = "shoverlay.reference.error.no_image";
    private static final String KEY_ERR_GIF_TOO_LARGE = "shoverlay.reference.error.gif_too_large";
    private static final String KEY_ERR_TOO_LARGE = "shoverlay.reference.error.too_large";
    private static final String KEY_ERR_VIDEO_CODEC = "shoverlay.reference.error.video_codec";
    private static final String KEY_ERR_VIDEO = "shoverlay.reference.error.video";

    private static final int PLACEHOLDER_WIDTH = 160;
    private static final int PLACEHOLDER_HEIGHT = 90;
    /** Сколько кадров желательно держать в буфере перед стартом воспроизведения. */
    private static final int VIDEO_PREROLL_FRAMES = 3;
    /** Максимальное ожидание предбуферизации, чтобы не задерживать старт коротких/медленных роликов. */
    private static final long VIDEO_PREROLL_TIMEOUT_NS = 300_000_000L;
    /** Предел буфера декодированных кадров (по количеству и по памяти). */
    private static final int VIDEO_MAX_BUFFERED_FRAMES = 24;
    private static final long VIDEO_MAX_BUFFERED_BYTES = 64L * 1024L * 1024L;
    /** Сколько массивов пикселей держать в пуле для переиспользования без постоянного GC. */
    private static final int VIDEO_MAX_POOLED_BUFFERS = 4;
    /** Сколько времени после последнего рендера видео считается отображаемым. */
    private static final long VIDEO_VISIBLE_TIMEOUT_NS = 250_000_000L;

    private static final ExecutorService LOADER = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "ShOverlay-Reference-Loader");
        thread.setDaemon(true);
        return thread;
    });
    private static final ExecutorService VIDEO_DECODER = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "ShOverlay-Reference-Video");
        thread.setDaemon(true);
        return thread;
    });
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public enum Status {
        IDLE, LOADING, READY, ERROR
    }

    private static final class MediaData {
        final int width;
        final int height;
        final int[][] frames;
        final int[] delaysMs;
        final boolean animated;

        MediaData(int width, int height, int[][] frames, int[] delaysMs, boolean animated) {
            this.width = width;
            this.height = height;
            this.frames = frames;
            this.delaysMs = delaysMs;
            this.animated = animated;
        }
    }

    private static final class LoadResult {
        final int generation;
        final MediaData media;
        final String errorKey;
        final String errorDetail;

        private LoadResult(int generation, MediaData media, String errorKey, String errorDetail) {
            this.generation = generation;
            this.media = media;
            this.errorKey = errorKey;
            this.errorDetail = errorDetail;
        }

        static LoadResult ok(int generation, MediaData media) {
            return new LoadResult(generation, media, null, null);
        }

        static LoadResult error(int generation, String key, String detail) {
            return new LoadResult(generation, null, key, detail);
        }
    }

    private static final class LoadFailure extends Exception {
        final String key;
        final String detail;

        LoadFailure(String key, String detail) {
            super(detail == null ? key : detail);
            this.key = key;
            this.detail = detail;
        }
    }

    private static final class VideoFrame {
        final long ptsMs;
        final int width;
        final int height;
        /** Пиксели в формате ABGR (как ожидает NativeImage/DynamicTexture), без конвертации на главном потоке. */
        final int[] abgr;
        final long bytes;

        VideoFrame(long ptsMs, int width, int height, int[] abgr) {
            this.ptsMs = ptsMs;
            this.width = width;
            this.height = height;
            this.abgr = abgr;
            this.bytes = (long) width * height * 4L;
        }
    }

    /**
     * Буфер декодированных кадров и синхронизация между фоновым декодером и главным потоком.
     * Декодер свободно заполняет буфер вперёд (до лимита по количеству/памяти), а главный
     * поток забирает самый свежий кадр, время которого уже наступило; устаревшие кадры
     * отбрасываются, чтобы не показывать их пачкой после подвисания.
     */
    private static final class VideoSession {
        final int generation;
        final String path;
        final AudioSession audio;
        private final Object lock = new Object();
        private final ArrayDeque<VideoFrame> frames = new ArrayDeque<>();
        private final ArrayDeque<int[]> bufferPool = new ArrayDeque<>();
        private long bufferedBytes;
        private long seekRequest = -1L;
        private long seekSerial;
        private final long initialSeekMs;
        private volatile boolean demand;
        volatile boolean cancelled;
        volatile boolean metaReady;
        volatile boolean eof;
        volatile int width;
        volatile int height;
        volatile long durationMs;
        volatile String errorKey;
        volatile String errorDetail;

        VideoSession(int generation, String path, long initialSeekMs) {
            this.generation = generation;
            this.path = path;
            this.initialSeekMs = Math.max(0L, initialSeekMs);
            this.audio = new AudioSession(this);
        }

        void requestSeek(long ms) {
            synchronized (lock) {
                seekRequest = Math.max(0L, ms);
                seekSerial++;
                while (!frames.isEmpty()) {
                    recycleBufferLocked(frames.pollFirst().abgr);
                }
                bufferedBytes = 0L;
                eof = false;
                lock.notifyAll();
            }
        }

        long takeSeekRequest() {
            synchronized (lock) {
                long request = seekRequest;
                seekRequest = -1L;
                return request;
            }
        }

        long currentSeekSerial() {
            synchronized (lock) {
                return seekSerial;
            }
        }

        long initialSeekForPlayer() {
            return Math.max(0L, initialSeekMs);
        }

        void awaitSeekOrCancel() {
            synchronized (lock) {
                while (!cancelled && seekRequest < 0L) {
                    try {
                        lock.wait(100L);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        cancelled = true;
                        return;
                    }
                }
            }
        }

        /** Разрешает декодеру заполнять буфер вперёд только во время реального показа. */
        void setDemand(boolean active) {
            if (demand == active) {
                return;
            }
            demand = active;
            synchronized (lock) {
                lock.notifyAll();
            }
        }

        /**
         * Ждёт, пока видео не станет видимым, не появится запрос перемотки или не освободится
         * очередь. В скрытом/на паузе состоянии декодируется и кэшируется только один кадр,
         * чтобы не тратить CPU на полное заполнение буфера под открытыми настройками.
         */
        boolean awaitDemand(long serial) throws InterruptedException {
            synchronized (lock) {
                while (!cancelled && serial == seekSerial && seekRequest < 0L
                        && !demand && !frames.isEmpty()) {
                    lock.wait(100L);
                }
                return !cancelled && serial == seekSerial && seekRequest < 0L;
            }
        }

        /** Кладёт готовый кадр в буфер; ждёт место, пока не появится перемотка/отмена. */
        boolean offerFrame(VideoFrame frame, long serial) throws InterruptedException {
            synchronized (lock) {
                while (!cancelled && serial == seekSerial && seekRequest < 0L) {
                    boolean space = frames.isEmpty()
                            || (frames.size() < VIDEO_MAX_BUFFERED_FRAMES
                            && bufferedBytes + frame.bytes <= VIDEO_MAX_BUFFERED_BYTES);
                    if (space) {
                        frames.addLast(frame);
                        bufferedBytes += frame.bytes;
                        lock.notifyAll();
                        return true;
                    }
                    lock.wait(20L);
                }
                return false;
            }
        }

        VideoFrame peekFirstFrame() {
            synchronized (lock) {
                return frames.peekFirst();
            }
        }

        int bufferedFrameCount() {
            synchronized (lock) {
                return frames.size();
            }
        }

        boolean isQueueEmpty() {
            synchronized (lock) {
                return frames.isEmpty();
            }
        }

        void markEof() {
            synchronized (lock) {
                if (seekRequest < 0L && !cancelled) {
                    eof = true;
                }
                lock.notifyAll();
            }
        }

        /** Забирает самый свежий кадр с PTS <= clockMs, отбрасывая все более старые. */
        VideoFrame pollFrameAt(long clockMs) {
            synchronized (lock) {
                VideoFrame chosen = null;
                while (!frames.isEmpty() && frames.peekFirst().ptsMs <= clockMs) {
                    VideoFrame next = frames.pollFirst();
                    bufferedBytes -= next.bytes;
                    if (chosen != null) {
                        recycleBufferLocked(chosen.abgr);
                    }
                    chosen = next;
                }
                if (chosen != null) {
                    lock.notifyAll();
                }
                return chosen;
            }
        }

        /** Берёт переиспользуемый массив пикселей нужного размера из пула (или null). */
        int[] acquireBuffer(int pixels) {
            synchronized (lock) {
                while (!bufferPool.isEmpty()) {
                    int[] buffer = bufferPool.pollFirst();
                    if (buffer != null && buffer.length == pixels) {
                        return buffer;
                    }
                }
                return null;
            }
        }

        /** Возвращает массив пикселей в пул для следующего кадра. */
        void recycleBuffer(int[] buffer) {
            synchronized (lock) {
                recycleBufferLocked(buffer);
            }
        }

        private void recycleBufferLocked(int[] buffer) {
            if (buffer == null || cancelled || bufferPool.size() >= VIDEO_MAX_POOLED_BUFFERS) {
                return;
            }
            bufferPool.addLast(buffer);
        }

        void fail(String key, String detail) {
            if (errorKey == null) {
                errorKey = key;
                errorDetail = detail;
            }
        }

        void cancel() {
            cancelled = true;
            audio.cancel();
            synchronized (lock) {
                frames.clear();
                bufferPool.clear();
                bufferedBytes = 0L;
                lock.notifyAll();
            }
        }
    }

    /**
     * Фоновое воспроизведение звуковой дорожки AAC видео. Декодирует пакеты через
     * JCodec (JAAD) и выводит PCM через Java Sound, подстраиваясь под часы видео
     * ({@link #videoClockMs}) по перемоткам, паузе, циклу и концу ролика.
     */
    private static final class AudioSession {
        private final VideoSession video;
        private volatile boolean cancelled;
        private volatile SourceDataLine activeLine;
        private Thread thread;

        AudioSession(VideoSession video) {
            this.video = video;
        }

        void start() {
            thread = new Thread(this::run, "ShOverlay-Reference-Audio");
            thread.setDaemon(true);
            thread.start();
        }

        void cancel() {
            cancelled = true;
            SourceDataLine currentLine = activeLine;
            if (currentLine != null) {
                try {
                    currentLine.stop();
                    currentLine.flush();
                    currentLine.close();
                } catch (RuntimeException ignored) {
                    // Линия уже могла быть закрыта.
                }
            }
            Thread current = thread;
            if (current != null) {
                current.interrupt();
            }
        }

        private boolean stopped() {
            return cancelled || video.cancelled;
        }

        private void run() {
            SeekableByteChannel channel = null;
            SourceDataLine line = null;
            try {
                File file = new File(video.path);
                if (!file.isFile()) {
                    return;
                }
                channel = NIOUtils.readableChannel(file);
                MP4Demuxer demuxer = MP4Demuxer.createMP4Demuxer(channel);
                DemuxerTrack audioTrack = null;
                DemuxerTrackMeta trackMeta = null;
                for (DemuxerTrack candidate : demuxer.getAudioTracks()) {
                    DemuxerTrackMeta candidateMeta = candidate.getMeta();
                    if (candidateMeta != null && candidateMeta.getCodec() == Codec.AAC
                            && candidate instanceof SeekableDemuxerTrack) {
                        audioTrack = candidate;
                        trackMeta = candidateMeta;
                        break;
                    }
                }
                if (audioTrack == null || trackMeta == null) {
                    return;
                }
                SeekableDemuxerTrack seekable = (SeekableDemuxerTrack) audioTrack;
                ByteBuffer codecPrivate = trackMeta.getCodecPrivate();
                if (codecPrivate == null) {
                    return;
                }
                AACDecoder decoder;
                try {
                    decoder = new AACDecoder(codecPrivate.duplicate());
                } catch (Exception e) {
                    ShOverlay.LOGGER.debug("Reference audio decoder unavailable: {}", e.getMessage());
                    return;
                }

                long audioSeekSerial = Long.MIN_VALUE;
                boolean firstAfterSeek = true;
                boolean lineStarted = false;
                long pendingSeekMs = 0L;
                int sampleRate = 0;
                int frameSize = 0;
                int sampleSizeBits = 0;
                int channels = 0;
                boolean signed = true;
                boolean bigEndian = false;
                float currentGain = ShOverlayReference.clampGain(videoMasterVolume);

                while (!stopped()) {
                    if (!videoPlaying) {
                        if (line != null && lineStarted) {
                            stopLine(line);
                            lineStarted = false;
                        }
                        audioSeekSerial = Long.MIN_VALUE;
                        firstAfterSeek = true;
                        sleepQuietly(10L);
                        continue;
                    }
                    long serial = videoSeekSerial;
                    long target = Math.max(0L, videoClockMs);
                    if (serial != audioSeekSerial) {
                        if (line != null && lineStarted) {
                            stopLine(line);
                            lineStarted = false;
                        }
                        long durationMs = Math.max(0L, video.durationMs);
                        long seekTarget = durationMs > 0L
                                ? Math.min(target, Math.max(0L, durationMs - 1L))
                                : target;
                        try {
                            if (seekTarget <= 0L) {
                                seekable.gotoFrame(0L);
                            } else {
                                seekable.seek(seekTarget / 1000.0);
                            }
                        } catch (Exception e) {
                            try {
                                seekable.gotoFrame(0L);
                            } catch (Exception ignored) {
                                // Позиция остаётся прежней: пакеты до цели будут пропущены ниже.
                            }
                        }
                        if (stopped()) {
                            break;
                        }
                        audioSeekSerial = serial;
                        pendingSeekMs = seekTarget;
                        firstAfterSeek = true;
                    }

                    Packet packet;
                    try {
                        packet = audioTrack.nextFrame();
                    } catch (IOException e) {
                        break;
                    }
                    if (packet == null) {
                        sleepQuietly(10L);
                        continue;
                    }
                    if (stopped() || !videoPlaying || videoSeekSerial != audioSeekSerial) {
                        continue;
                    }
                    long ptsMs = packet.getTimescale() > 0
                            ? Math.round(packet.getPts() * 1000.0 / packet.getTimescale())
                            : 0L;
                    if (ptsMs < 0L) {
                        ptsMs = 0L;
                    }
                    AudioBuffer audioBuffer;
                    try {
                        audioBuffer = decoder.decodeFrame(packet.getData(), null);
                    } catch (Exception e) {
                        continue;
                    }
                    if (audioBuffer == null || audioBuffer.getData() == null) {
                        continue;
                    }
                    org.jcodec.common.AudioFormat sourceFormat = audioBuffer.getFormat();
                    if (sourceFormat == null || sourceFormat.getSampleRate() <= 0
                            || sourceFormat.getChannels() <= 0) {
                        continue;
                    }
                    ByteBuffer pcm = audioBuffer.getData();
                    int length = pcm.remaining();
                    if (length <= 0) {
                        continue;
                    }
                    byte[] data;
                    int offset;
                    if (pcm.hasArray()) {
                        data = pcm.array();
                        offset = pcm.arrayOffset() + pcm.position();
                    } else {
                        data = new byte[length];
                        pcm.duplicate().get(data);
                        offset = 0;
                    }
                    if (line == null) {
                        javax.sound.sampled.AudioFormat format = new javax.sound.sampled.AudioFormat(
                                sourceFormat.getSampleRate(), sourceFormat.getSampleSizeInBits(),
                                sourceFormat.getChannels(), sourceFormat.isSigned(), sourceFormat.isBigEndian());
                        try {
                            DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
                            if (!AudioSystem.isLineSupported(info)) {
                                ShOverlay.LOGGER.debug("Reference audio output format is not supported");
                                return;
                            }
                            SourceDataLine opened = (SourceDataLine) AudioSystem.getLine(info);
                            sampleRate = sourceFormat.getSampleRate();
                            frameSize = Math.max(1, format.getFrameSize());
                            sampleSizeBits = sourceFormat.getSampleSizeInBits();
                            channels = sourceFormat.getChannels();
                            signed = sourceFormat.isSigned();
                            bigEndian = sourceFormat.isBigEndian();
                            int bufferFrames = Math.max(1024, sampleRate / 4);
                            opened.open(format, bufferFrames * frameSize);
                            line = opened;
                            activeLine = opened;
                            if (stopped()) {
                                return;
                            }
                            currentGain = ShOverlayReference.clampGain(videoMasterVolume);
                        } catch (Exception e) {
                            ShOverlay.LOGGER.debug("Reference audio output unavailable: {}", e.getMessage());
                            return;
                        }
                    }
                    int end = offset + length;
                    if (firstAfterSeek) {
                        long deltaMs = pendingSeekMs - ptsMs;
                        long skipFrames = 0L;
                        if (deltaMs > 0L) {
                            skipFrames = deltaMs * sampleRate / 1000L;
                            long framesInPacket = length / frameSize;
                            if (skipFrames >= framesInPacket) {
                                continue;
                            }
                            offset += (int) (skipFrames * frameSize);
                        }
                        if (offset >= end) {
                            continue;
                        }
                        line.flush();
                        line.start();
                        lineStarted = true;
                        firstAfterSeek = false;
                    }

                    int writeLength = end - offset;
                    writeLength -= writeLength % frameSize;
                    if (writeLength <= 0) {
                        continue;
                    }
                    float targetGain = ShOverlayReference.clampGain(videoMasterVolume);
                    currentGain = ShOverlayReference.applyPcmGain(data, offset, writeLength,
                            sampleSizeBits, signed, bigEndian, channels, currentGain, targetGain);
                    line.write(data, offset, writeLength);
                }
            } catch (Throwable t) {
                if (!stopped()) {
                    ShOverlay.LOGGER.debug("Reference audio playback stopped: {}", t.getMessage());
                }
            } finally {
                activeLine = null;
                if (line != null) {
                    try {
                        line.stop();
                        line.flush();
                        line.close();
                    } catch (RuntimeException ignored) {
                        // Устройство уже могло быть закрыто.
                    }
                }
                closeChannel(channel);
            }
        }

        private static void stopLine(SourceDataLine line) {
            try {
                line.stop();
                line.flush();
            } catch (RuntimeException ignored) {
                // Линия уже могла быть остановлена.
            }
        }
    }
    private static void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static int generation;
    private static String requestedSource;
    private static final AtomicReference<LoadResult> PENDING = new AtomicReference<>();

    private static Status status = Status.IDLE;
    private static String statusKey = KEY_IDLE;
    private static String statusDetail = "";

    private static MediaData currentMedia;
    private static VideoSession currentVideo;
    private static boolean previewActive;

    private static long mediaDurationMs;
    private static int mediaWidth;
    private static int mediaHeight;

    private static DynamicTexture texture;
    private static NativeImage textureImage;
    private static IntBuffer textureBuffer;
    private static int textureWidth;
    private static int textureHeight;

    private static long animationLastNs;
    private static long gifFrameClockMs;
    private static int gifFrameIndex;

    private static volatile long videoClockMs;
    private static volatile boolean videoPlaying;
    private static volatile long videoSeekSerial;
    private static volatile float videoMasterVolume = 1.0f;
    private static volatile boolean muteMusicForVideo;
    private static final ShOverlayVideoClock videoClock = new ShOverlayVideoClock();
    private static long videoPrerollStartNs;
    private static long videoLastRenderedNs;
    private static long videoLastPtsMs = -1L;
    private static boolean videoNeedsFirstFrame = true;
    private static boolean videoEnded;

    private ShOverlayReferenceManager() {
    }

    /** Получение статуса для экрана настроек. */
    public static Status status() {
        return status;
    }

    public static String statusKey() {
        return statusKey;
    }

    public static String statusDetail() {
        return statusDetail;
    }

    public static boolean isVideo() {
        return currentVideo != null;
    }

    public static boolean hasMedia() {
        return status == Status.READY && texture != null;
    }

    public static int mediaWidth() {
        return mediaWidth;
    }

    public static int mediaHeight() {
        return mediaHeight;
    }

    public static long mediaDurationMs() {
        return mediaDurationMs;
    }

    /** Текущая позиция воспроизведения видео (0 для изображений). */
    public static long currentVideoPositionMs() {
        if (currentVideo == null) {
            return 0L;
        }
        return Math.max(0L, Math.min(videoClockMs, Math.max(0L, mediaDurationMs)));
    }

    /** Включает анимацию/видео в редакторе HUD, даже если референс выключен. */
    public static void setPreviewActive(boolean active) {
        previewActive = active;
    }

    /** Нужно ли временно останавливать музыку Minecraft, пока показано видео. */
    public static boolean shouldMuteMusic() {
        return muteMusicForVideo;
    }

    private static void setMusicMute(boolean mute) {
        muteMusicForVideo = mute;
    }

    private static void refreshVideoMasterVolume() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.options == null) {
            return;
        }
        videoMasterVolume = ShOverlayReference.clampGain(
                minecraft.options.getSoundSourceVolume(SoundSource.MASTER));
    }

    /**
     * Синхронизация состояния с конфигом: запускает загрузку при смене источника,
     * применяет результаты фоновой загрузки и продвигает анимацию/видео.
     * Вызывается из клиентского тика и рендера (главный поток).
     */
    public static void sync(ShOverlayConfig.ReferenceOverlay config) {
        if (config == null) {
            return;
        }
        String source = ShOverlayReference.normalizeSource(config.source);
        if (requestedSource == null || !requestedSource.equals(source)) {
            startLoad(source, config);
        }
        applyPendingResult();
        tickMedia(config);
    }

    /** Рисует референс, если медиа готово. Возвращает true, если что-то нарисовано. */
    public static boolean render(GuiGraphics graphics, int guiWidth, int guiHeight,
                                 ShOverlayConfig.ReferenceOverlay config, float alphaMultiplier) {
        if (currentVideo != null && (config.enabled || previewActive) && config.opacityPercent > 0) {
            videoLastRenderedNs = System.nanoTime();
        }
        sync(config);
        if (status != Status.READY || texture == null || textureWidth <= 0 || textureHeight <= 0) {
            return false;
        }
        int[] size = ShOverlayReference.displaySize(textureWidth, textureHeight, guiWidth, guiHeight,
                config.scalePercent);
        if (size[0] <= 0 || size[1] <= 0) {
            return false;
        }
        int x = ShOverlayConfig.positionX(config.posX, guiWidth, size[0]);
        int y = ShOverlayConfig.positionY(config.posY, guiHeight, size[1]);
        float opacity = Math.max(0.0f, Math.min(1.0f, config.opacityPercent / 100.0f))
                * Math.max(0.0f, Math.min(1.0f, alphaMultiplier));
        int alpha = Math.round(255.0f * opacity);
        if (alpha <= 0) {
            return false;
        }
        int color = (alpha << 24) | 0x00FFFFFF;
        drawTexture(graphics, x, y, size[0], size[1], color, config.mirror);
        return true;
    }

    private static void drawTexture(GuiGraphics graphics, int x, int y, int width, int height,
                                    int color, boolean mirror) {
        if (!mirror) {
            blit(graphics, x, y, width, height, color);
            return;
        }
        var pose = graphics.pose();
        pose.pushMatrix();
        pose.translate((float) (x + width), (float) y);
        pose.scale(-1.0f, 1.0f);
        blit(graphics, 0, 0, width, height, color);
        pose.popMatrix();
    }

    private static void blit(GuiGraphics graphics, int x, int y, int width, int height, int color) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE_ID, x, y, 0.0f, 0.0f,
                width, height, textureWidth, textureHeight, textureWidth, textureHeight, color);
    }

    /**
     * Прямоугольник референса для редактора HUD: {x, y, width, height}.
     * Если медиа ещё не загружено, возвращает заглушку 160×90.
     */
    public static int[] metrics(int guiWidth, int guiHeight, ShOverlayConfig.ReferenceOverlay config) {
        sync(config);
        int sourceW = textureWidth > 0 ? textureWidth : PLACEHOLDER_WIDTH;
        int sourceH = textureHeight > 0 ? textureHeight : PLACEHOLDER_HEIGHT;
        int[] size = ShOverlayReference.displaySize(sourceW, sourceH, guiWidth, guiHeight, config.scalePercent);
        int x = ShOverlayConfig.positionX(config.posX, guiWidth, size[0]);
        int y = ShOverlayConfig.positionY(config.posY, guiHeight, size[1]);
        return new int[]{x, y, size[0], size[1]};
    }

    /** Запрос перемотки видео (из ползунка в интерфейсе). */
    public static void requestSeek(ShOverlayConfig.ReferenceOverlay config, long positionMs) {
        long target = Math.max(0L, positionMs);
        config.videoPositionMs = target;
        VideoSession session = currentVideo;
        if (session == null) {
            return;
        }
        long duration = mediaDurationMs > 0L ? mediaDurationMs : session.durationMs;
        long clamped = duration > 0L ? Math.min(target, Math.max(0L, duration - 1L)) : target;
        requestSeekInternal(session, clamped);
    }

    private static void startLoad(String source, ShOverlayConfig.ReferenceOverlay config) {
        stopVideo();
        releaseTexture();
        currentMedia = null;
        mediaWidth = 0;
        mediaHeight = 0;
        mediaDurationMs = 0L;
        gifFrameIndex = 0;
        gifFrameClockMs = 0L;
        animationLastNs = System.nanoTime();

        generation++;
        requestedSource = source;
        PENDING.set(null);
        int gen = generation;

        if (source.isEmpty()) {
            status = Status.IDLE;
            statusKey = KEY_IDLE;
            statusDetail = "";
            return;
        }
        ShOverlayReference.SourceKind kind = ShOverlayReference.classify(source);
        if (kind == ShOverlayReference.SourceKind.UNSUPPORTED) {
            setError(ShOverlayReference.hasWebpExtension(source) ? KEY_ERR_WEBP : KEY_ERR_UNSUPPORTED, "");
            return;
        }
        if (kind == ShOverlayReference.SourceKind.REMOTE_VIDEO) {
            setError(KEY_ERR_VIDEO_URL, "");
            return;
        }
        status = Status.LOADING;
        statusKey = KEY_LOADING;
        statusDetail = "";
        if (kind == ShOverlayReference.SourceKind.LOCAL_VIDEO) {
            startVideo(source, gen, config.videoPositionMs);
            return;
        }
        LOADER.submit(() -> PENDING.set(loadImageSource(source, kind, gen)));
    }

    private static void setError(String key, String detail) {
        status = Status.ERROR;
        statusKey = key;
        statusDetail = detail == null ? "" : detail;
    }

    private static void applyPendingResult() {
        LoadResult result = PENDING.getAndSet(null);
        if (result == null || result.generation != generation) {
            return;
        }
        if (result.errorKey != null) {
            setError(result.errorKey, result.errorDetail);
            return;
        }
        MediaData media = result.media;
        if (media == null || media.width <= 0 || media.height <= 0 || media.frames.length == 0) {
            setError(KEY_ERR_INVALID_IMAGE, "");
            return;
        }
        currentMedia = media;
        mediaWidth = media.width;
        mediaHeight = media.height;
        mediaDurationMs = 0L;
        gifFrameIndex = 0;
        gifFrameClockMs = 0L;
        animationLastNs = System.nanoTime();
        uploadFrame(media.frames[0], media.width, media.height);
        status = Status.READY;
        statusKey = media.animated ? KEY_READY_GIF : KEY_READY_IMAGE;
        statusDetail = "";
    }

    private static void tickMedia(ShOverlayConfig.ReferenceOverlay config) {
        if (currentMedia != null && currentMedia.animated && currentMedia.frames.length > 1) {
            long now = System.nanoTime();
            long dt = Math.min(250L, Math.max(0L, (now - animationLastNs) / 1_000_000L));
            animationLastNs = now;
            if (config.enabled || previewActive) {
                gifFrameClockMs += dt;
                int guard = 0;
                int frameCount = currentMedia.frames.length;
                while (guard++ < frameCount) {
                    int delay = currentMedia.delaysMs[gifFrameIndex];
                    if (delay <= 0) {
                        delay = 100;
                    }
                    if (gifFrameClockMs < delay) {
                        break;
                    }
                    gifFrameClockMs -= delay;
                    gifFrameIndex = (gifFrameIndex + 1) % frameCount;
                    uploadFrame(currentMedia.frames[gifFrameIndex], currentMedia.width, currentMedia.height);
                }
            } else {
                gifFrameClockMs = 0L;
            }
        }
        if (currentVideo != null) {
            tickVideo(config);
        }
    }

    private static void tickVideo(ShOverlayConfig.ReferenceOverlay config) {
        VideoSession session = currentVideo;
        if (session == null) {
            setMusicMute(false);
            return;
        }
        refreshVideoMasterVolume();
        if (session.errorKey != null) {
            String key = session.errorKey;
            String detail = session.errorDetail;
            stopVideo();
            releaseTexture();
            setError(key, detail);
            return;
        }
        if (session.generation != generation) {
            stopVideo();
            return;
        }
        long now = System.nanoTime();
        Minecraft minecraft = Minecraft.getInstance();
        if (session.metaReady) {
            if (session.width > 0) {
                mediaWidth = session.width;
            }
            if (session.height > 0) {
                mediaHeight = session.height;
            }
            if (session.durationMs > 0) {
                mediaDurationMs = session.durationMs;
            }
            // Статус «готово» должен появляться сразу после чтения метаданных, даже если
            // экран настроек ещё открыт и сам кадр пока не рисуется.
            if (status == Status.LOADING && session.width > 0 && session.height > 0) {
                status = Status.READY;
                statusKey = KEY_READY_VIDEO;
                statusDetail = "";
            }
        }
        boolean screenBlocks = minecraft != null && minecraft.screen != null && !previewActive;
        boolean visible = !screenBlocks && (config.enabled || previewActive)
                && now - videoLastRenderedNs <= VIDEO_VISIBLE_TIMEOUT_NS;
        setMusicMute(ShOverlayReference.shouldMuteMusicForVideo(session.metaReady, visible, false));
        boolean decodeAhead = visible && session.metaReady && !config.videoPaused && !videoEnded;
        session.setDemand(decodeAhead);
        if (!visible) {
            long pausedAt = videoClock.pause(now);
            videoClockMs = pausedAt;
            videoPlaying = false;
            return;
        }
        if (!session.metaReady) {
            return;
        }
        if (session.width <= 0 || session.height <= 0) {
            return;
        }
        long duration = Math.max(1L, mediaDurationMs);

        if (videoEnded) {
            if (config.videoLoop && !config.videoPaused) {
                requestSeekInternal(session, 0L);
            } else {
                videoPlaying = false;
            }
            return;
        }

        if (videoNeedsFirstFrame) {
            VideoFrame first = session.peekFirstFrame();
            int buffered = session.bufferedFrameCount();
            int prerollFrames = config.videoPaused ? 1 : VIDEO_PREROLL_FRAMES;
            boolean prerollReady = first != null && (buffered >= prerollFrames
                    || now - videoPrerollStartNs >= VIDEO_PREROLL_TIMEOUT_NS);
            if (!prerollReady) {
                videoPlaying = false;
                return;
            }
            long startMs = Math.max(videoClockMs, first.ptsMs);
            videoClock.setPosition(startMs);
            videoClockMs = startMs;
            videoNeedsFirstFrame = false;
            videoLastPtsMs = -1L;
            VideoFrame frame = session.pollFrameAt(videoClockMs);
            if (frame != null) {
                uploadAbgr(frame.abgr, frame.width, frame.height);
                session.recycleBuffer(frame.abgr);
                videoLastPtsMs = frame.ptsMs;
            }
            if (config.videoPaused) {
                videoPlaying = false;
                return;
            }
            videoClock.start(now);
            videoPlaying = true;
            return;
        }

        boolean paused = config.videoPaused;
        if (paused) {
            if (videoClock.isRunning()) {
                long pausedAt = videoClock.pause(now);
                videoClockMs = pausedAt;
            }
            videoPlaying = false;
        } else {
            if (!videoClock.isRunning()) {
                videoClock.start(now);
            }
            videoClockMs = videoClock.positionAt(now);
            videoPlaying = true;
        }

        VideoFrame toUpload = session.pollFrameAt(videoClockMs);
        if (toUpload != null) {
            uploadAbgr(toUpload.abgr, toUpload.width, toUpload.height);
            session.recycleBuffer(toUpload.abgr);
            videoLastPtsMs = toUpload.ptsMs;
        }

        if (!paused && session.eof && session.isQueueEmpty() && videoLastPtsMs >= 0
                && videoClockMs >= duration) {
            if (config.videoLoop) {
                requestSeekInternal(session, 0L);
            } else {
                long stopAt = Math.max(0L, duration - 1L);
                videoClock.setPosition(stopAt);
                videoClockMs = stopAt;
                videoPlaying = false;
                videoEnded = true;
            }
        }
    }

    private static void requestSeekInternal(VideoSession session, long positionMs) {
        if (session != currentVideo) {
            return;
        }
        long clamped = Math.max(0L, positionMs);
        session.requestSeek(clamped);
        videoClock.setPosition(clamped);
        videoClockMs = clamped;
        videoPlaying = false;
        videoSeekSerial++;
        videoLastPtsMs = -1L;
        videoNeedsFirstFrame = true;
        videoEnded = false;
        videoPrerollStartNs = System.nanoTime();
    }

    private static void stopVideo() {
        if (currentVideo != null) {
            currentVideo.cancel();
            currentVideo = null;
        }
        videoClock.setPosition(0L);
        videoClockMs = 0L;
        videoPlaying = false;
        setMusicMute(false);
        videoLastPtsMs = -1L;
        videoNeedsFirstFrame = true;
        videoEnded = false;
        videoPrerollStartNs = 0L;
        videoLastRenderedNs = 0L;
    }

    // ---------------------------------------------------------------------
    // Загрузка изображений
    // ---------------------------------------------------------------------

    private static LoadResult loadImageSource(String source, ShOverlayReference.SourceKind kind, int gen) {
        try {
            byte[] bytes;
            if (kind == ShOverlayReference.SourceKind.LOCAL_IMAGE) {
                Path path = Path.of(source);
                if (!Files.isRegularFile(path)) {
                    throw new LoadFailure(KEY_ERR_NOT_FOUND, source);
                }
                long size = Files.size(path);
                if (size > ShOverlayReference.MAX_REMOTE_BYTES) {
                    throw new LoadFailure(KEY_ERR_TOO_LARGE, Long.toString(size));
                }
                bytes = Files.readAllBytes(path);
            } else {
                bytes = loadRemoteImageBytes(source);
            }
            ShOverlayReference.ImageFormat format = ShOverlayReference.sniffImageFormat(bytes);
            if (format == ShOverlayReference.ImageFormat.WEBP) {
                throw new LoadFailure(KEY_ERR_WEBP, null);
            }
            if (format == ShOverlayReference.ImageFormat.UNKNOWN) {
                throw new LoadFailure(KEY_ERR_INVALID_IMAGE, null);
            }
            MediaData media = decodeImage(bytes, format);
            return LoadResult.ok(gen, media);
        } catch (LoadFailure failure) {
            return LoadResult.error(gen, failure.key, failure.detail);
        } catch (Exception e) {
            return LoadResult.error(gen, KEY_ERR_IO, e.getMessage());
        }
    }

    private static byte[] loadRemoteImageBytes(String source) throws LoadFailure {
        Path cache = cachePath(source);
        if (Files.isRegularFile(cache)) {
            try {
                byte[] cached = Files.readAllBytes(cache);
                ShOverlayReference.ImageFormat cachedFormat = ShOverlayReference.sniffImageFormat(cached);
                if (cachedFormat == ShOverlayReference.ImageFormat.PNG
                        || cachedFormat == ShOverlayReference.ImageFormat.JPEG
                        || cachedFormat == ShOverlayReference.ImageFormat.GIF) {
                    return cached;
                }
                Files.deleteIfExists(cache);
            } catch (IOException ignored) {
                // Повреждённый кэш будет перезаписан после повторной загрузки.
            }
        }

        byte[] initial = httpGet(source, ShOverlayReference.MAX_REMOTE_BYTES);
        ShOverlayReference.ImageFormat format = ShOverlayReference.sniffImageFormat(initial);
        byte[] imageBytes;
        if (format == ShOverlayReference.ImageFormat.PNG
                || format == ShOverlayReference.ImageFormat.JPEG
                || format == ShOverlayReference.ImageFormat.GIF) {
            imageBytes = initial;
        } else if (format == ShOverlayReference.ImageFormat.WEBP) {
            throw new LoadFailure(KEY_ERR_WEBP, null);
        } else {
            String html = new String(initial, StandardCharsets.UTF_8);
            String imageUrl = ShOverlayReference.extractOgImage(html);
            if (imageUrl == null || imageUrl.isBlank()) {
                throw new LoadFailure(KEY_ERR_NO_IMAGE, null);
            }
            byte[] downloaded = httpGet(imageUrl, ShOverlayReference.MAX_REMOTE_BYTES);
            ShOverlayReference.ImageFormat imageFormat = ShOverlayReference.sniffImageFormat(downloaded);
            if (imageFormat == ShOverlayReference.ImageFormat.WEBP) {
                throw new LoadFailure(KEY_ERR_WEBP, null);
            }
            if (imageFormat != ShOverlayReference.ImageFormat.PNG
                    && imageFormat != ShOverlayReference.ImageFormat.JPEG
                    && imageFormat != ShOverlayReference.ImageFormat.GIF) {
                throw new LoadFailure(KEY_ERR_INVALID_IMAGE, null);
            }
            imageBytes = downloaded;
        }
        writeCache(cache, imageBytes);
        return imageBytes;
    }

    private static byte[] httpGet(String url, long limit) throws LoadFailure {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(20))
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
                            + "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Safari/537.36 ShOverlay")
                    .header("Accept", "text/html,application/xhtml+xml,image/png,image/jpeg,image/gif,image/*,*/*;q=0.8")
                    .GET()
                    .build();
            HttpResponse<InputStream> response = HTTP.send(request, HttpResponse.BodyHandlers.ofInputStream());
            int code = response.statusCode();
            if (code < 200 || code >= 300) {
                try (InputStream ignored = response.body()) {
                    // Закрываем поток ответа.
                }
                throw new LoadFailure(KEY_ERR_HTTP, Integer.toString(code));
            }
            long effectiveLimit = limit;
            String contentType = response.headers().firstValue("Content-Type")
                    .map(value -> value.toLowerCase(Locale.ROOT))
                    .orElse("");
            if (contentType.startsWith("text/") || contentType.contains("html")) {
                effectiveLimit = Math.min(effectiveLimit, ShOverlayReference.MAX_HTML_BYTES);
            }
            try (InputStream in = response.body()) {
                return readLimited(in, effectiveLimit);
            }
        } catch (LoadFailure failure) {
            throw failure;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new LoadFailure(KEY_ERR_IO, "interrupted");
        } catch (Exception e) {
            throw new LoadFailure(KEY_ERR_IO, e.getMessage());
        }
    }

    private static byte[] readLimited(InputStream in, long limit) throws IOException, LoadFailure {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        long total = 0;
        int read;
        while ((read = in.read(buffer)) >= 0) {
            if (read == 0) {
                continue;
            }
            total += read;
            if (total > limit) {
                throw new LoadFailure(KEY_ERR_TOO_LARGE, Long.toString(total));
            }
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }

    private static Path cacheDirectory() {
        return FabricLoader.getInstance().getConfigDir().resolve("shoverlay-references");
    }

    private static Path cachePath(String source) {
        return cacheDirectory().resolve(ShOverlayReference.cacheFileName(source));
    }

    private static void writeCache(Path target, byte[] bytes) {
        Path temp = null;
        try {
            Files.createDirectories(target.getParent());
            temp = Files.createTempFile(target.getParent(), target.getFileName().toString(), ".tmp");
            Files.write(temp, bytes);
            try {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
            temp = null;
        } catch (IOException e) {
            ShOverlay.LOGGER.warn("Failed to write reference cache {}", target, e);
        } finally {
            if (temp != null) {
                try {
                    Files.deleteIfExists(temp);
                } catch (IOException ignored) {
                    // Ничего не делаем.
                }
            }
        }
    }

    // ---------------------------------------------------------------------
    // Декодирование изображений
    // ---------------------------------------------------------------------

    private static MediaData decodeImage(byte[] bytes, ShOverlayReference.ImageFormat format)
            throws LoadFailure {
        if (format == ShOverlayReference.ImageFormat.GIF) {
            return decodeGif(bytes);
        }
        try (ImageInputStream iis = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
            if (iis == null) {
                throw new LoadFailure(KEY_ERR_INVALID_IMAGE, null);
            }
            Iterator<ImageReader> readers = ImageIO.getImageReaders(iis);
            if (!readers.hasNext()) {
                throw new LoadFailure(KEY_ERR_INVALID_IMAGE, null);
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(iis, false, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width <= 0 || height <= 0) {
                    throw new LoadFailure(KEY_ERR_INVALID_IMAGE, null);
                }
                if ((long) width * height > ShOverlayReference.MAX_SOURCE_PIXELS) {
                    throw new LoadFailure(KEY_ERR_TOO_LARGE, width + "x" + height);
                }
                int subsampling = Math.max(1,
                        (int) Math.ceil(Math.max(width, height) / (double) ShOverlayReference.MAX_IMAGE_DIMENSION));
                ImageReadParam param = reader.getDefaultReadParam();
                if (subsampling > 1) {
                    param.setSourceSubsampling(subsampling, subsampling, 0, 0);
                }
                BufferedImage image = reader.read(0, param);
                if (image == null) {
                    throw new LoadFailure(KEY_ERR_INVALID_IMAGE, null);
                }
                int[] argb = toArgb(image);
                return new MediaData(image.getWidth(), image.getHeight(),
                        new int[][]{argb}, new int[]{0}, false);
            } finally {
                reader.dispose();
            }
        } catch (LoadFailure failure) {
            throw failure;
        } catch (Exception e) {
            throw new LoadFailure(KEY_ERR_INVALID_IMAGE, e.getMessage());
        }
    }

    private static MediaData decodeGif(byte[] bytes) throws LoadFailure {
        ImageReader reader = null;
        try (ImageInputStream iis = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
            if (iis == null) {
                throw new LoadFailure(KEY_ERR_INVALID_IMAGE, null);
            }
            Iterator<ImageReader> readers = ImageIO.getImageReadersByFormatName("gif");
            if (!readers.hasNext()) {
                throw new LoadFailure(KEY_ERR_INVALID_IMAGE, null);
            }
            reader = readers.next();
            reader.setInput(iis, false, false);
            int count = reader.getNumImages(true);
            if (count <= 0) {
                throw new LoadFailure(KEY_ERR_INVALID_IMAGE, null);
            }
            if (count > ShOverlayReference.MAX_GIF_FRAMES) {
                throw new LoadFailure(KEY_ERR_GIF_TOO_LARGE, Integer.toString(count));
            }
            int width = reader.getWidth(0);
            int height = reader.getHeight(0);
            if (width <= 0 || height <= 0) {
                throw new LoadFailure(KEY_ERR_INVALID_IMAGE, null);
            }
            if ((long) width * height > ShOverlayReference.MAX_SOURCE_PIXELS) {
                throw new LoadFailure(KEY_ERR_TOO_LARGE, width + "x" + height);
            }
            int[] target = ShOverlayReference.shrinkToFit(width, height,
                    ShOverlayReference.MAX_ANIMATED_DIMENSION, ShOverlayReference.MAX_ANIMATED_DIMENSION);
            int frameW = target[0];
            int frameH = target[1];
            if ((long) count * frameW * frameH > ShOverlayReference.MAX_GIF_TOTAL_PIXELS) {
                throw new LoadFailure(KEY_ERR_GIF_TOO_LARGE, count + " frames");
            }
            int[][] frames = new int[count][];
            int[] delays = new int[count];
            BufferedImage canvas = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            for (int i = 0; i < count; i++) {
                GifFrameMeta meta = readGifMeta(reader, i);
                BufferedImage frame = reader.read(i);
                if (frame == null) {
                    throw new LoadFailure(KEY_ERR_INVALID_IMAGE, null);
                }
                if (meta.width <= 0 || meta.height <= 0) {
                    meta = new GifFrameMeta(meta.left, meta.top, frame.getWidth(), frame.getHeight(),
                            meta.disposal, meta.delayMs);
                }
                BufferedImage previous = meta.disposal == 3 ? copyImage(canvas) : null;
                Graphics2D graphics = canvas.createGraphics();
                try {
                    graphics.drawImage(frame, meta.left, meta.top, null);
                } finally {
                    graphics.dispose();
                }
                BufferedImage scaled = scaleImage(canvas, frameW, frameH);
                frames[i] = toArgb(scaled);
                delays[i] = meta.delayMs;
                if (meta.disposal == 2) {
                    Graphics2D clear = canvas.createGraphics();
                    try {
                        clear.setComposite(AlphaComposite.Clear);
                        clear.fillRect(meta.left, meta.top, meta.width, meta.height);
                    } finally {
                        clear.dispose();
                    }
                } else if (meta.disposal == 3 && previous != null) {
                    Graphics2D restore = canvas.createGraphics();
                    try {
                        restore.drawImage(previous, 0, 0, null);
                    } finally {
                        restore.dispose();
                    }
                }
            }
            boolean animated = count > 1;
            return new MediaData(frameW, frameH, frames, delays, animated);
        } catch (LoadFailure failure) {
            throw failure;
        } catch (Exception e) {
            throw new LoadFailure(KEY_ERR_INVALID_IMAGE, e.getMessage());
        } finally {
            if (reader != null) {
                reader.dispose();
            }
        }
    }

    private static final class GifFrameMeta {
        final int left;
        final int top;
        final int width;
        final int height;
        final int disposal;
        final int delayMs;

        GifFrameMeta(int left, int top, int width, int height, int disposal, int delayMs) {
            this.left = left;
            this.top = top;
            this.width = width;
            this.height = height;
            this.disposal = disposal;
            this.delayMs = delayMs;
        }
    }

    private static GifFrameMeta readGifMeta(ImageReader reader, int index) {
        int left = 0;
        int top = 0;
        int width = 0;
        int height = 0;
        int disposal = 1;
        int delayMs = 100;
        try {
            IIOMetadata metadata = reader.getImageMetadata(index);
            if (metadata != null) {
                Node root = metadata.getAsTree("javax_imageio_gif_image_1.0");
                Node descriptor = findNode(root, "ImageDescriptor");
                if (descriptor != null) {
                    left = parseIntAttr(descriptor, "imageLeftPosition", 0);
                    top = parseIntAttr(descriptor, "imageTopPosition", 0);
                    width = parseIntAttr(descriptor, "imageWidth", 0);
                    height = parseIntAttr(descriptor, "imageHeight", 0);
                }
                Node control = findNode(root, "GraphicControlExtension");
                if (control != null) {
                    String method = attrValue(control, "disposalMethod");
                    if (method != null) {
                        if (method.contains("restoreToBackground")) {
                            disposal = 2;
                        } else if (method.contains("restoreToPrevious")) {
                            disposal = 3;
                        }
                    }
                    int hundredths = parseIntAttr(control, "delayTime", 0);
                    if (hundredths > 0) {
                        delayMs = Math.max(20, hundredths * 10);
                    }
                }
            }
        } catch (Exception ignored) {
            // Некорректные метаданные кадра: используем значения по умолчанию.
        }
        return new GifFrameMeta(left, top, width, height, disposal, delayMs);
    }

    private static String attrValue(Node node, String name) {
        NamedNodeMap attributes = node == null ? null : node.getAttributes();
        if (attributes == null) {
            return null;
        }
        Node attr = attributes.getNamedItem(name);
        return attr == null ? null : attr.getNodeValue();
    }

    private static int parseIntAttr(Node node, String name, int fallback) {
        try {
            String value = attrValue(node, name);
            return value == null ? fallback : Integer.parseInt(value.trim());
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    private static BufferedImage copyImage(BufferedImage source) {
        BufferedImage copy = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = copy.createGraphics();
        try {
            graphics.drawImage(source, 0, 0, null);
        } finally {
            graphics.dispose();
        }
        return copy;
    }

    private static Node findNode(Node node, String name) {
        if (node == null) {
            return null;
        }
        if (name.equals(node.getNodeName())) {
            return node;
        }
        NodeList children = node.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node found = findNode(children.item(i), name);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    private static BufferedImage scaleImage(BufferedImage source, int width, int height) {
        if (source.getWidth() == width && source.getHeight() == height) {
            return source;
        }
        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = output.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            graphics.drawImage(source, 0, 0, width, height, null);
        } finally {
            graphics.dispose();
        }
        return output;
    }

    private static int[] toArgb(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        return image.getRGB(0, 0, width, height, null, 0, width);
    }

    // ---------------------------------------------------------------------
    // Видео (JCodec, локальный MP4 H.264, звук AAC через Java Sound)
    // ---------------------------------------------------------------------

    private static void startVideo(String source, int gen, long initialSeekMs) {
        refreshVideoMasterVolume();
        VideoSession session = new VideoSession(gen, source, initialSeekMs);
        currentVideo = session;
        long startMs = session.initialSeekForPlayer();
        videoClock.setPosition(startMs);
        videoClockMs = startMs;
        videoPlaying = false;
        videoSeekSerial++;
        videoLastPtsMs = -1L;
        videoNeedsFirstFrame = true;
        videoEnded = false;
        videoPrerollStartNs = System.nanoTime();
        VIDEO_DECODER.submit(() -> runVideo(session));
        session.audio.start();
    }

    private static void runVideo(VideoSession session) {
        SeekableByteChannel channel = null;
        FrameGrab grab = null;
        long pendingSeek = session.initialSeekForPlayer();
        boolean metaRead = false;
        boolean freshGrab = false;
        VideoFrameConverter converter = new VideoFrameConverter(session);
        try {
            while (!session.cancelled) {
                long requested = session.takeSeekRequest();
                if (requested >= 0L) {
                    pendingSeek = requested;
                }
                if (grab == null) {
                    File file = new File(session.path);
                    if (!file.isFile()) {
                        session.fail(KEY_ERR_NOT_FOUND, session.path);
                        return;
                    }
                    channel = NIOUtils.readableChannel(file);
                    grab = FrameGrab.createFrameGrab(channel);
                    freshGrab = true;
                    if (!metaRead) {
                        metaRead = true;
                        DemuxerTrackMeta meta = grab.getVideoTrack().getMeta();
                        if (meta != null) {
                            Codec codec = meta.getCodec();
                            if (codec != null && codec != Codec.H264) {
                                session.fail(KEY_ERR_VIDEO_CODEC, String.valueOf(codec));
                                return;
                            }
                            double duration = meta.getTotalDuration();
                            long durationMs = duration > 0 ? Math.round(duration * 1000.0) : 0L;
                            session.durationMs = Math.max(1L, durationMs);
                            if (meta.getVideoCodecMeta() != null && meta.getVideoCodecMeta().getSize() != null) {
                                int w = meta.getVideoCodecMeta().getSize().getWidth();
                                int h = meta.getVideoCodecMeta().getSize().getHeight();
                                if (w > 0 && h > 0) {
                                    int[] fit = ShOverlayReference.shrinkToFit(w, h,
                                            ShOverlayReference.MAX_VIDEO_DIMENSION,
                                            ShOverlayReference.MAX_VIDEO_DIMENSION);
                                    session.width = fit[0];
                                    session.height = fit[1];
                                }
                            }
                        }
                        session.metaReady = true;
                    }
                }
                if (pendingSeek >= 0L) {
                    long seekMs = pendingSeek;
                    pendingSeek = -1L;
                    if (seekMs > 0L) {
                        double maxSeconds = session.durationMs > 0L
                                ? Math.max(0.0, session.durationMs / 1000.0 - 0.001)
                                : Double.MAX_VALUE;
                        grab.seekToSecondPrecise(Math.min(seekMs / 1000.0, maxSeconds));
                    } else if (!freshGrab) {
                        grab.seekToSecondPrecise(0.0);
                    }
                }
                freshGrab = false;
                if (session.cancelled) {
                    break;
                }

                long serial = session.currentSeekSerial();
                if (!session.awaitDemand(serial)) {
                    continue;
                }
                if (session.currentSeekSerial() != serial) {
                    continue;
                }
                PictureWithMetadata pictureWithMetadata = grab.getNativeFrameWithMetadata();
                if (pictureWithMetadata == null) {
                    session.markEof();
                    session.awaitSeekOrCancel();
                    continue;
                }
                long frameEndMs = Math.round(
                        (pictureWithMetadata.getTimestamp() + pictureWithMetadata.getDuration()) * 1000.0);
                if (frameEndMs > session.durationMs) {
                    session.durationMs = frameEndMs;
                }
                VideoFrame frame = converter.convert(pictureWithMetadata);
                if (frame == null) {
                    continue;
                }
                if (session.width <= 0 || session.height <= 0) {
                    session.width = frame.width;
                    session.height = frame.height;
                }
                if (!session.offerFrame(frame, serial)) {
                    session.recycleBuffer(frame.abgr);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            if (!session.cancelled) {
                session.fail(KEY_ERR_VIDEO, "interrupted");
            }
        } catch (JCodecException e) {
            if (!session.cancelled) {
                session.fail(KEY_ERR_VIDEO_CODEC, e.getMessage());
            }
        } catch (Exception e) {
            if (!session.cancelled) {
                session.fail(KEY_ERR_VIDEO, e.getMessage());
            }
        } finally {
            closeGrab(grab);
            closeChannel(channel);
        }
    }

    /**
     * Останавливает пул потоков H264-декодера JCodec (он не закрывается FrameGrab'ом).
     * Без этого каждый новый источник оставлял бы работающие демон-потоки декодера.
     */
    private static void closeGrab(FrameGrab grab) {
        if (grab == null) {
            return;
        }
        try {
            java.lang.reflect.Field decoderField = FrameGrab.class.getDeclaredField("decoder");
            decoderField.setAccessible(true);
            Object adaptor = decoderField.get(grab);
            if (adaptor == null) {
                return;
            }
            java.lang.reflect.Field h264Field = adaptor.getClass().getDeclaredField("decoder");
            h264Field.setAccessible(true);
            Object decoder = h264Field.get(adaptor);
            if (decoder == null) {
                return;
            }
            java.lang.reflect.Field poolField = decoder.getClass().getDeclaredField("tp");
            poolField.setAccessible(true);
            Object pool = poolField.get(decoder);
            if (pool instanceof ExecutorService executor) {
                executor.shutdownNow();
            }
        } catch (Throwable ignored) {
            // Внутренние поля JCodec могли измениться — закрытие канала всё равно выполнится.
        }
    }

    private static void closeChannel(SeekableByteChannel channel) {
        if (channel != null) {
            NIOUtils.closeQuietly(channel);
        }
    }

    /**
     * Конвертер кадров JCodec в ABGR, работающий в потоке декодера. Переиспользует
     * Picture/Transform/буферы и не использует AWT (BufferedImage/Graphics2D).
     */
    private static final class VideoFrameConverter {
        private final VideoSession session;
        private Picture rgb;
        private Transform transform;
        private ColorSpace colorSpace;
        private int[] sourcePixels = new int[0];

        VideoFrameConverter(VideoSession session) {
            this.session = session;
        }

        VideoFrame convert(PictureWithMetadata pictureWithMetadata) throws LoadFailure {
            Picture source = pictureWithMetadata.getPicture();
            if (source == null) {
                return null;
            }
            Picture cropped = source.cropped();
            int width = cropped.getWidth();
            int height = cropped.getHeight();
            if (width <= 0 || height <= 0) {
                return null;
            }
            ColorSpace color = cropped.getColor();
            if (transform == null || colorSpace != color) {
                Transform found;
                try {
                    found = ColorUtil.getTransform(color, ColorSpace.RGB);
                } catch (RuntimeException e) {
                    found = null;
                }
                if (found == null) {
                    throw new LoadFailure(KEY_ERR_VIDEO_CODEC, String.valueOf(color));
                }
                transform = found;
                colorSpace = color;
            }
            if (rgb == null || rgb.getWidth() != width || rgb.getHeight() != height) {
                rgb = Picture.create(width, height, ColorSpace.RGB);
            }
            transform.transform(cropped, rgb);
            byte[] data = rgb.getPlaneData(0);
            int[] fit = ShOverlayReference.shrinkToFit(width, height,
                    ShOverlayReference.MAX_VIDEO_DIMENSION, ShOverlayReference.MAX_VIDEO_DIMENSION);
            int outW = fit[0];
            int outH = fit[1];
            if (outW <= 0 || outH <= 0) {
                return null;
            }
            int pixels = width * height;
            int[] abgr;
            if (outW == width && outH == height) {
                abgr = session.acquireBuffer(pixels);
                if (abgr == null) {
                    abgr = new int[pixels];
                }
                packRgbToAbgr(data, abgr, pixels);
            } else {
                if (sourcePixels.length < pixels) {
                    sourcePixels = new int[pixels];
                }
                packRgbToAbgr(data, sourcePixels, pixels);
                int outPixels = outW * outH;
                abgr = session.acquireBuffer(outPixels);
                if (abgr == null) {
                    abgr = new int[outPixels];
                }
                ShOverlayReference.scaleAbgr(sourcePixels, width, height, abgr, outW, outH);
            }
            long ptsMs = Math.max(0L, Math.round(pictureWithMetadata.getTimestamp() * 1000.0));
            return new VideoFrame(ptsMs, outW, outH, abgr);
        }

        private static void packRgbToAbgr(byte[] data, int[] out, int pixels) {
            for (int i = 0, offset = 0; i < pixels; i++, offset += 3) {
                int r = (data[offset] & 0xFF) ^ 0x80;
                int g = (data[offset + 1] & 0xFF) ^ 0x80;
                int b = (data[offset + 2] & 0xFF) ^ 0x80;
                out[i] = 0xFF000000 | (b << 16) | (g << 8) | r;
            }
        }
    }

    // ---------------------------------------------------------------------
    // Текстура
    // ---------------------------------------------------------------------

    private static int[] uploadScratch = new int[0];

    /** Загрузка изображения/GIF: пиксели приходят в ARGB и конвертируются один раз при смене кадра. */
    private static void uploadFrame(int[] argb, int width, int height) {
        if (argb == null || width <= 0 || height <= 0 || argb.length < width * height) {
            return;
        }
        int pixelCount = width * height;
        if (uploadScratch.length < pixelCount) {
            uploadScratch = new int[pixelCount];
        }
        int[] abgr = uploadScratch;
        for (int i = 0; i < pixelCount; i++) {
            int c = argb[i];
            abgr[i] = (c & 0xFF00FF00) | ((c & 0xFF) << 16) | ((c >>> 16) & 0xFF);
        }
        uploadPixels(abgr, width, height);
    }

    /** Загрузка кадра видео: пиксели уже в ABGR, копируются в NativeImage без попиксельной конвертации. */
    private static void uploadAbgr(int[] abgr, int width, int height) {
        if (abgr == null || width <= 0 || height <= 0 || abgr.length < width * height) {
            return;
        }
        uploadPixels(abgr, width, height);
    }

    private static void uploadPixels(int[] abgr, int width, int height) {
        Minecraft client = Minecraft.getInstance();
        if (client == null) {
            return;
        }
        int pixelCount = width * height;
        if (texture != null && (textureWidth != width || textureHeight != height)) {
            releaseTexture();
        }
        if (texture == null) {
            TextureManager textureManager = client.getTextureManager();
            NativeImage image = new NativeImage(width, height, true);
            IntBuffer buffer = MemoryUtil.memIntBuffer(image.getPointer(), pixelCount);
            buffer.clear();
            buffer.put(abgr, 0, pixelCount);
            DynamicTexture dynamicTexture = new DynamicTexture(() -> "ShOverlay reference", image);
            textureManager.register(TEXTURE_ID, dynamicTexture);
            texture = dynamicTexture;
            textureImage = image;
            textureBuffer = buffer;
            textureWidth = width;
            textureHeight = height;
        } else if (textureImage != null && textureBuffer != null) {
            textureBuffer.clear();
            textureBuffer.put(abgr, 0, pixelCount);
            texture.upload();
        }
    }

    private static void releaseTexture() {
        if (texture != null) {
            Minecraft client = Minecraft.getInstance();
            if (client != null) {
                client.getTextureManager().release(TEXTURE_ID);
            } else {
                texture.close();
            }
            texture = null;
            textureImage = null;
        }
        textureBuffer = null;
        textureWidth = 0;
        textureHeight = 0;
    }
}
