package service.weather.alpinemodel;

import ai.onnxruntime.OrtException;
import java.util.List;
import service.weather.WeatherForecast;
import service.weather.alpinemodel.features.FeatureEngineering;
import service.weather.alpinemodel.features.FeatureOrder;
import service.weather.alpinemodel.features.FeatureStandardizer;
import service.weather.alpinemodel.onnx.OnnxRunner;

/**
 * Service class that coordinates feature processing and ONNX model inference for our alpine weather model
 *<p>
 * This class wraps an {@link OnnxRunner} for executing the model and {@link FeatureStandardizer} for applying feature
 * normalisation. It converts raw hourly historical weather data into a standardized tensor format and produces model
 * predictions as flattened float arrays
 */
public final class AlpineModelService implements AutoCloseable {

    private static final String MODEL_PATH = "artifacts/alpine_weather.onnx";
    private static final String SCALER_PATH = "artifacts/scaler.json";

    private final OnnxRunner onnxRunner;
    private final FeatureStandardizer standardizer;

    /**
     * Constructs a {@code AlpineModelService} with a specified {@code OnnxRunner} and {@code FeatureStandardizer} instance
     * from the default paths
     * @return an instance of {@code AlpineModelService}
     */
    public static AlpineModelService createDefault() {
        try {
            var runner = OnnxRunner.fromResource(MODEL_PATH);
            var scaler = FeatureStandardizer.loadFromClassPath(SCALER_PATH);
            return new AlpineModelService(runner, scaler);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load model/scaler", e);
        }
    }

    /**
     * Constructs a {@code AlpineModelService} with a specified {@code OnnxRunner} and {@code FeatureStandardizer} instance - primary use is testing
     * @param onnxRunner the OnnxRunner instance
     * @param standardizer the FeatureStandardizer instance
     */
    public AlpineModelService(OnnxRunner onnxRunner, FeatureStandardizer standardizer) {
        this.onnxRunner = onnxRunner;
        this.standardizer = standardizer;
    }

    /**
     * Generates model predictions for a given location based on the past week of weather data in hourly steps
     * @param hourly list of {@link WeatherForecast} objects for the previous week of hourly steps (168)
     * @param lat the latitude of the point
     * @param lon the longitude of the point
     * @param elevation the elevation of the point
     * @return a flattened array of model outputs - for this case (48 x 8)
     * @throws OrtException       if the model inference fails
     */
    public float[] predict(List<WeatherForecast> hourly, double lat, double lon, double elevation)
            throws OrtException {
        float[] x = FeatureEngineering.buildNHFFlat(hourly, lat, lon, elevation, standardizer);
        return onnxRunner.inferNHF(x, 1, 168, FeatureOrder.size());
    }

    // Expose scaler
    public FeatureStandardizer standardizer() {
        return standardizer;
    }

    @Override
    public void close() throws Exception {
        onnxRunner.close();
    }
}
