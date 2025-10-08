package service.weather.onnx;

import org.junit.jupiter.api.Test;
import service.weather.alpinemodel.onnx.OnnxRunner;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
}
