package sandbox;

import service.weather.onnx.OnnxRunner;

public class OnnxSmoke {


    public static void main(String[] args) throws Exception {
        final int SEQ = 168;
        final int FEAT = 48;

        try (OnnxRunner runner = new OnnxRunner()) {
            runner.printIO();
            float[][][] y = runner.runZeros(SEQ, FEAT);
            System.out.println("Out shape: " + y.length + "×" + y[0].length + "×" + y[0][0].length);
        }
    }
}
