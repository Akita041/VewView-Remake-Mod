package lk.vexview.client.perf;

import java.nio.file.Path;
import lk.vexview.core.perf.RenderPerfSampler;

/**
 * Optional render-performance sampling (enabled via VEXVIEW_PERF_* env vars).
 */
public final class RenderPerf {
    private static RenderPerfSampler sampler;
    private static long lastFrameNanos;
    private static boolean enabled;

    private RenderPerf() {
    }

    public static void init() {
        if (!"1".equals(System.getenv("VEXVIEW_PERF_ENABLED")) || enabled) {
            return;
        }
        long duration = 60L;
        String durationStr = System.getenv("VEXVIEW_PERF_DURATION");
        if (durationStr != null && !durationStr.isEmpty()) {
            try {
                duration = Long.parseLong(durationStr);
            } catch (NumberFormatException ignored) {
            }
        }
        String dump = System.getenv("VEXVIEW_PERF_DUMP");
        if (dump == null || dump.isEmpty()) {
            System.err.println("[VexView-Remake] RenderPerf enabled but VEXVIEW_PERF_DUMP missing");
            return;
        }
        sampler = new RenderPerfSampler(duration, Path.of(dump));
        lastFrameNanos = 0L;
        enabled = true;
        if (lk.vexview.VexConfig.debug) System.out.println("[VexView-Remake] RenderPerf sampling started: " + duration + "s -> " + dump);
    }

    public static void recordJoin() {
        if (sampler != null) {
            sampler.recordJoinEpoch(System.currentTimeMillis());
        }
    }

    public static void renderFrame() {
        if (sampler == null) {
            return;
        }
        long now = System.nanoTime();
        if (lastFrameNanos != 0L) {
            sampler.recordFrame((double) (now - lastFrameNanos) / 1000000.0);
        }
        lastFrameNanos = now;
        if (!sampler.isSampling()) {
            sampler.dump();
            sampler = null;
            if (lk.vexview.VexConfig.debug) System.out.println("[VexView-Remake] RenderPerf sampling finished");
        }
    }
}
