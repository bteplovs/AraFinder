package service.weather.onnx;

import ai.onnxruntime.*;
import java.io.InputStream;
import java.util.Map;

public class OnnxRunner implements AutoCloseable {

    private final OrtEnvironment env = OrtEnvironment.getEnvironment();
    private final OrtSession session;

    public OnnxRunner() throws Exception {

        try (InputStream in = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream("artifacts/alpine_weather.onnx")) {
            if (in == null) {
                throw new Exception("Model not found");
            }
            byte[] bytes = in.readAllBytes();
            session = env.createSession(bytes, new OrtSession.SessionOptions());
        }
    }

    public void printIO() throws OrtException {
        System.out.println("Inputs : " + session.getInputInfo());
        System.out.println("Outputs : " + session.getOutputInfo());
    }

    /**
     * Runs the model on all zeros
     * @param seqLen
     * @param feat
     * @return
     * @throws OrtException
     */
    public float[][][] runZeros(int seqLen, int feat) throws OrtException {
        // shape [1, seqLen, feat]
        float[][][] X = new float[1][seqLen][feat]; // all zeros
        try (OnnxTensor t = OnnxTensor.createTensor(env, X);
             OrtSession.Result r = session.run(java.util.Map.of("x", t))) {
            return (float[][][]) r.get(0).getValue(); // expect [1,48,8]
        }
    }


    @Override
    public void close() throws OrtException { session.close(); env.close(); }
}
