package lk.vexview.core.perf;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Samples render frame times and dumps a JSON report. See c.h (RenderPerf).
 */
public final class RenderPerfSampler {
    private final long durationNanos;
    private long startNanos;
    private boolean started;
    private final Path dumpFile;
    private final List<Double> frameMs = new ArrayList<>();
    private final List<long[]> stalls = new ArrayList<>();
    private long joinEpochMs;
    private boolean finished;

    public RenderPerfSampler(long durationSeconds, Path dumpFile) {
        if (durationSeconds <= 0L) {
            throw new IllegalArgumentException("durationSeconds must be positive");
        }
        this.durationNanos = durationSeconds * 1000000000L;
        this.dumpFile = Objects.requireNonNull(dumpFile, "dumpFile");
    }

    public boolean isSampling() {
        if (this.finished) {
            return false;
        }
        if (!this.started) {
            return true;
        }
        return System.nanoTime() - this.startNanos < this.durationNanos;
    }

    public void recordFrame(double frameMs) {
        if (this.finished) {
            return;
        }
        long now = System.nanoTime();
        if (!this.started) {
            this.started = true;
            this.startNanos = now;
        }
        if (now - this.startNanos >= this.durationNanos) {
            return;
        }
        if (frameMs < 0.0) {
            return;
        }
        this.frameMs.add(frameMs);
        if (frameMs > 50.0) {
            this.stalls.add(new long[]{System.currentTimeMillis(), Math.round(frameMs)});
        }
    }

    public void recordJoinEpoch(long epochMs) {
        if (this.finished) {
            return;
        }
        this.joinEpochMs = epochMs;
    }

    public void dump() {
        if (this.finished) {
            return;
        }
        this.finished = true;
        try {
            Files.createDirectories(this.dumpFile.toAbsolutePath().getParent());
            double avg = 0.0;
            double p50 = 0.0;
            double p95 = 0.0;
            double max = 0.0;
            long over50 = 0L;
            int count = this.frameMs.size();
            if (count > 0) {
                double[] sorted = this.frameMs.stream().mapToDouble(Double::doubleValue).sorted().toArray();
                double sum = 0.0;
                for (double sample : sorted) {
                    sum += sample;
                    if (sample > 50.0) {
                        over50++;
                    }
                }
                avg = sum / (double) count;
                p50 = percentile(sorted, 0.5);
                p95 = percentile(sorted, 0.95);
                max = sorted[count - 1];
            }
            StringBuilder sb = new StringBuilder("{\n");
            sb.append("  \"durationSeconds\": ").append(this.durationNanos / 1000000000L)
              .append(",\n  \"frameCount\": ").append(count)
              .append(",\n  \"frameMs\": {\"avg\": ").append(round3(avg))
              .append(", \"p50\": ").append(round3(p50))
              .append(", \"p95\": ").append(round3(p95))
              .append(", \"max\": ").append(round3(max))
              .append("},\n  \"stallThresholdMs\": ").append(50.0)
              .append(",\n  \"over50msFrames\": ").append(over50)
              .append(",\n  \"over50msRatio\": ").append(count == 0 ? 0.0 : round3((double) over50 / (double) count))
              .append(",\n  \"joinEpochMs\": ").append(this.joinEpochMs)
              .append(",\n  \"stalls\": [");
            for (int i = 0; i < this.stalls.size(); i++) {
                long[] stall = this.stalls.get(i);
                if (i > 0) {
                    sb.append(",");
                }
                sb.append("\n    {\"epochMs\": ").append(stall[0]).append(", \"frameMs\": ").append(stall[1]).append("}");
            }
            sb.append("\n  ]\n}\n");
            Files.writeString(this.dumpFile, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("[VexView-Remake] RenderPerfSampler dump failed: " + e.getMessage());
        }
    }

    private static double percentile(double[] sorted, double quantile) {
        if (sorted.length == 0) {
            return 0.0;
        }
        double pos = quantile * (double) (sorted.length - 1);
        int lo = (int) Math.floor(pos);
        int hi = (int) Math.ceil(pos);
        if (lo == hi) {
            return sorted[lo];
        }
        return sorted[lo] + (sorted[hi] - sorted[lo]) * (pos - (double) lo);
    }

    private static double round3(double value) {
        return (double) Math.round(value * 1000.0) / 1000.0;
    }
}
