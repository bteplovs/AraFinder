package service.weather.alpinemodel.features;

import java.util.Map;

public class FeatureTestUtils {

    public static String json(Map<String, Double> mean, Map<String, Double> std) {
        StringBuilder m = new StringBuilder();
        StringBuilder s = new StringBuilder();
        m.append("{");
        s.append("{");
        boolean first = true;
        for (var e : mean.entrySet()) {
            if (!first) {
                m.append(",");
            }
            m.append("\"").append(e.getKey()).append("\":").append(e.getValue());
            first = false;
        }
        first = true;
        for (var e : std.entrySet()) {
            if (!first) {
                s.append(",");
            }
            s.append("\"").append(e.getKey()).append("\":").append(e.getValue());
            first = false;
        }
        m.append("}");
        s.append("}");
        return "{\"mean\":" + m + ",\"std\":" + s + "}";
    }
}
