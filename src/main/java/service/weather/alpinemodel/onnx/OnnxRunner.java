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

    private final OrtEnvironment env = OrtEnvironment.getEnvironment();
    private final OrtSession session;
    private final String inputName;
    private final String outputName;

    /**
     * Constructs a {@code Onnx Runner} by loading a ONNX model from the class path
     * located at {@code artifacts/alpine_weather.onnx}
     * @throws Exception if the model file is missing or can't be read
     */
    public OnnxRunner() throws Exception {

        try (InputStream in =
                Thread.currentThread()
                        .getContextClassLoader()
                        .getResourceAsStream("artifacts/alpine_weather.onnx")) {
            if (in == null) {
                throw new Exception("Model not found at artifacts/alpine_weather.onnx ");
            }
            byte[] bytes = in.readAllBytes();
            var opts = new OrtSession.SessionOptions();
            opts.setIntraOpNumThreads(Runtime.getRuntime().availableProcessors());
            opts.setInterOpNumThreads(1);
            session = env.createSession(bytes, opts);
        }
        inputName = session.getInputNames().iterator().next();
        outputName = session.getOutputNames().iterator().next();
    }

    public void printIO() throws OrtException {
        System.out.println("Inputs : " + session.getInputInfo());
        System.out.println("Outputs : " + session.getOutputInfo());
    }

    /**
     * Runs the model on all zeros for shape verification
     * @param seqLen length of sequence
     * @param feat features
     * @return the shape of the 3d array
     * @throws OrtException
     */
    public float[][][] runZeros(int seqLen, int feat) throws OrtException {
        // shape [1, seqLen, feat]
        float[][][] X = new float[1][seqLen][feat]; // all zeros
        try (OnnxTensor t = OnnxTensor.createTensor(env, X);
                OrtSession.Result r = session.run(java.util.Map.of(inputName, t))) {
            return (float[][][]) r.get(0).getValue(); // expect [1,48,8]
        }
    }

    /**
     * Runs inference on a flattened input array and returns the model output as a 1D float
     * @param flat flattened float of input size {@code n * seqLen * feat}
     * @param n batch size
     * @param seqLen sequence length
     * @param feat feature dimension
     * @return flattened output array from the model
     * @throws OrtException         if the model run fails
     */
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
     * @param x the 2D float array
     * @return y the contiguous 1D array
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
        env.close();
    }
}
