package service.weather.features;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import com.google.gson.JsonSyntaxException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import service.weather.alpinemodel.features.FeatureStandardizer;

public class FeatureStandardizerTest {


    @Test
    void fromJsonParsesAndExposesValues() {

        String j = json(Map.of("temp", 10.0, "wind", 3.0),
                        Map.of("temp", 3.0, "wind", 5.0));
        FeatureStandardizer featureStandardizer = FeatureStandardizer.fromJson(j);

        assertEquals(10.0, featureStandardizer.meanOf("temp"));
        assertEquals(3.0, featureStandardizer.meanOf("wind"));
        assertEquals(3.0, featureStandardizer.stdOf("temp"));
        assertEquals(5.0, featureStandardizer.stdOf("wind"));
    }

    @Test
    void stdOfZeroReturnsOne() {

        String j = json(Map.of("temp", 10.0, "wind", 3.0),
                        Map.of("temp", 0.0, "wind", 5.0));
        FeatureStandardizer featureStandardizer = FeatureStandardizer.fromJson(j);

        assertEquals(1.0, featureStandardizer.stdOf("temp") );
    }

    @Test
    void zWithNullUsesMeanAndReturnsZero() {

        String j = json(Map.of("temp", 10.0, "wind", 3.0),
                Map.of("temp", 2.0, "wind", 5.0));
        FeatureStandardizer featureStandardizer = FeatureStandardizer.fromJson(j);
        assertEquals(0.0f, featureStandardizer.z("temp", (Double) null));
    }

    @Test
    void zWithValueComputesCorrectly() {

        String j = json(Map.of("temp", 10.0, "wind", 3.0),
                Map.of("temp", 2.0, "wind", 5.0));
        FeatureStandardizer featureStandardizer = FeatureStandardizer.fromJson(j);

        assertEquals(2.0, featureStandardizer.z("temp", 14.0)); // 14 - 10 / 2 = 2
    }

    @Test
    void missingKeyThrows() {
        String j = json(Map.of("temp", 10.0, "wind", 3.0),
                Map.of("temp", 2.0, "wind", 5.0));
        FeatureStandardizer featureStandardizer = FeatureStandardizer.fromJson(j);
        var ex = assertThrows(IllegalStateException.class, () -> featureStandardizer.meanOf("missing"));
        assertTrue(ex.getMessage().contains("Scaler missing column"));
    }

    @Test
    void fromJsonMismatchedKeyThrows() {
        String bad = "{\"mean\":{\"a\":1.0},\"std\":{\"b\":1.0}}";
        var ex = assertThrows(IllegalStateException.class, () -> FeatureStandardizer.fromJson(bad));
        assertTrue(ex.getMessage().contains("Keys of 'mean' and 'std' must match"));
    }

    @Test
    void fromJsonNonNumericThrows() {
        String bad = "{\"mean\":{\"a\":\"x\"},\"std\":{\"a\":1.0}}";
        var ex = assertThrows(IllegalStateException.class, () -> FeatureStandardizer.fromJson(bad));
        assertTrue(ex.getMessage().contains("Mean for 'a' must be a number"));
    }

    @Test
    void missingMeanOrStdThrows() {
        String bad = "{\"mean\":{\"a\":1.0},\"notStd\":{\"b\":1.0}}";
        assertThrows(IllegalStateException.class, () -> FeatureStandardizer.fromJson(bad));
    }

    @Test
    void rootNotObjectThrowsInvalidJson() {
        assertThrows(IllegalStateException.class, () -> FeatureStandardizer.fromJson("bad"));
    }

    @Test
    void loadReadsFromFileSystems(@TempDir Path tempDir) throws IOException {

        String j = json(Map.of("temp", 10.0, "wind", 3.0),
                Map.of("temp", 2.0, "wind", 5.0));
        Path p = tempDir.resolve("aScaler.json");
        Files.writeString(p, j);

        FeatureStandardizer featureStandardizer = FeatureStandardizer.load(p.toString());
        assertEquals(10, featureStandardizer.meanOf("temp"));
        assertEquals(5.0, featureStandardizer.stdOf("wind"));
    }

    @Test
    void loadFromClassPathMissingThrows() {
        var ex = assertThrows(IllegalStateException.class, () -> FeatureStandardizer.loadFromClassPath("missing"));
        assertTrue(ex.getMessage().contains("Failed to load scaler from missing"));
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof IllegalStateException);
        assertTrue(ex.getCause().getMessage().contains("Resource not found on classpath: missing"));
    }

    @Test
    void loadFromClassPathParses() {

        String path = "artifacts/scaler.json";

        boolean exists = Thread.currentThread().getContextClassLoader().getResource(path) != null;
        assumeTrue(exists, "Test scaler not in test environment" + path);

        FeatureStandardizer featureStandardizer = FeatureStandardizer.loadFromClassPath(path);
        assertDoesNotThrow(() -> featureStandardizer.z("temp", 6.009311480086728));
    }


    private static String json(Map<String, Double> mean, Map<String, Double> std) {
        StringBuilder m = new StringBuilder();
        StringBuilder s = new StringBuilder();
        m.append("{");
        s.append("{");
        boolean first = true;
        for (var e : mean.entrySet()) {
            if (!first) { m.append(","); }
            m.append("\"").append(e.getKey()).append("\":").append(e.getValue());
            first = false;
        }
        first = true;
        for (var e : std.entrySet()) {
            if (!first) { s.append(","); }
            s.append("\"").append(e.getKey()).append("\":").append(e.getValue());
            first = false;
        }
        m.append("}");
        s.append("}");
        return "{\"mean\":" + m + ",\"std\":" + s + "}";
    }
}
