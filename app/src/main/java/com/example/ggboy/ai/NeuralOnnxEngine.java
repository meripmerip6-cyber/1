package com.example.ggboy.ai;

import android.graphics.Bitmap;
import android.graphics.Color;
import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtSession;
import java.io.File;
import java.nio.FloatBuffer;
import java.util.Collections;

/** ONNX adapter: input [1,3,144,160] RGB float [0,1], output [1,3,H,W]. */
public final class NeuralOnnxEngine implements AutoCloseable {
    public static final String MODEL_FILE = "gbc_upscaler.onnx";
    private static final int W = 160, H = 144;
    private final OrtEnvironment env;
    private final OrtSession session;
    private final String inputName;

    public NeuralOnnxEngine(File model) throws Exception {
        if (model == null || !model.isFile() || model.length() == 0)
            throw new IllegalArgumentException("Missing ONNX model: " + model);
        env = OrtEnvironment.getEnvironment();
        OrtSession.SessionOptions options = new OrtSession.SessionOptions();
        try { session = env.createSession(model.getAbsolutePath(), options); }
        finally { options.close(); }
        if (session.getInputNames().size() != 1) {
            session.close();
            throw new IllegalArgumentException("Expected one model input.");
        }
        inputName = session.getInputNames().iterator().next();
    }

    public Bitmap enhance(byte[] rgba) throws Exception {
        if (rgba == null || rgba.length != W * H * 4)
            throw new IllegalArgumentException("Expected 160x144 RGBA.");
        int plane = W * H;
        float[] data = new float[plane * 3];
        for (int i = 0; i < plane; i++) {
            int p = i * 4;
            data[i] = (rgba[p] & 255) / 255f;
            data[plane + i] = (rgba[p + 1] & 255) / 255f;
            data[2 * plane + i] = (rgba[p + 2] & 255) / 255f;
        }
        try (OnnxTensor tensor = OnnxTensor.createTensor(
                    env, FloatBuffer.wrap(data), new long[]{1, 3, H, W});
             OrtSession.Result result = session.run(
                    Collections.singletonMap(inputName, tensor))) {
            if (result.size() < 1 || !(result.get(0) instanceof OnnxTensor))
                throw new IllegalStateException("Expected float tensor output.");
            OnnxTensor outTensor = (OnnxTensor) result.get(0);
            long[] shape = outTensor.getInfo().getShape();
            if (shape.length != 4 || shape[0] != 1 || shape[1] != 3 ||
                    shape[2] <= 0 || shape[3] <= 0)
                throw new IllegalStateException("Expected output [1,3,H,W].");
            int oh = Math.toIntExact(shape[2]), ow = Math.toIntExact(shape[3]);
            float[] out = (float[]) outTensor.getValue();
            if (out.length != 3 * ow * oh) throw new IllegalStateException("Bad output length.");
            int n = ow * oh;
            int[] pixels = new int[n];
            for (int i = 0; i < n; i++)
                pixels[i] = Color.rgb(channel(out[i]), channel(out[n+i]), channel(out[2*n+i]));
            Bitmap bitmap = Bitmap.createBitmap(ow, oh, Bitmap.Config.ARGB_8888);
            bitmap.setPixels(pixels, 0, ow, 0, 0, ow, oh);
            return bitmap;
        }
    }

    private static int channel(float x) {
        if (Float.isNaN(x) || Float.isInfinite(x)) return 0;
        return Math.max(0, Math.min(255, Math.round(x * 255f)));
    }
    @Override public void close() throws Exception { session.close(); }
}
