package service.weather.alpinemodel.features;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Standardizer for the numerical features of {@link FeatureOrder} it does this by storing the standard deviation and
 * averages of the features.
 * <p>
 * Supports loading from JSON file or path and computing (z-score)
 */
public class FeatureStandardizer {

    private final Map<String, Double> mean;
    private final Map<String, Double> standardDeviation;

    /**
     * Creates an instance of FeatureStandardizer with given mean on standard deviation
     * @param mean the mean parsed
     * @param standardDeviation the standard deviation parsed
     */
    private FeatureStandardizer(Map<String, Double> mean, Map<String, Double> standardDeviation) {
        this.mean = mean;
        this.standardDeviation = standardDeviation;
    }

    /**
     * Loads a {@code FeatureStandardizer} from a JSON file located in the class path
     * @param resourcePath the class path
     * @return a new {@code FeatureStandardizer} from the provided class path
     * @throws IOException          if an I/O error occurs during loading
     */
    public static FeatureStandardizer loadFromClassPath(String resourcePath) {
        var cl = Thread.currentThread().getContextClassLoader();
        try (var in = cl.getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IllegalStateException("Resource not found on classpath: " + resourcePath);
            }
            var json = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            return fromJson(json);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load scaler from " + resourcePath, e);
        }
    }

    /**
     * Loads a {@code FeatureStandardizer} from a JSON file located at a given filesystem path
     * @param path the path to the JSON file
     * @return a new {@code FeatureStandardizer} instance
     * @throws IOException           if an I/O error occurs during loading
     */
    public static FeatureStandardizer load(String path) throws IOException {
        String json = Files.readString(java.nio.file.Path.of(path));
        return fromJson(json);
    }

    /**
     * Constructs a {@code FeatureStandardizer} from JSON content
     * @param json the reader providing the JSON input
     * @return a {@code FeatureStandardizer} instance populated with parsed statistics
     * @throws IOException            if an I/O error occurs during loading
     */
    public static FeatureStandardizer fromJson(String json) {
        var rootEl = com.google.gson.JsonParser.parseString(json);
        if (!rootEl.isJsonObject()) {
            throw new IllegalStateException("scaler.json root must be a JSON object");
        }
        var root = rootEl.getAsJsonObject();

        var meanEl = root.get("mean");
        var stdEl  = root.get("std");
        if (meanEl == null || !meanEl.isJsonObject() || stdEl == null || !stdEl.isJsonObject()) {
            throw new IllegalStateException("scaler.json must contain 'mean' and 'std' objects");
        }

        var meanObj = meanEl.getAsJsonObject();
        var stdObj  = stdEl.getAsJsonObject();

        var mean = new java.util.HashMap<String, Double>(meanObj.size());
        var std  = new java.util.HashMap<String, Double>(stdObj.size());

        for (var e : meanObj.entrySet()) {
            if (!e.getValue().isJsonPrimitive() || !e.getValue().getAsJsonPrimitive().isNumber()) {
                throw new IllegalStateException("Mean for '" + e.getKey() + "' must be a number");
            }
            mean.put(e.getKey(), e.getValue().getAsDouble());
        }
        for (var e : stdObj.entrySet()) {
            if (!e.getValue().isJsonPrimitive() || !e.getValue().getAsJsonPrimitive().isNumber()) {
                throw new IllegalStateException("Std for '" + e.getKey() + "' must be a number");
            }
            std.put(e.getKey(), e.getValue().getAsDouble());
        }

        // Optional: ensure both maps have the same keys
        if (!mean.keySet().equals(std.keySet())) {
            throw new IllegalStateException("Keys of 'mean' and 'std' must match");
        }

        return new FeatureStandardizer(mean, std);
    }




    /**
     * Returns the mean value for a specified feature column
     * @param col the column specified
     * @return the mean value
     */
    public double meanOf(String col) {
        return req(mean, col);
    }

    /**
     * Returns the standard deviation for a specified feature column
     * @param col the column specified
     * @return the standard deviation
     */
    public double stdOf(String col) {
        double s = req(standardDeviation, col);
        return s == 0.0 ? 1.0 : s;
    }

    /**
     * Returns the z-score for a specified feature column
     * Formula: {@code (x - mean) / std }
     * @param col the column specified
     * @param v the feature value (nullable)
     * @return the standardized z-score
     */
    public float z(String col, Double v) {
        double mu = req(mean, col);
        double sd = req(standardDeviation, col);
        if (sd == 0.0) sd = 1.0;
        double x = (v == null) ? mu : v;
        return (float) ((x - mu) / sd);
    }

    /**
     * Returns the z-score for a given feature column and primitive Double value
     * @param col the column specified
     * @param v the feature value
     * @return the standardized z-score
     */
    public float z(String col, double v) {
        return z(col, Double.valueOf(v));
    }

    /**
     * Retrieves the required value from a given map
     * @param map the lookup map
     * @param k the key to retrieve
     * @return the value for the key
     */
    public static double req(Map<String, Double> map, String k) {
        Double v = map.get(k);
        if (v == null) {
            throw new IllegalStateException("Scaler missing column: " + k);
        }
        return v;
    }
}
