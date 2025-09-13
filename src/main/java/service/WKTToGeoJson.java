package service;

import com.google.gson.FormattingStyle;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.internal.Streams;
import com.google.gson.stream.JsonWriter;
import data.Point;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.VisibleForTesting;

import java.io.IOException;
import java.io.StringWriter;
import java.util.List;
import java.util.Map;

/**
 * Converts WKT to GeoJson through {@link WKTToGeoJson#parse(String, Map)}
 */
@NotNullByDefault
public class WKTToGeoJson {

    @VisibleForTesting
    static JsonElement writePoint(Point point) {
        var array = new JsonArray(2);
        array.add(point.longitude());
        array.add(point.latitude());
        return array;
    }

    @VisibleForTesting
    static JsonElement writeLine(List<Point> line) {
        var array = new JsonArray(line.size());
        for (var point : line) {
            array.add(writePoint(point));
        }
        return array;
    }

    @VisibleForTesting
    static JsonElement writeLines(List<List<Point>> lines) {
        var array = new JsonArray(lines.size());
        for (var pointList : lines) {
            array.add(writeLine(pointList));
        }
        return array;
    }

    @VisibleForTesting
    static JsonObject writeLineString(List<Point> line) {
        var obj = new JsonObject();
        obj.addProperty("type", "LineString");
        obj.add("coordinates", writeLine(line));
        return obj;
    }

    @VisibleForTesting
    static JsonObject writeMultiLineString(List<List<Point>> lines) {
        var obj = new JsonObject();
        obj.addProperty("type", "MultiLineString");
        obj.add("coordinates", writeLines(lines));
        return obj;
    }

    @VisibleForTesting
    static JsonObject writePointListToJson(List<List<Point>> points) {
        if (points.size() == 1) {
            return writeLineString(points.getFirst());
        } else {
            return writeMultiLineString(points);
        }
    }

    public static String parse(String string, @Nullable Map<String, String> extraJsonData) {
        var obj = new JsonObject();
        obj.addProperty("type", "Feature");

        var points = new WKTParser(string).parse();
        var geometryJson = writePointListToJson(points);

        obj.add("geometry", geometryJson);

        if (extraJsonData != null && !extraJsonData.isEmpty()) {
            var properties = new JsonObject();
            extraJsonData.forEach(properties::addProperty);
            obj.add("properties", properties);
        }

        // write to a minified string
        StringWriter stringWriter = new StringWriter();
        JsonWriter jsonWriter = new JsonWriter(stringWriter);
        jsonWriter.setFormattingStyle(FormattingStyle.COMPACT);
        try {
            Streams.write(obj, jsonWriter);
            return stringWriter.toString();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
