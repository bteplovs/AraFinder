package service.weather.onnx;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import service.weather.alpinemodel.onnx.OnnxRunner;
/**
public class OnnxSmokeTest {

    final int SEQ = 168;
    final int FEAT = 48;

    @Test
    void runsCorrectShapeOnZeros() throws Exception {

        try (var runner = OnnxRunner.fromResource("artifacts/alpine_weather.onnx")) {
            float[][][] in = new float[1][OnnxRunner.INPUT_SEQ][OnnxRunner.INPUT_FEAT];
            float[][][] out = runner.runInference(in);

            assertNotNull(out);
            assertEquals(1, out.length);
            assertEquals(OnnxRunner.OUTPUT_HORIZON, out[0].length);
            assertEquals(OnnxRunner.OUTPUT_FEATS, out[0][0].length);
        }
    }

    @Test
    void rejectsIncorrectShapeOnZeros() throws Exception {
        try (var runner = OnnxRunner.fromResource("artifacts/alpine_weather.onnx")) {
            float[][][] bad = new float[1][100][OnnxRunner.INPUT_FEAT];
            assertThrows(IllegalArgumentException.class, () -> runner.runInference(bad));
        }
    }
}

 */
