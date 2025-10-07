package service;

import static org.junit.jupiter.api.Assertions.*;
import static service.WKTToGeoJsonTest.Helpers.*;

import com.google.gson.JsonElement;
import data.model.Point;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class WKTParserTest {

    @Nested
    class LineString {
        @Test
        void empty() {
            var line = new WKTParser("LINESTRING EMPTY").parse();
            assertEquals(1, line.size());
            assertTrue(line.getFirst().isEmpty());
        }

        @Test
        void shortLine() {
            var line = new WKTParser("LINESTRING (0 0 0, 0 1 0, 1 2 0)").parse();
            assertEquals(1, line.size());
            assertEquals(3, line.getFirst().size());
            assertArrayEquals(
                    line(0, 0, 0, 0, 1, 0, 1, 2, 0).toArray(Point[]::new),
                    line.getFirst().toArray(Point[]::new));
        }

        @Test
        void negatives() {
            var line = new WKTParser("LINESTRING (-0.2 0 0, 0 -1 0, -2.5 -100 0)").parse();
            assertEquals(1, line.size());
            assertEquals(3, line.getFirst().size());
            assertArrayEquals(
                    line(-0.2, 0, 0, 0, -1, 0, -2.5, -100, 0).toArray(Point[]::new),
                    line.getFirst().toArray(Point[]::new));
        }

        @Test
        void shortLineWithFloats() {
            var line =
                    new WKTParser("LINESTRING (-50.60 165.97 0, -49.30 164.02 0, -50.60 165.97 0)")
                            .parse();
            assertEquals(1, line.size());
            assertEquals(3, line.getFirst().size());
            assertArrayEquals(
                    line(-50.60, 165.97, 0, -49.30, 164.02, 0, -50.60, 165.97, 0)
                            .toArray(Point[]::new),
                    line.getFirst().toArray(Point[]::new));
        }

        @Test
        void longLine() {
            String string =
                    "LINESTRING ("
                            + IntStream.range(0, 1314)
                                    .mapToObj(i1 -> i1 / 2.d + " " + i1 % 3 + " 0")
                                    .collect(Collectors.joining(", "))
                            + ")";

            var line = new WKTParser(string).parse();
            assertEquals(1, line.size());
            assertEquals(1314, line.getFirst().size());

            var result = new Point[1314];
            for (int i = 0; i < 1314; i++) {
                result[i] = new Point(i / 2.d, i % 3, 0);
            }
            assertArrayEquals(result, line.getFirst().toArray(Point[]::new));
        }

        @Test
        void inconsistentSpacing() {
            var line =
                    new WKTParser(
                                    "\t\t LINESTRING(  0    0 0,0 1 0,1 2 0,2  3 0,          3  3 0, 4  \t 4 0, 4   5 0  ,5 5 0,6 6 0)")
                            .parse();
            assertEquals(1, line.size());
            assertEquals(9, line.getFirst().size());
            assertArrayEquals(
                    line(
                                    0, 0, 0, 0, 1, 0, 1, 2, 0, 2, 3, 0, 3, 3, 0, 4, 4, 0, 4, 5, 0,
                                    5, 5, 0, 6, 6, 0)
                            .toArray(Point[]::new),
                    line.getFirst().toArray(Point[]::new));
        }

        @Test
        void consistentlyOverspacing() {
            var line =
                    new WKTParser(
                                    " LINESTRING \t (  0 0 0 ,  0 1 0 ,  1 2 0 , 2 3 0 , 3 3 0 , 4 4 0 , 4 5 0 , 5 5 0 , 6 6 0 )   ")
                            .parse();
            assertEquals(1, line.size());
            assertEquals(9, line.getFirst().size());
            assertArrayEquals(
                    line(
                                    0, 0, 0, 0, 1, 0, 1, 2, 0, 2, 3, 0, 3, 3, 0, 4, 4, 0, 4, 5, 0,
                                    5, 5, 0, 6, 6, 0)
                            .toArray(Point[]::new),
                    line.getFirst().toArray(Point[]::new));
        }

        @Test
        void doubleParsingPrecision() {
            var line = new WKTParser("LINESTRING (-43.52243261041176 172.5793912079952 0)").parse();
            assertEquals(1, line.size());
            assertEquals(1, line.getFirst().size());
            assertEquals(-43.52243261041176, line.getFirst().getFirst().longitude());
            assertEquals(172.5793912079952, line.getFirst().getFirst().latitude());
            assertEquals(0, line.getFirst().getFirst().elevation());
        }
    }

    @Test
    void writePointWithoutElevation() {
        // language=JSON
        JsonElement expected = json("[-43.52243261041176, 172.5793912079952, 0.0]");
        Point point = new Point(-43.52243261041176, 172.5793912079952);
        assertEquals(expected, WKTToGeoJson.writePoint(point));
    }

    @Test
    void writeLineWithoutElevation() {
        // language=JSON
        JsonElement expected =
                json("[[1, 2], [3, 4], [5, 6], [7, 8], [9, 10], [11, 12]]");
        List<Point> line = line(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12);
        assertEquals(expected, WKTToGeoJson.writeLine(line));
    }

    @Nested
    class MultilineString {
        @Test
        void singleEmpty() {
            var line = new WKTParser("MULTILINESTRING (EMPTY)").parse();
            assertEquals(1, line.size());
            assertTrue(line.getFirst().isEmpty());
        }

        @Test
        void multipleEmpty() {
            var line = new WKTParser("MULTILINESTRING (EMPTY, EMPTY, EMPTY, EMPTY)").parse();
            assertEquals(4, line.size());
            assertTrue(line.get(0).isEmpty());
            assertTrue(line.get(1).isEmpty());
            assertTrue(line.get(2).isEmpty());
            assertTrue(line.get(3).isEmpty());
        }

        @Test
        void none() {
            var line = new WKTParser("MULTILINESTRING EMPTY").parse();
            assertTrue(line.isEmpty());
        }

        @Test
        void single() {
            var line = new WKTParser("MULTILINESTRING ((1 2 0, 3 4 0, 5 6 0))").parse();
            assertEquals(1, line.size());
            assertEquals(3, line.getFirst().size());
            assertArrayEquals(
                    line(1, 2, 0, 3, 4, 0, 5, 6, 0).toArray(Point[]::new),
                    line.getFirst().toArray(Point[]::new));
        }

        @Test
        void someEmpty() {
            var line =
                    new WKTParser("MULTILINESTRING ((1 2 0, 3 4 0, 5 6 0), EMPTY, (2 3 0), EMPTY)")
                            .parse();
            assertEquals(4, line.size());
            assertArrayEquals(
                    line(1, 2, 0, 3, 4, 0, 5, 6, 0).toArray(Point[]::new),
                    line.get(0).toArray(Point[]::new));
            assertTrue(line.get(1).isEmpty());
            assertArrayEquals(
                    line(2, 3, 0).toArray(Point[]::new), line.get(2).toArray(Point[]::new));
            assertTrue(line.get(3).isEmpty());
        }

        @Test
        void floats() {
            var line =
                    new WKTParser(
                                    "MULTILINESTRING ((-50.60 165.97 0), (-50.60 164.02 0, -0.002 0.2 0), (-50.60 165.97 0))")
                            .parse();
            assertEquals(3, line.size());
            assertArrayEquals(
                    line(-50.60, 165.97, 0).toArray(Point[]::new),
                    line.get(0).toArray(Point[]::new));
            assertArrayEquals(
                    line(-50.60, 164.02, 0, -0.002, 0.2, 0).toArray(Point[]::new),
                    line.get(1).toArray(Point[]::new));
            assertArrayEquals(
                    line(-50.60, 165.97, 0).toArray(Point[]::new),
                    line.get(2).toArray(Point[]::new));
        }

        @Test
        void manySubLists() {
            String string =
                    "MULTILINESTRING ("
                            + IntStream.range(0, 102)
                                    .mapToObj(
                                            i ->
                                                    "("
                                                            + String.join(
                                                                    ", ",
                                                                    i + " " + i * 2 + " 0",
                                                                    i * 3 + " " + i * 4 + " 0",
                                                                    i * 5 + " " + i * 6 + " 0",
                                                                    0 + " " + i * i + " 0")
                                                            + ")")
                                    .collect(Collectors.joining(","))
                            + ")";
            var line = new WKTParser(string).parse();
            assertEquals(102, line.size());

            for (int i = 0; i < 102; i++) {
                var l = line.get(i);
                assertEquals(4, l.size());
                var expected =
                        line(i, i * 2, 0, i * 3, i * 4, 0, i * 5, i * 6, 0, 0, i * i, 0)
                                .toArray(Point[]::new);
                assertArrayEquals(expected, l.toArray(Point[]::new));
            }
        }

        @Test
        void manySubListsWithManyElements() {
            String string =
                    "MULTILINESTRING ("
                            + IntStream.range(0, 105)
                                    .mapToObj(
                                            i ->
                                                    "("
                                                            + IntStream.range(0, 90)
                                                                    .mapToObj(
                                                                            v -> v + " " + v + " 0")
                                                                    .collect(
                                                                            Collectors.joining(","))
                                                            + ")")
                                    .collect(Collectors.joining(","))
                            + ")";
            var line = new WKTParser(string).parse();

            assertEquals(105, line.size());
            for (int i = 0; i < 105; i++) {
                var l = line.get(i);
                assertEquals(90, l.size());
                var expected =
                        IntStream.range(0, 90)
                                .mapToObj(v -> new Point(v, v, 0)) // Added Z=0 here
                                .toArray(Point[]::new);
                assertArrayEquals(expected, l.toArray(Point[]::new));
            }
        }

        // spotless:off
        @Test
        void inconsistentWhitespace() {
            var line =
                    new WKTParser(
                                    "MULTILINESTRING ((1         1 0         ), (0        0    0), (     -1 -1    0, -2 2    0), EMPTY, (10000    40000  0))")
                            .parse();
            assertEquals(5, line.size());
            assertArrayEquals(
                    line(1, 1, 0).toArray(Point[]::new), line.get(0).toArray(Point[]::new));
            assertArrayEquals(
                    line(0, 0, 0).toArray(Point[]::new), line.get(1).toArray(Point[]::new));
            assertArrayEquals(
                    line(-1, -1, 0, -2, 2, 0).toArray(Point[]::new),
                    line.get(2).toArray(Point[]::new));
            assertTrue(line.get(3).isEmpty());
            assertArrayEquals(
                    line(10000, 40000, 0).toArray(Point[]::new), line.get(4).toArray(Point[]::new));
        }
        //spotless:on
    }

    @Nested
    class FirstCoordinate {
        @Test
        void lineStringEmpty() {
            Point point = WKTParser.getFirstCoordinate("LINESTRING EMPTY");
            assertNull(point);
        }

        @Test
        void lineStringSinglePoint() {
            Point point = WKTParser.getFirstCoordinate("LINESTRING (1 2 0)");
            assertEquals(1, point.longitude());
            assertEquals(2, point.getLatitude());
            assertEquals(0, point.getElevation());
        }

        @Test
        void lineStringMultiplePoints() {
            Point point = WKTParser.getFirstCoordinate("LINESTRING (1 2 0, 3 4 0, 5 6 0)");
            assertEquals(1, point.longitude());
            assertEquals(2, point.getLatitude());
            assertEquals(0, point.getElevation());
        }

        @Test
        void lineStringNegatives() {
            Point point = WKTParser.getFirstCoordinate("LINESTRING (-5 3 0, 31 -120 0)");
            assertEquals(-5, point.longitude());
            assertEquals(3, point.getLatitude());
        }

        @Test
        void lineStringFloats() {
            Point point =
                    WKTParser.getFirstCoordinate(
                            "LINESTRING (7.43 2.31 0.0002, 31.213 120.123, 0.001)");
            assertEquals(7.43, point.longitude());
            assertEquals(2.31, point.getLatitude());
            assertEquals(0.0002, point.getElevation());
        }

        @Test
        void lineStringInconsistentSpacing() {
            Point point = WKTParser.getFirstCoordinate("LINESTRING    (5\t  3 0  , 4  \t2 0) ");
            assertEquals(5, point.longitude());
            assertEquals(3, point.getLatitude());
            assertEquals(0, point.getElevation());
        }

        @Test
        void multiLineStringEmpty() {
            Point point = WKTParser.getFirstCoordinate("MULTILINESTRING EMPTY");
            assertNull(point);
        }

        @Test
        void multiLineStringLineEmpty() {
            Point point = WKTParser.getFirstCoordinate("MULTILINESTRING (EMPTY)");
            assertNull(point);
        }

        @Test
        void multiLineStringSinglePoint() {
            Point point = WKTParser.getFirstCoordinate("MULTILINESTRING ((1 2 0))");
            assertEquals(1, point.longitude());
            assertEquals(2, point.getLatitude());
            assertEquals(0, point.getElevation());
        }

        @Test
        void multiLineStringMultiplePoints() {
            Point point = WKTParser.getFirstCoordinate("MULTILINESTRING ((1 2 0, 4 3 0), (5 6 0))");
            assertEquals(1, point.longitude());
            assertEquals(2, point.getLatitude());
            assertEquals(0, point.getElevation());
        }

        @Test
        void multiLineStringNegatives() {
            Point point =
                    WKTParser.getFirstCoordinate("MULTILINESTRING ((-11 -2 0, 4 -3 0), (5 6 0))");
            assertEquals(-11, point.longitude());
            assertEquals(-2, point.getLatitude());
            assertEquals(0, point.getElevation());
        }

        @Test
        void multiLineStringFloats() {
            Point point =
                    WKTParser.getFirstCoordinate(
                            "MULTILINESTRING ((39.12 4.31 0.00, 4.3 92.1 0.00), (43.12 0.1 0.00))");
            assertEquals(39.12, point.longitude());
            assertEquals(4.31, point.getLatitude());
            assertEquals(0.00, point.getElevation());
        }

        @Test
        void multiLineStringInconsistentSpacing() {
            Point point =
                    WKTParser.getFirstCoordinate(
                            "MULTILINESTRING  ( \t   (5\t  3      0 , 4  \t2) 0, \n(3 8 0)) \t ");
            assertEquals(5, point.longitude());
            assertEquals(3, point.getLatitude());
            assertEquals(0, point.getElevation());
        }
    }
}
