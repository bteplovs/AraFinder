package service;

import data.model.Point;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.stream.Collectors;
import java.util.stream.IntStream;


import static org.junit.jupiter.api.Assertions.*;
import static service.WKTToGeoJsonTest.Helpers.*;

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
            var line = new WKTParser("LINESTRING (0 0, 0 1, 1 2)").parse();
            assertEquals(1, line.size());
            assertEquals(3, line.getFirst().size());
            assertArrayEquals(
                    line(0, 0, 0, 1, 1, 2).toArray(Point[]::new),
                    line.getFirst().toArray(Point[]::new)
            );
        }

        @Test
        void negatives() {
            var line = new WKTParser("LINESTRING (-0.2 0, 0 -1, -2.5 -100)").parse();
            assertEquals(1, line.size());
            assertEquals(3, line.getFirst().size());
            assertArrayEquals(
                    line(-0.2, 0, 0, -1, -2.5, -100).toArray(Point[]::new),
                    line.getFirst().toArray(Point[]::new)
            );
        }

        @Test
        void shortLineWithFloats() {
            var line = new WKTParser("LINESTRING (-50.60 165.97, -49.30 164.02)").parse();
            assertEquals(1, line.size());
            assertEquals(2, line.getFirst().size());
            assertArrayEquals(
                    line(-50.60, 165.97, -49.30, 164.02).toArray(Point[]::new),
                    line.getFirst().toArray(Point[]::new)
            );
        }

        @Test
        void longLine() {
            String string = "LINESTRING (" +
                    IntStream.range(0, 1314).mapToObj(i1 -> i1 / 2.d + " " + i1 % 3).collect(Collectors.joining(", ")) +
                    ")";

            var line = new WKTParser(string).parse();
            assertEquals(1, line.size());
            assertEquals(1314, line.getFirst().size());

            var result = new Point[1314];
            for (int i = 0; i < 1314; i++) {
                result[i] = new Point(i / 2.d, i % 3);
            }
            assertArrayEquals(result, line.getFirst().toArray(Point[]::new));
        }

        @Test
        void inconsistentSpacing() {
            var line = new WKTParser("\t\t LINESTRING(  0    0,0 1,1 2,2  3,          3  3, 4  \t 4, 4   5  ,5 5,6 6)").parse();
            assertEquals(1, line.size());
            assertEquals(9, line.getFirst().size());
            assertArrayEquals(
                    line(0, 0, 0, 1, 1, 2, 2, 3, 3, 3, 4, 4, 4, 5, 5, 5, 6, 6).toArray(Point[]::new),
                    line.getFirst().toArray(Point[]::new)
            );
        }

        @Test
        void consistentlyOverspacing() {
            var line = new WKTParser(" LINESTRING \t (  0    0  ,  0  1  ,  1   2   , 2  3  ,   3  3  , 4  \t 4  , 4   5  ,  5  5  ,  6   6   )   ").parse();
            assertEquals(1, line.size());
            assertEquals(9, line.getFirst().size());
            assertArrayEquals(
                    line(0, 0, 0, 1, 1, 2, 2, 3, 3, 3, 4, 4, 4, 5, 5, 5, 6, 6).toArray(Point[]::new),
                    line.getFirst().toArray(Point[]::new)
            );
        }

        @Test
        void doubleParsingPrecision() {
            var line = new WKTParser("LINESTRING (-43.52243261041176 172.5793912079952)").parse();
            assertEquals(1, line.size());
            assertEquals(1, line.getFirst().size());
            assertEquals(-43.52243261041176, line.getFirst().getFirst().longitude());
            assertEquals(172.5793912079952, line.getFirst().getFirst().latitude());
        }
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
            var line = new WKTParser("MULTILINESTRING ((1 2, 3 4, 5 6))").parse();
            assertEquals(1, line.size());
            assertEquals(3, line.getFirst().size());
            assertArrayEquals(
                    line(1, 2, 3, 4, 5, 6).toArray(Point[]::new),
                    line.getFirst().toArray(Point[]::new)
            );
        }

        @Test
        void someEmpty() {
            var line = new WKTParser("MULTILINESTRING ((1 2, 3 4, 5 6), EMPTY, (2 3), EMPTY)").parse();
            assertEquals(4, line.size());
            assertArrayEquals(
                    line(1, 2, 3, 4, 5, 6).toArray(Point[]::new),
                    line.get(0).toArray(Point[]::new)
            );
            assertTrue(line.get(1).isEmpty());
            assertArrayEquals(
                    line(2, 3).toArray(Point[]::new),
                    line.get(2).toArray(Point[]::new)
            );
            assertTrue(line.get(3).isEmpty());
        }

        @Test
        void floats() {
            var line = new WKTParser("MULTILINESTRING ((-50.60 165.97), (-50.60 164.02, -0.002 0.2), (-50.60 165.97))").parse();
            assertEquals(3, line.size());
            assertArrayEquals(line(-50.60, 165.97).toArray(Point[]::new), line.get(0).toArray(Point[]::new));
            assertArrayEquals(line(-50.60, 164.02, -0.002, 0.2).toArray(Point[]::new), line.get(1).toArray(Point[]::new));
            assertArrayEquals(line(-50.60, 165.97).toArray(Point[]::new), line.get(2).toArray(Point[]::new));
        }

        @Test
        void manySubLists() {
            String string = "MULTILINESTRING (" +
                    IntStream.range(0, 102)
                            .mapToObj(i ->
                                    "(" + String.join(", ", i + " " + i * 2, i * 3 + " " + i * 4, i * 5 + " " + i * 6, 0 + " " + i * i) + ")")
                            .collect(Collectors.joining(","))
                    + ")";
            var line = new WKTParser(string).parse();
            assertEquals(102, line.size());

            for (int i = 0; i < 102; i++) {
                var l = line.get(i);
                assertEquals(4, l.size());

                var expected = line(i, i * 2, i * 3, i * 4, i * 5, i * 6, 0, i * i).toArray(Point[]::new);
                assertArrayEquals(expected, l.toArray(Point[]::new));
            }
        }

        @Test
        void manySubListsWithManyElements() {
            String string = "MULTILINESTRING (" +
                    IntStream.range(0, 105)
                            .mapToObj(i ->
                                    "(" + IntStream.range(0, 90).mapToObj(v -> v + " " + v).collect(Collectors.joining(",")) + ")"
                            ).collect(Collectors.joining(","))
                    + ")";
            var line = new WKTParser(string).parse();

            assertEquals(105, line.size());
            for (int i = 0; i < 105; i++) {
                var l = line.get(i);
                assertEquals(90, l.size());

                var expected = IntStream.range(0, 90).mapToObj(v -> new Point(v, v)).toArray(Point[]::new);
                assertArrayEquals(expected, l.toArray(Point[]::new));
            }
        }

        @Test
        void inconsistentWhitespace() {
            var line = new WKTParser(" MULTILINESTRING    ((1\t1)   ,  (0 0)  , ( -1 -1 ,  -2 2 ) ,EMPTY, (10000    \t\t\t 40000))").parse();

            assertEquals(5, line.size());

            assertArrayEquals(
                    line(1, 1).toArray(Point[]::new),
                    line.get(0).toArray(Point[]::new)
            );
            assertArrayEquals(
                    line(0, 0).toArray(Point[]::new),
                    line.get(1).toArray(Point[]::new)
            );
            assertArrayEquals(
                    line(-1, -1, -2, 2).toArray(Point[]::new),
                    line.get(2).toArray(Point[]::new)
            );
            assertTrue(line.get(3).isEmpty());
            assertArrayEquals(
                    line(10000, 40000).toArray(Point[]::new),
                    line.get(4).toArray(Point[]::new)
            );
        }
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
            Point point = WKTParser.getFirstCoordinate("LINESTRING (1 2)");
            assertEquals(1, point.longitude());
            assertEquals(2, point.getLatitude());
        }

        @Test
        void lineStringMultiplePoints() {
            Point point = WKTParser.getFirstCoordinate("LINESTRING (1 2, 3 4, 5 6)");
            assertEquals(1, point.longitude());
            assertEquals(2, point.getLatitude());
        }

        @Test
        void lineStringNegatives() {
            Point point = WKTParser.getFirstCoordinate("LINESTRING (-5 3, 31 -120)");
            assertEquals(-5, point.longitude());
            assertEquals(3, point.getLatitude());
        }

        @Test
        void lineStringFloats() {
            Point point = WKTParser.getFirstCoordinate("LINESTRING (7.43 2.31, 31.213 120.123)");
            assertEquals(7.43, point.longitude());
            assertEquals(2.31, point.getLatitude());
        }

        @Test
        void lineStringInconsistentSpacing() {
            Point point = WKTParser.getFirstCoordinate("LINESTRING    (5\t  3  , 4  \t2) ");
            assertEquals(5, point.longitude());
            assertEquals(3, point.getLatitude());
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
            Point point = WKTParser.getFirstCoordinate("MULTILINESTRING ((1 2))");
            assertEquals(1, point.longitude());
            assertEquals(2, point.getLatitude());
        }

        @Test
        void multiLineStringMultiplePoints() {
            Point point = WKTParser.getFirstCoordinate("MULTILINESTRING ((1 2, 4 3), (5 6))");
            assertEquals(1, point.longitude());
            assertEquals(2, point.getLatitude());
        }

        @Test
        void multiLineStringNegatives() {
            Point point = WKTParser.getFirstCoordinate("MULTILINESTRING ((-11 -2, 4 -3), (5 6))");
            assertEquals(-11, point.longitude());
            assertEquals(-2, point.getLatitude());
        }

        @Test
        void multiLineStringFloats() {
            Point point = WKTParser.getFirstCoordinate("MULTILINESTRING ((39.12 4.31, 4.3 92.1), (43.12 0.1))");
            assertEquals(39.12, point.longitude());
            assertEquals(4.31, point.getLatitude());
        }

        @Test
        void multiLineStringInconsistentSpacing() {
            Point point = WKTParser.getFirstCoordinate("MULTILINESTRING  ( \t   (5\t  3  , 4  \t2), \n(3 8)) \t ");
            assertEquals(5, point.longitude());
            assertEquals(3, point.getLatitude());
        }
    }
}
