package service;

import com.google.gson.FormattingStyle;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.internal.Streams;
import com.google.gson.stream.JsonWriter;
import data.model.Point;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.VisibleForTesting;

import java.io.IOException;
import java.io.StringWriter;
import java.util.List;
import java.util.Map;

/**
 * Converts some WKT to GEOJson
 * @see WKTToGeoJson#convert(String, Map)
 */
@NotNullByDefault
public class WKTToGeoJson {

    /** @return A GEOJson representation of a point. Not valid GEOJson on its own. */
    @VisibleForTesting
    static JsonElement writePoint(Point point) {
        var array = new JsonArray(3);
        array.add(point.longitude());
        array.add(point.latitude());
        array.add(point.elevation());

        if (Double.isFinite(point.elevation())) {
            array.add(point.elevation());
        }

        return array;
    }

    /** @return A GEOJson representation of a list of points, or a line. Not valid GEOJson on its own. */
    @VisibleForTesting
    static JsonElement writeLine(List<Point> line) {
        var array = new JsonArray(line.size());
        for (var point : line) {
            array.add(writePoint(point));
        }
        return array;
    }

    /** @return A GEOJson representation of a list of list of points, or a list of lines. Not valid GEOJson on its own. */
    @VisibleForTesting
    static JsonElement writeLines(List<List<Point>> lines) {
        var array = new JsonArray(lines.size());
        for (var pointList : lines) {
            array.add(writeLine(pointList));
        }
        return array;
    }

    /** @return A GEOJson representation of a line as a fully valid GeoJson Object */
    @VisibleForTesting
    static JsonObject writeLineString(List<Point> line) {
        var obj = new JsonObject();
        obj.addProperty("type", "LineString");
        obj.add("coordinates", writeLine(line));
        return obj;
    }

    /** @return A GEOJson representation of a multiline (list of lines) as a fully valid GeoJson Object */
    @VisibleForTesting
    static JsonObject writeMultiLineString(List<List<Point>> lines) {
        var obj = new JsonObject();
        obj.addProperty("type", "MultiLineString");
        obj.add("coordinates", writeLines(lines));
        return obj;
    }

    /** @return A GEOJson representation of a line or list of lines as a fully valid GeoJson Object */
    @VisibleForTesting
    static JsonObject writePointListToJson(List<List<Point>> points) {
        if (points.size() == 1) {
            return writeLineString(points.getFirst());
        } else {
            return writeMultiLineString(points);
        }
    }

    /**
     * Converts a minimal subset of WKT to GEOJson, with optional extra properties.
     * @param wktString A {@code LINESTRING} or {@code MULTILINESTRING} WKT String to convert
     * @param properties Any extra data to include in the {@code properties} field of the GEOJson.
     * @return A minified string representation of the GEOJson form of the line(s) parsed from the WKT string, combined with any extra properties provided
     */
    public static String convert(String wktString, @Nullable Map<String, String> properties) {
        var obj = new JsonObject();
        obj.addProperty("type", "Feature");

        var points = new WKTParser(wktString).parse();
        var geometryObj = writePointListToJson(points);

        obj.add("geometry", geometryObj);

        // add extra properties if provided
        if (properties != null && !properties.isEmpty()) {
            var propertiesObj = new JsonObject();
            properties.forEach(propertiesObj::addProperty);
            obj.add("properties", propertiesObj);
        }

        // write to a minified json string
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
