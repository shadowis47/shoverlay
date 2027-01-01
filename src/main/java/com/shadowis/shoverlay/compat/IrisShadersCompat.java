package com.shadowis.shoverlay.compat;

import com.shadowis.shoverlay.ShOverlay;
import com.shadowis.shoverlay.ShOverlayIrisProperties;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Опциональная интеграция с Iris Shaders (id {@code iris}): запись {@code enableShaders}
 * и {@code shaderPack} в {@code config/iris.properties}, список установленных шейдерпаков
 * и безопасное живое применение через кэшированную рефлексию
 * ({@code net.irisshaders.iris.Iris}: {@code getIrisConfig()}, {@code IrisConfig.setShadersEnabled},
 * {@code setShaderPackName}, {@code save}, {@code Iris.reload()}). Код Iris не копируется
 * и не линкуется; без Iris интеграция просто отключается без исключений.
 */
public final class IrisShadersCompat {
    public static final String MOD_ID = "iris";

    private static final String IRIS_CLASS = "net.irisshaders.iris.Iris";
    private static final String IRIS_CONFIG_CLASS = "net.irisshaders.iris.config.IrisConfig";

    private static final Object REFLECTION_LOCK = new Object();
    private static volatile boolean reflectionProbed;
    private static volatile boolean reflectionErrorLogged;
    private static volatile Method getIrisConfigMethod;
    private static volatile Method setShadersEnabledMethod;
    private static volatile Method setShaderPackNameMethod;
    private static volatile Method saveConfigMethod;
    private static volatile Method reloadMethod;

    /** Результат применения: файл записан и удалось ли применить настройки в Iris без перезапуска. */
    public record ApplyResult(boolean written, boolean live) {
    }

    private IrisShadersCompat() {
    }

    public static boolean isInstalled() {
        return FabricLoader.getInstance().isModLoaded(MOD_ID);
    }

    public static Optional<String> version() {
        return FabricLoader.getInstance()
                .getModContainer(MOD_ID)
                .map(container -> container.getMetadata().getVersion().getFriendlyString());
    }

    /** Список шейдерпаков из папки {@code shaderpacks} (zip-архивы и папки, кроме отключённых). */
    public static List<String> shaderPacks() {
        Path dir = FabricLoader.getInstance().getGameDir().resolve("shaderpacks");
        List<String> packs = new ArrayList<>();
        if (!Files.isDirectory(dir)) {
            return packs;
        }
        try (Stream<Path> entries = Files.list(dir)) {
            entries.forEach(entry -> {
                String name = entry.getFileName().toString();
                if (name.startsWith(".")) {
                    return;
                }
                String lower = name.toLowerCase(Locale.ROOT);
                if (Files.isDirectory(entry)) {
                    if (!lower.endsWith(".disabled")) {
                        packs.add(name);
                    }
                } else if (Files.isRegularFile(entry)) {
                    if (lower.endsWith(".zip")) {
                        packs.add(name);
                    }
                }
            });
        } catch (IOException e) {
            ShOverlay.LOGGER.warn("Failed to list shaderpacks in {}", dir, e);
        }
        packs.sort(String.CASE_INSENSITIVE_ORDER);
        return packs;
    }

    /**
     * Записывает настройки в {@code config/iris.properties} и, если Iris установлен,
     * пытается сразу применить их через Iris API (кэшированная рефлексия).
     */
    public static ApplyResult applyNow(boolean shadersEnabled, String shaderPack) {
        boolean written = writeConfig(shadersEnabled, shaderPack);
        boolean live = written && isInstalled() && applyRuntime(shadersEnabled, shaderPack);
        return new ApplyResult(written, live);
    }

    /** Только запись {@code config/iris.properties} (без рефлексии Iris). */
    public static boolean writeConfig(boolean shadersEnabled, String shaderPack) {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("iris.properties");
        try {
            String existing = Files.exists(file)
                    ? Files.readString(file, StandardCharsets.UTF_8)
                    : "";
            String updated = ShOverlayIrisProperties.withSettings(existing, shadersEnabled, shaderPack);
            writeAtomically(file, updated);
            return true;
        } catch (IOException | RuntimeException e) {
            ShOverlay.LOGGER.warn("Failed to write Iris config {}", file, e);
            return false;
        }
    }

    /**
     * Применяет настройки к уже загруженному Iris через рефлексию и перезагружает шейдеры.
     * Возвращает {@code false}, если Iris не инициализирован или API недоступно.
     */
    public static boolean applyRuntime(boolean shadersEnabled, String shaderPack) {
        prepareReflection();
        if (getIrisConfigMethod == null || setShadersEnabledMethod == null
                || setShaderPackNameMethod == null || saveConfigMethod == null || reloadMethod == null) {
            return false;
        }
        try {
            Object config = getIrisConfigMethod.invoke(null);
            if (config == null) {
                return false;
            }
            setShadersEnabledMethod.invoke(config, shadersEnabled);
            if (shaderPack != null && !shaderPack.isBlank()) {
                setShaderPackNameMethod.invoke(config, shaderPack.trim());
            }
            saveConfigMethod.invoke(config);
            reloadMethod.invoke(null);
            return true;
        } catch (Throwable e) {
            if (!reflectionErrorLogged) {
                reflectionErrorLogged = true;
                ShOverlay.LOGGER.warn("Iris runtime apply failed; settings will apply on next launch", e);
            }
            return false;
        }
    }

    private static void prepareReflection() {
        if (reflectionProbed) {
            return;
        }
        synchronized (REFLECTION_LOCK) {
            if (reflectionProbed) {
                return;
            }
            try {
                ClassLoader loader = IrisShadersCompat.class.getClassLoader();
                Class<?> iris = Class.forName(IRIS_CLASS, false, loader);
                Class<?> config = Class.forName(IRIS_CONFIG_CLASS, false, loader);
                getIrisConfigMethod = iris.getMethod("getIrisConfig");
                reloadMethod = iris.getMethod("reload");
                setShadersEnabledMethod = config.getMethod("setShadersEnabled", boolean.class);
                setShaderPackNameMethod = config.getMethod("setShaderPackName", String.class);
                saveConfigMethod = config.getMethod("save");
            } catch (Throwable e) {
                if (!reflectionErrorLogged) {
                    reflectionErrorLogged = true;
                    ShOverlay.LOGGER.warn("Iris reflection API not available; using file-only integration", e);
                }
            } finally {
                reflectionProbed = true;
            }
        }
    }

    private static void writeAtomically(Path target, String text) throws IOException {
        Files.createDirectories(target.getParent());
        Path temp = target.resolveSibling(target.getFileName() + ".shoverlay.tmp");
        Files.writeString(temp, text, StandardCharsets.UTF_8);
        try {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
