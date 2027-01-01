package com.example.ggboy.ai;

/**
 * Conservative scene-change gate for temporal processing.
 * It only reports whether two same-sized RGBA frames are sufficiently similar.
 * It intentionally does not blend frames: naive blending causes motion ghosting.
 */
public final class TemporalFrameGate {
    private TemporalFrameGate() {}

    public static boolean isStable(byte[] previous, byte[] current,
                                   int width, int height, double maxMeanAbsoluteDelta) {
        if (previous == null || current == null || previous.length != current.length) return false;
        if (width <= 0 || height <= 0 || previous.length != (long) width * height * 4) return false;
        if (maxMeanAbsoluteDelta < 0 || maxMeanAbsoluteDelta > 255) return false;
        long sum = 0;
        // Sample RGB only; alpha is not part of scene similarity.
        int pixels = width * height;
        int stride = Math.max(1, pixels / 4096);
        long samples = 0;
        for (int p = 0; p < pixels; p += stride) {
            int i = p * 4;
            sum += Math.abs((previous[i] & 255) - (current[i] & 255));
            sum += Math.abs((previous[i + 1] & 255) - (current[i + 1] & 255));
            sum += Math.abs((previous[i + 2] & 255) - (current[i + 2] & 255));
            samples += 3;
        }
        return samples > 0 && ((double) sum / samples) <= maxMeanAbsoluteDelta;
    }
}
