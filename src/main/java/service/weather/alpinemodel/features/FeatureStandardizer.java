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
     * @param path the class path
     * @return a new {@code FeatureStandardizer} from the provided class path
     * @throws IOException          if an I/O error occurs during loading
     */
    public static FeatureStandardizer loadFromClassPath(String path) throws IOException {
        ClassLoader classLoader = FeatureStandardizer.class.getClassLoader();
        try (InputStream in = classLoader.getResourceAsStream(path)) {

            if (in == null) {
                throw new FileNotFoundException("File not found " + path);
            }
            return fromJson(new InputStreamReader(in));
        }
    }

    /**
     * Loads a {@code FeatureStandardizer} from a JSON file located at a given filesystem path
     * @param path the path to the JSON file
     * @return a new {@code FeatureStandardizer} instance
     * @throws IOException           if an I/O error occurs during loading
     */
    public static FeatureStandardizer load(Path path) throws IOException {
        try (Reader reader = Files.newBufferedReader(path)) {
            return fromJson(reader);
        }
    }

    /**
     * Constructs a {@code FeatureStandardizer} from JSON content
     * @param reader the reader providing the JSON input
     * @return a {@code FeatureStandardizer} instance populated with parsed statistics
     * @throws IOException            if an I/O error occurs during loading
     */
    public static FeatureStandardizer fromJson(Reader reader) throws IOException {
        JsonObject json = new JsonParser().parse(reader).getAsJsonObject();

        Map<String, Double> mean = new HashMap<>(), standard = new HashMap<>();

        json.getAsJsonObject("mean")
                .entrySet()
                .forEach(entry -> mean.put(entry.getKey(), entry.getValue().getAsDouble()));
        json.getAsJsonObject("standard")
                .entrySet()
                .forEach(entry -> standard.put(entry.getKey(), entry.getValue().getAsDouble()));
        return new FeatureStandardizer(mean, standard);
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
        double s = standardDeviation.get(col);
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
        double mu = req(mean, col), sd = req(standardDeviation, col);
        double x = (v == null ? mu : v);
        if (sd == 0.0) {
            sd = 1.0;
        }
        return (float) ((x = mu) / sd);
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
