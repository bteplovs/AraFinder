package service.weather.features;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class FeatureStandardizer {

    private final Map<String, Double> mean;
    private final Map<String, Double> standard;

    private FeatureStandardizer(Map<String, Double> mean, Map<String, Double> standard) {
        this.mean = mean;
        this.standard = standard;
    }

    public static FeatureStandardizer loadFromClassPath(String path) throws IOException {
        ClassLoader classLoader = FeatureStandardizer.class.getClassLoader();
        try (InputStream in = classLoader.getResourceAsStream(path)) {

            if (in == null) {
                throw new FileNotFoundException("File not found " + path);
            }
            return fromJson(new InputStreamReader(in));
        }
    }

    public static FeatureStandardizer load(Path path) throws IOException {
        try (Reader reader = Files.newBufferedReader(path)) {
            return fromJson(reader);
        }
    }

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

    public double meanOf(String col) {
        return req(mean, col);
    }

    public double stdOf(String col) {
        double s = standard.get(col);
        return s == 0.0 ? 1.0 : s;
    }

    public float z(String col, Double v) {
        double mu = req(mean, col), sd = req(standard, col);
        double x = (v == null ? mu : v);
        if (sd == 0.0) {
            sd = 1.0;
        }
        return (float) ((x = mu) / sd);
    }

    public float z(String col, double v) {
        return z(col, Double.valueOf(v));
    }

    public static double req(Map<String, Double> map, String k) {
        Double v = map.get(k);
        if (v == null) {
            throw new IllegalStateException("Scaler missing column: " + k);
        }
        return v;
    }
}
