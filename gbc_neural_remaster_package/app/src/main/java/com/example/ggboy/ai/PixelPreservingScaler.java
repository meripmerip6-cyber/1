package com.example.ggboy.ai;

/**
 * Integer nearest-neighbour scaler for GB/GBC frames.
 * This is a deterministic pixel-preserving scaler, NOT an AI model.
 * Input/output are packed RGBA byte arrays.
 */
public final class PixelPreservingScaler {
    private PixelPreservingScaler() {}

    public static byte[] scaleRgba(byte[] src, int width, int height, int factor) {
        if (src == null) throw new IllegalArgumentException("src is null");
        if (width <= 0 || height <= 0 || factor < 1 || factor > 8)
            throw new IllegalArgumentException("invalid dimensions or scale factor");
        long expected = (long) width * height * 4;
        if (src.length != expected) throw new IllegalArgumentException("RGBA buffer length mismatch");
        int outWidth = Math.multiplyExact(width, factor);
        int outHeight = Math.multiplyExact(height, factor);
        byte[] out = new byte[Math.multiplyExact(Math.multiplyExact(outWidth, outHeight), 4)];
        for (int y = 0; y < outHeight; y++) {
            int sy = y / factor;
            for (int x = 0; x < outWidth; x++) {
                int si = (sy * width + (x / factor)) * 4;
                int di = (y * outWidth + x) * 4;
                out[di] = src[si];
                out[di + 1] = src[si + 1];
                out[di + 2] = src[si + 2];
                out[di + 3] = src[si + 3];
            }
        }
        return out;
    }
}
