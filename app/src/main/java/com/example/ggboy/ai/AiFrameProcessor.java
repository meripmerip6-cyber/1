package com.example.ggboy.ai;

import android.content.Context;
import android.graphics.Bitmap;
import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/** Non-blocking latest-frame-wins ONNX inference queue. */
public final class AiFrameProcessor implements AutoCloseable {
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final AtomicBoolean busy = new AtomicBoolean(false);
    private final AtomicReference<Bitmap> latest = new AtomicReference<>();
    private volatile NeuralOnnxEngine engine;
    private volatile boolean enabled;

    public AiFrameProcessor(Context context) {
        File model = new File(new File(context.getFilesDir(), "models"),
                NeuralOnnxEngine.MODEL_FILE);
        if (model.isFile()) {
            try { engine = new NeuralOnnxEngine(model); enabled = true; }
            catch (Exception ignored) { enabled = false; }
        }
    }
    public boolean isEnabled() { return enabled; }
    public Bitmap getLatestEnhancedFrame() { return latest.get(); }

    public void submit(byte[] rgba) {
        if (!enabled || rgba == null || !busy.compareAndSet(false, true)) return;
        byte[] copy = rgba.clone();
        worker.execute(() -> {
            try {
                Bitmap next = engine.enhance(copy);
                Bitmap old = latest.getAndSet(next);
                if (old != null && !old.isRecycled()) old.recycle();
            } catch (Exception ignored) {
                // Keep displaying the original frame if inference fails.
            } finally { busy.set(false); }
        });
    }
    @Override public void close() {
        enabled = false;
        worker.shutdownNow();
        NeuralOnnxEngine e = engine;
        engine = null;
        if (e != null) try { e.close(); } catch (Exception ignored) {}
        Bitmap b = latest.getAndSet(null);
        if (b != null && !b.isRecycled()) b.recycle();
    }
}
