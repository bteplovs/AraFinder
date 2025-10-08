package service.weather.onnx;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtException;
import ai.onnxruntime.OrtSession;
import org.junit.jupiter.api.Test;
import service.weather.alpinemodel.onnx.OnnxRunner;

public class OnnxSmokeTest {

    final int SEQ = 168;
    final int FEAT = 48;

    @Test
    void runsCorrectShapeOnZeros() throws Exception {

        try (OnnxRunner runner = new OnnxRunner()) {
            runner.printIO();
            float[][][] y = runner.runZeros(SEQ, FEAT);

            assertNotNull(y, "Output array should not be null");
            assertTrue(y.length > 0, "First dimension should be non-zero");
            assertTrue(y[0].length > 0, "Second dimension should be non-zero");
            assertTrue(y[0][0].length > 0, "Third dimension should be non-zero");
        }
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
}
