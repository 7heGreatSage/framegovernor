package dev.framegovernor;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL33;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Measures frames once per second and sets how hard to cut back (0 = off, 3 = most). */
public final class Governor {
    public static int targetFps = 60;
    public static boolean chunkPacing = true;
    public static boolean distanceDetail = true;
    public static boolean showMessages = true;

    private static int level;
    private static boolean gpuBound;

    private static final int SLOTS = 8;
    private static int[] queries;
    private static final boolean[] pending = new boolean[SLOTS];
    private static int slot;
    private static boolean timing;

    private static long windowStart, gpuNanos;
    private static int frames, gpuSamples, goodSeconds;

    static { loadConfig(); }

    private static void loadConfig() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("framegovernor.properties");
        Properties p = new Properties();
        try {
            if (Files.exists(file)) {
                try (Reader r = Files.newBufferedReader(file)) { p.load(r); }
            }
            p.putIfAbsent("targetFps", "60");
            p.putIfAbsent("chunkPacing", "true");
            p.putIfAbsent("distanceDetail", "true");
            p.putIfAbsent("showMessages", "true");
            try (Writer w = Files.newBufferedWriter(file)) { p.store(w, "Frame Governor"); }
            targetFps = Math.max(20, Integer.parseInt(p.getProperty("targetFps").trim()));
        } catch (IOException | NumberFormatException e) {
            System.err.println("[FrameGovernor] Config error, using defaults: " + e);
        }
        chunkPacing = Boolean.parseBoolean(p.getProperty("chunkPacing", "true"));
        distanceDetail = Boolean.parseBoolean(p.getProperty("distanceDetail", "true"));
        showMessages = Boolean.parseBoolean(p.getProperty("showMessages", "true"));
    }

    // GPU timestamps don't conflict with the game's own GPU timer.
    public static void frameStart() {
        if (queries == null) {
            queries = new int[SLOTS * 2];
            GL15.glGenQueries(queries);
        }
        collect();
        timing = !pending[slot];
        if (timing) GL33.glQueryCounter(queries[slot * 2], GL33.GL_TIMESTAMP);
    }

    public static void frameEnd() {
        if (timing) {
            GL33.glQueryCounter(queries[slot * 2 + 1], GL33.GL_TIMESTAMP);
            pending[slot] = true;
            slot = (slot + 1) % SLOTS;
        }
        frames++;
        long now = System.nanoTime();
        if (windowStart == 0) windowStart = now;
        if (now - windowStart >= 1_000_000_000L) evaluate(now);
    }

    private static void collect() {
        for (int i = 0; i < SLOTS; i++) {
            if (!pending[i]) continue;
            if (GL15.glGetQueryObjecti(queries[i * 2 + 1], GL15.GL_QUERY_RESULT_AVAILABLE) == 0) continue;
            gpuNanos += GL33.glGetQueryObjecti64(queries[i * 2 + 1], GL15.GL_QUERY_RESULT)
                    - GL33.glGetQueryObjecti64(queries[i * 2], GL15.GL_QUERY_RESULT);
            gpuSamples++;
            pending[i] = false;
        }
    }

    private static void evaluate(long now) {
        double seconds = (now - windowStart) / 1e9;
        double fps = frames / seconds;
        double frameNanos = (now - windowStart) / (double) frames;
        double gpuLoad = gpuSamples == 0 ? 0 : (gpuNanos / (double) gpuSamples) / frameNanos;
        Minecraft mc = Minecraft.getInstance();

        int old = level;
        // Ignore menus, pause and unfocused windows.
        if (mc.level != null && mc.screen == null && mc.isWindowActive()) {
            if (fps < targetFps * 0.9) {
                gpuBound = gpuLoad > 0.85;
                level = Math.min(3, level + 1);
                goodSeconds = 0;
            } else if (fps >= targetFps * 0.98 && ++goodSeconds >= 5) {
                level = Math.max(0, level - 1);
                goodSeconds = 0;
            }
        }
        if (showMessages && old != level && mc.player != null) {
            mc.player.displayClientMessage(Component.literal(String.format(
                    "Frame Governor: level %d, %s-limited (%.0f FPS, GPU %.0f%%)",
                    level, gpuBound ? "GPU" : "CPU", fps, Math.min(100, gpuLoad * 100))), true);
        }
        windowStart = now;
        frames = 0;
        gpuNanos = 0;
        gpuSamples = 0;
    }

    /** Max chunks per tick to request. Only limited when the CPU is the bottleneck. */
    public static float chunkCap() {
        if (!chunkPacing || gpuBound || level == 0) return 64f;
        return level == 1 ? 9f : level == 2 ? 5f : 2f;
    }

    public static double particleDistance() {
        if (!distanceDetail || level == 0) return Double.MAX_VALUE;
        return level == 1 ? 48 : level == 2 ? 32 : 24;
    }

    public static double smallEntityDistance() {
        if (!distanceDetail || level == 0) return Double.MAX_VALUE;
        return level == 1 ? 64 : level == 2 ? 48 : 32;
    }
}
