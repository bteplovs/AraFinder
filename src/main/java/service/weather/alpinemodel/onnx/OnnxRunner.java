package service.weather.alpinemodel.onnx;

import ai.onnxruntime.*;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Map;

/**
 * Wrapper class for running inference on an ONNX model using the ONNX Java Runtime API
 * <p>
 * This class initialises the runtime environment and loads the model from a class path
 */
public class OnnxRunner implements AutoCloseable {

    public static final int INPUT_SEQ = 168;
    public static final int INPUT_FEAT = 48;
    public static final int OUTPUT_HORIZON = 48;
    public static final int OUTPUT_FEATS = 8;

    private final OrtEnvironment env = OrtEnvironment.getEnvironment();
    private final OrtSession session;
    private final String inputName;
    private final String outputName;

    private OnnxRunner(OrtSession session) {
        this.session = session;
        this.inputName = session.getInputNames().iterator().next();
        this.outputName = session.getOutputNames().iterator().next();
    }

    public static OnnxRunner fromBytes(byte[] modelBytes) throws OrtException {
        var env = OrtEnvironment.getEnvironment();
        try (var opts = new OrtSession.SessionOptions()) {
            opts.setIntraOpNumThreads(Runtime.getRuntime().availableProcessors());
            opts.setInterOpNumThreads(1);
            return new OnnxRunner(env.createSession(modelBytes, opts));
        }
    }

    public static OnnxRunner fromResource(String resourcePath) throws Exception {
        try (InputStream in =
                Thread.currentThread().getContextClassLoader().getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new Exception("Model not found: " + resourcePath);
            }
            return fromBytes(in.readAllBytes());
        }
    }

    /**
     * Runs inference on a flattened input array and returns the model output as a 1D float array
     * @param flat flattened float of input size (n * seqLen * feat)
     * @param n batch size * @param seqLen sequence length
     * @param feat feature dimension * @return flattened output array from the model
     * @throws OrtException if the model run fails */
    public float[] inferNHF(float[] flat, int n, int seqLen, int feat) throws OrtException {
        long total = 1L * n * seqLen * feat;
        if (flat.length != total) {
            throw new IllegalArgumentException("flat.length != total");
        }
        int bytes = Math.toIntExact(total * (long) Float.BYTES);
        ByteBuffer bb = ByteBuffer.allocateDirect(bytes).order(ByteOrder.nativeOrder());
        FloatBuffer fb = bb.asFloatBuffer();
        fb.put(flat).rewind();
        long[] shape = new long[] {n, seqLen, feat};
        try (OnnxTensor t = OnnxTensor.createTensor(env, fb, shape);
                OrtSession.Result result = session.run(Map.of(inputName, t))) {
            Object out = result.get(0).getValue();
            if (out instanceof float[][] o2) {
                return o2[0];
            }
            if (out instanceof float[][][] o3) {
                return flatten2d(o3[0]);
            }
            if (out instanceof float[] o1) {
                return o1;
            }
            throw new IllegalStateException("Unexpected type: " + out.getClass());
        }
    }

    /**
     * Flattens a 2D float array into a contiguous 1D array
     * @param x the 2D float array * @return y the contiguous 1D array
     */
    private static float[] flatten2d(float[][] x) {
        int n = x.length;
        int m = x[0].length;
        float[] y = new float[n * m];
        int k = 0;
        for (int i = 0; i < n; i++) {
            System.arraycopy(x[i], 0, y, k, m);
            k += m;
        }
        return y;
    }

    @Override
    public void close() throws OrtException {
        session.close();
    }
}
