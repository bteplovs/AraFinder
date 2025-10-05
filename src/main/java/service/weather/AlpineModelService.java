package service.weather;

import ai.onnxruntime.OrtException;
import service.weather.features.FeatureEngineering;
import service.weather.features.FeatureOrder;
import service.weather.features.FeatureStandardizer;
import service.weather.onnx.OnnxRunner;

import java.io.IOException;
import java.util.List;

public final class AlpineModelService implements AutoCloseable {

    private final OnnxRunner onnxRunner;
    private final FeatureStandardizer standardizer;

    public AlpineModelService(OnnxRunner onnxRunner, FeatureStandardizer standardizer) {
        this.onnxRunner = onnxRunner;
        this.standardizer = standardizer;
    }

    public float[] predict(List<WeatherForecast> hourly, double lat, double lon, double elevation) throws OrtException {
        float[] x = FeatureEngineering.buildNHFFlat(hourly, lat, lon, elevation, standardizer);
        return onnxRunner.inferNHF(x, 1, 168, FeatureOrder.size());
    }

    @Override public void close() throws Exception {
        onnxRunner.close();
    }
}
