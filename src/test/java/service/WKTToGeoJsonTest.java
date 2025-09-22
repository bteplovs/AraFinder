package service;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import data.model.Point;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.hamcrest.CoreMatchers.anyOf;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static service.WKTToGeoJsonTest.Helpers.*;

public class WKTToGeoJsonTest {

    /// Some helper methods for constructing some testing related data structures with less boilerplate.
    static class Helpers {
        static JsonElement json(String json) {
            return JsonParser.parseString(json);
        }

        static List<Point> line(double... coords) {
            if (coords.length % 2 != 0) throw new IllegalArgumentException("cannot make line from odd number of coordinates");
            List<Point> points = new ArrayList<>(coords.length / 2);
            for (int i = 0; i < coords.length; i += 2) {
                points.add(new Point(coords[i], coords[i + 1]));
            }
            return points;
        }
    }

    @Nested
    class GeoJsonWriter {
        @Test
        void writePoint() {
            // language=JSON
            JsonElement expected = json("[1, 2]");
            Point point = new Point(1, 2);
            assertEquals(expected, WKTToGeoJson.writePoint(point));
        }

        @Test
        void writeDoublePoint() {
            // language=JSON
            JsonElement expected = json("[-43.52243261041176, 172.5793912079952]");
            Point point = new Point(-43.52243261041176, 172.5793912079952);
            assertEquals(expected, WKTToGeoJson.writePoint(point));
        }

        @Test
        void writeLine() {
            // language=JSON
            JsonElement expected = json("[[1, 2], [3, 4], [5, 6], [7, 8], [9, 10], [11, 12]]");
            List<Point> line = line(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12);
            assertEquals(expected, WKTToGeoJson.writeLine(line));
        }

        @Test
        void writeDoubleLine() {
            // language=JSON
            JsonElement expected = json("[[-50.60, 165.96], [-50.60, 165.98], [-50.60, 165.99], [-50.61, 165.96], [-50.61, 165.95], [-50.60, 165.94], [-50.60, 165.95]]");
            List<Point> line = line(-50.60, 165.96, -50.60, 165.98, -50.60, 165.99, -50.61, 165.96, -50.61, 165.95, -50.60, 165.94, -50.60, 165.95);
            assertEquals(expected, WKTToGeoJson.writeLine(line));
        }

        @Test
        void writeEmptyLine() {
            // language=JSON
            JsonElement expected = json("[]");
            List<Point> line = List.of();
            assertEquals(expected, WKTToGeoJson.writeLine(line));
        }

        @Test
        void writeLines() {
            // language=JSON
            JsonElement expected = json("""
                    [
                        [[1,2],[3,4],[756,345],[-3,-100]],
                        [[0, 0], [0, 0], [3, 5], [-34234, 2.0], [0.42, -23], [1337, -0.43], [0,2]],
                        [],
                        [[-1, -2],[-3, -4],[-5, -6],[-7, -8]]
                    ]
                    """);
            List<List<Point>> lines = List.of(
                    line(1,2,3,4,756,345,-3,-100),
                    line(0, 0, 0, 0, 3, 5, -34234, 2.0, 0.42, -23, 1337, -0.43, 0,2),
                    List.of(),
                    line(-1, -2,-3, -4,-5, -6,-7, -8)
            );
            assertEquals(expected, WKTToGeoJson.writeLines(lines));
        }

        @Test
        void writeLineString() {
            // language=JSON
            JsonElement expected = json("""
                    {
                      "type": "LineString",
                      "coordinates": [[0, 4], [-4, -2], [0.4, -0.4], [4000, -500.05]]
                    }
                    """);
            List<Point> line = line(0, 4, -4, -2, 0.4, -0.4, 4000, -500.05);
            assertEquals(expected, WKTToGeoJson.writeLineString(line));
        }

        @Test
        void writeMultiLineString() {
            // language=JSON
            JsonElement expected = json("""
                    {
                      "type": "MultiLineString",
                      "coordinates": [
                        [[1,2],[3,4],[5,6],[7,8],[9,10]],
                        [[-4, 4], [46, 75], [46, 76], [346, 53]],
                        [[-4.74, -43.2]]
                      ]
                    }
                    """);
            List<List<Point>> lines = List.of(
                    line(1,2,3,4,5,6,7,8,9,10),
                    line(-4,4,46,75,46,76,346,53),
                    line(-4.74, -43.2)
            );
            assertEquals(expected, WKTToGeoJson.writeMultiLineString(lines));
        }
    }


    @Nested
    class Complete {
        @Test
        void convertLineString() {
            String wkt = "LINESTRING (1 2, 2 3, 3 4, 5 6, 7 8)";
            // language=JSON
            String expected = """
                   {
                     "type": "Feature",
                     "geometry": {
                       "type": "LineString",
                       "coordinates": [[1,2],[2,3],[3,4],[5,6],[7,8]]
                     },
                     "properties": {
                       "name": "A test string",
                       "url": "https://youtu.be/dqwx"
                     }
                   }
                   """;
            // compare the parsed jsons as key order may not be guaranteed and JsonObject equals contractually ignores order
            // also means the expected values don't have to be written minified
            assertEquals(json(expected), json(WKTToGeoJson.convert(wkt, Map.of("name", "A test string", "url", "https://youtu.be/dqwx"))));
        }

        @Test
        void convertMultiLineString() {
            String wkt = "MULTILINESTRING ((1 2, 3 4, 5 6, 7 8), (3 4, 5 1), (5 6, -2 -4), (-7 -8, 0 0, 1 1))";
            // language=JSON
            String expected = """
                    {
                      "type": "Feature",
                      "geometry": {
                        "type": "MultiLineString",
                        "coordinates": [
                          [[1, 2], [3, 4],[5, 6], [7, 8]],
                          [[3, 4], [5, 1]],
                          [[5, 6], [-2 , -4]],
                          [[-7, -8] ,[0, 0], [1, 1]]
                        ]
                      },
                      "properties": {
                        "something": "bar",
                        "foo": "c0bf0b45-b0ff-4dd6-8380-b2b3c88cd8cd"
                      }
                    }
                    """;
            // compare the parsed jsons as key order may not be guaranteed and JsonObject equals contractually ignores order
            assertEquals(json(expected), json(WKTToGeoJson.convert(wkt, Map.of("something", "bar", "foo", "c0bf0b45-b0ff-4dd6-8380-b2b3c88cd8cd"))));
        }

        // because the other tests assertEquals the parsed objects rather than the strings themselves, they do not test if it gets minified or not. this does that.
        // note this does mean it is sensitive to order, so we test against all possible map orders in this minimal example
        @Test
        void writesMinified() {
            String wkt = "LINESTRING (1 2, 3 4, 5 6, 7 8)";
            String processed = WKTToGeoJson.convert(wkt, null);
            // language=JSON
            assertThat(processed, anyOf(is("""
                    {"type":"Feature","geometry":{"type":"LineString","coordinates":[[1.0,2.0],[3.0,4.0],[5.0,6.0],[7.0,8.0]]}}"""), is("""
                    {"type":"Feature","geometry":{"coordinates":[[1.0,2.0],[3.0,4.0],[5.0,6.0],[7.0,8.0]],"type":"LineString"}}"""), is("""
                    {"geometry":{"type":"LineString","coordinates":[[1.0,2.0],[3.0,4.0],[5.0,6.0],[7.0,8.0]]},"type":"Feature"}"""), is("""
                    {"geometry":{"coordinates":[[1.0,2.0],[3.0,4.0],[5.0,6.0],[7.0,8.0]],"type":"LineString"},"type":"Feature"}""")
            ));
        }
    }
}
