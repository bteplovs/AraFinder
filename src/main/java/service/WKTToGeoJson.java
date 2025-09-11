package service;

import com.google.gson.FormattingStyle;
import com.google.gson.JsonObject;
import com.google.gson.internal.Streams;
import com.google.gson.stream.JsonWriter;
import data.Point;
import org.apache.commons.lang3.NotImplementedException;
import org.jetbrains.annotations.VisibleForTesting;

import java.io.IOException;
import java.io.StringWriter;
import java.util.List;
import java.util.Map;

/**
 * Converts WKT to GeoJson through {@link WKTToGeoJson#parse(String, Map)}
 */
public class WKTToGeoJson {

    @VisibleForTesting
    static JsonObject writeToJson(List<List<Point>> points) {
        throw new NotImplementedException();
    }

    public static String parse(String string, Map<String, String> extraJsonData) {
        var points = new WKTParser(string).parse();
        var geoJson = writeToJson(points);
        extraJsonData.forEach(geoJson::addProperty);

        // write to a minified string
        StringWriter stringWriter = new StringWriter();
        JsonWriter jsonWriter = new JsonWriter(stringWriter);
        jsonWriter.setFormattingStyle(FormattingStyle.COMPACT);
        try {
            Streams.write(geoJson, jsonWriter);
            return stringWriter.toString();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
