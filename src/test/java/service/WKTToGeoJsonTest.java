package service;

import static org.hamcrest.CoreMatchers.anyOf;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static service.WKTToGeoJsonTest.Helpers.*;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import data.model.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

public class WKTToGeoJsonTest {

    /// Some helper methods for constructing some testing related data structures with less
    // boilerplate.
    static class Helpers {
        static JsonElement json(String json) {
            return JsonParser.parseString(json);
        }

        static List<Point> line(double... coords) {
            if (coords.length % 3 != 0)
                throw new IllegalArgumentException(
                        "cannot make line from odd number of coordinates");
            List<Point> points = new ArrayList<>(coords.length / 3);
            for (int i = 0; i < coords.length; i += 3) {
                points.add(new Point(coords[i], coords[i + 1], coords[i + 2]));
            }
            return points;
        }
    }

    @Nested
    class GeoJsonWriter {
        @Test
        void writePoint() {
            // language=JSON
            JsonElement expected = json("[1, 2, 3]");
            Point point = new Point(1, 2, 3);
            assertEquals(expected, WKTToGeoJson.writePoint(point));
        }

        @Test
        void writeDoublePoint() {
            // language=JSON
            JsonElement expected =
                    json("[-43.52243261041176, 172.5793912079952, 3.45345656464656]");
            Point point = new Point(-43.52243261041176, 172.5793912079952, 3.45345656464656);
        }

        @Test
        void writeLine() {
            // language=JSON
            JsonElement expected =
                    json(
                            "[[1, 2, 0], [3, 4, 0], [5, 6, 0], [7, 8, 0], [9, 10, 0], [11, 12, 0], [13, 14, 0]]");
            List<Point> line =
                    line(1, 2, 0, 3, 4, 0, 5, 6, 0, 7, 8, 0, 9, 10, 0, 11, 12, 0, 13, 14, 0);
            assertEquals(expected, WKTToGeoJson.writeLine(line));
        }

        @Test
        void writeDoubleLine() {
            // language=JSON
            JsonElement expected =
                    json(
                            "[[-50.60, 165.96, 0], [-50.60, 165.98, 0], [-50.60, 165.99, 0], [-50.61, 165.96, 0], [-50.61, 165.95, 0], [-50.60, 165.94, 0], [-50.60, 165.95, 0], [-50.59, 165.97, 0]]");
            List<Point> line =
                    line(
                            -50.60, 165.96, 0, -50.60, 165.98, 0, -50.60, 165.99, 0, -50.61, 165.96,
                            0, -50.61, 165.95, 0, -50.60, 165.94, 0, -50.60, 165.95, 0, -50.59,
                            165.97, 0);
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
            JsonElement expected =
                    json(
                            """
            [
                [[1, 2, 0], [3, 4, 0], [756, 345, 0], [-3, -100, 0]],
                [[0, 0, 0], [0, 0, 0], [3, 5, 0], [-34234, 2.0, 0], [0.42, -23, 0], [1337, -0.43, 0], [0, 2, 0]],
                [],
                [[-1, -2, 0], [-3, -4, 0], [-5, -6, 0], [-7, -8, 0]]
            ]
            """);

            List<List<Point>> lines =
                    List.of(
                            line(1, 2, 0, 3, 4, 0, 756, 345, 0, -3, -100, 0),
                            line(
                                    0, 0, 0, 0, 0, 0, 3, 5, 0, -34234, 2.0, 0, 0.42, -23, 0, 1337,
                                    -0.43, 0, 0, 2, 0),
                            List.of(),
                            line(-1, -2, 0, -3, -4, 0, -5, -6, 0, -7, -8, 0));

            assertEquals(expected, WKTToGeoJson.writeLines(lines));
        }

        @Test
        void writeLineString() {
            // language=JSON
            JsonElement expected =
                    json(
                            """
                {
                      "type": "LineString",
                      "coordinates": [[0, 4, 0], [-4, -2, 0], [0.4, -0.4, 0], [4000, -500.05, 0]]
                }
                """);

            List<Point> line = line(0, 4, 0, -4, -2, 0, 0.4, -0.4, 0, 4000, -500.05, 0);

            assertEquals(expected, WKTToGeoJson.writeLineString(line));
        }

        @Test
        void writeMultiLineString() {
            // language=JSON
            JsonElement expected =
                    json(
                            """
              {
                  "type": "MultiLineString",
                  "coordinates": [
                    [[1, 2, 0], [3, 4, 0], [5, 6, 0], [7, 8, 0], [9, 10, 0]],
                    [[-4, 4, 0], [46, 75, 0], [46, 76, 0], [346, 53, 0]],
                    [[-4.74, -43.2, 0]]
                  ]
              }
              """);

            List<List<Point>> lines =
                    List.of(
                            line(1, 2, 0, 3, 4, 0, 5, 6, 0, 7, 8, 0, 9, 10, 0),
                            line(-4, 4, 0, 46, 75, 0, 46, 76, 0, 346, 53, 0),
                            line(-4.74, -43.2, 0));
            assertEquals(expected, WKTToGeoJson.writeMultiLineString(lines));
        }
    }

    @Test
    void writePointWithoutElevation() {
        // language=JSON
        JsonElement expected = json("[-43.52243261041176, 172.5793912079952, 0.0]");
        Point point = new Point(-43.52243261041176, 172.5793912079952);
        assertEquals(expected, WKTToGeoJson.writePoint(point));
    }

    @Nested
    class Complete {
        @Test
        void convertLineString() {
            String wkt = "LINESTRING (1 2 0, 2 3 0, 3 4 0, 5 6 0, 7 8 0)";
            // language=JSON
            String expected =
                    """

                            {
                         "type": "Feature",
                         "geometry": {
                           "type": "LineString",
                           "coordinates": [[1, 2, 0], [2, 3, 0], [3, 4, 0], [5, 6, 0], [7, 8, 0]]
                         },
                         "properties": {
                           "name": "A test string",
                           "url": "https://youtu.be/dqwx"
                         }
                    }
                    """;
            // compare the parsed jsons as key order may not be guaranteed and JsonObject equals
            // contractually ignores order
            assertEquals(
                    json(expected),
                    json(
                            WKTToGeoJson.convert(
                                    wkt,
                                    Map.of(
                                            "name", "A test string",
                                            "url", "https://youtu.be/dqwx"))));
        }

        @Test
        void convertMultiLineString() {
            String wkt =
                    "MULTILINESTRING ((1 2 0, 3 4 0, 5 6 0, 7 8 0), (3 4 0, 5 1 0), (5 6 0, -2 -4 0), (-7 -8 0, 0 0 0, 1 1 0))";
            // language=JSON
            String expected =
                    """
                    {
                      "type": "Feature",
                      "geometry": {
                        "type": "MultiLineString",
                        "coordinates": [
                          [[1, 2, 0], [3, 4, 0], [5, 6, 0], [7, 8, 0]],
                          [[3, 4, 0], [5, 1, 0]],
                          [[5, 6, 0], [-2, -4, 0]],
                          [[-7, -8, 0], [0, 0, 0], [1, 1, 0]]
                        ]
                      },
                      "properties": {
                        "something": "bar",
                        "foo": "c0bf0b45-b0ff-4dd6-8380-b2b3c88cd8cd"
                      }
                    }
                    """;
            // compare parsed JSONs; order ignored
            assertEquals(
                    json(expected),
                    json(
                            WKTToGeoJson.convert(
                                    wkt,
                                    Map.of(
                                            "something", "bar",
                                            "foo", "c0bf0b45-b0ff-4dd6-8380-b2b3c88cd8cd"))));
        }

        // because the other tests assertEquals the parsed objects rather than the strings
        // themselves, they do not test if it gets minified or not. this does that.
        // note this does mean it is sensitive to order, so we test against all possible map orders
        // in this minimal example
        @Test
        void writesMinified() {
            String wkt = "LINESTRING (1 2 0, 3 4 0, 5 6 0, 7 8 0)";
            String processed = WKTToGeoJson.convert(wkt, null);
            // language=JSON
            assertThat(
                    processed,
                    anyOf(
                            is(
                                    """
        {"type":"Feature","geometry":{"type":"LineString","coordinates":[[1.0,2.0,0.0],[3.0,4.0,0.0],[5.0,6.0,0.0],[7.0,8.0,0.0]]}}"""),
                            is(
                                    """
        {"type":"Feature","geometry":{"coordinates":[[1.0,2.0,0.0],[3.0,4.0,0.0],[5.0,6.0,0.0],[7.0,8.0,0.0]],"type":"LineString"}}"""),
                            is(
                                    """
        {"geometry":{"type":"LineString","coordinates":[[1.0,2.0,0.0],[3.0,4.0,0.0],[5.0,6.0,0.0],[7.0,8.0,0.0]]},"type":"Feature"}"""),
                            is(
                                    """
        {"geometry":{"coordinates":[[1.0,2.0,0.0],[3.0,4.0,0.0],[5.0,6.0,0.0],[7.0,8.0,0.0]],"type":"LineString"},"type":"Feature"}""")));
        }

        @Test
        void convertMultiLineStringWithoutElevation() {
            String wkt =
                    "MULTILINESTRING ((1 2, 3 4, 5 6, 7 8), (3 4, 5 1), (5 6, -2 -4), (-7 -8, 0 0, 1 1))";
            // language=JSON
            String expected =
                    """
                    {
                      "type": "Feature",
                      "geometry": {
                        "type": "MultiLineString",
                        "coordinates": [
                          [[1, 2, 0], [3, 4, 0], [5, 6, 0], [7, 8, 0]],
                          [[3, 4, 0], [5, 1, 0]],
                          [[5, 6, 0], [-2, -4, 0]],
                          [[-7, -8, 0], [0, 0, 0], [1, 1, 0]]
                        ]
                      },
                      "properties": {
                        "something": "bar",
                        "foo": "c0bf0b45-b0ff-4dd6-8380-b2b3c88cd8cd"
                      }
                    }
                    """;
            // compare parsed JSONs; order ignored
            assertEquals(
                    json(expected),
                    json(
                            WKTToGeoJson.convert(
                                    wkt,
                                    Map.of(
                                            "something", "bar",
                                            "foo", "c0bf0b45-b0ff-4dd6-8380-b2b3c88cd8cd"))));
        }
    }
}
