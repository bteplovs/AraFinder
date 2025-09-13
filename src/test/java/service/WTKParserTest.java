package service;

import data.Point;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Nested
class WTKParserTest {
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
                    new Point[]{new Point(0, 0), new Point(0, 1), new Point(1, 2)},
                    line.getFirst().toArray(new Point[]{})
            );
        }

        @Test
        void negatives() {
            var line = new WKTParser("LINESTRING (-0.2 0, 0 -1, -2.5 -100)").parse();
            assertEquals(1, line.size());
            assertEquals(3, line.getFirst().size());
            assertArrayEquals(
                    new Point[]{new Point(-0.2, 0), new Point(0, -1), new Point(-2.5, -100)},
                    line.getFirst().toArray(new Point[]{})
            );
        }

        @Test
        void shortLineWithFloats() {
            var line = new WKTParser("LINESTRING (-50.60 165.97, -49.30 164.02)").parse();
            assertEquals(1, line.size());
            assertEquals(2, line.getFirst().size());
            assertArrayEquals(
                    new Point[]{new Point(-50.60, 165.97), new Point(-49.30, 164.02)},
                    line.getFirst().toArray(new Point[]{})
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
            assertArrayEquals(result, line.getFirst().toArray(new Point[]{}));
        }

        @Test
        void inconsistentSpacing() {
            var line = new WKTParser("\t\t LINESTRING(  0    0,0 1,1 2,2  3,          3  3, 4  \t 4, 4   5  ,5 5,6 6)").parse();
            assertEquals(1, line.size());
            assertEquals(9, line.getFirst().size());
            assertArrayEquals(
                    new Point[]{new Point(0, 0), new Point(0, 1), new Point(1, 2), new Point(2, 3), new Point(3, 3), new Point(4, 4), new Point(4, 5), new Point(5, 5), new Point(6, 6)},
                    line.getFirst().toArray(new Point[]{})
            );
        }

        @Test
        void consistentlyOverspacing() {
            var line = new WKTParser(" LINESTRING \t (  0    0  ,  0  1  ,  1   2   , 2  3  ,   3  3  , 4  \t 4  , 4   5  ,  5  5  ,  6   6   )   ").parse();
            assertEquals(1, line.size());
            assertEquals(9, line.getFirst().size());
            assertArrayEquals(
                    new Point[]{new Point(0, 0), new Point(0, 1), new Point(1, 2), new Point(2, 3), new Point(3, 3), new Point(4, 4), new Point(4, 5), new Point(5, 5), new Point(6, 6)},
                    line.getFirst().toArray(new Point[]{})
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
                    new Point[]{new Point(1, 2), new Point(3, 4), new Point(5, 6)},
                    line.getFirst().toArray(new Point[]{})
            );
        }

        @Test
        void someEmpty() {
            var line = new WKTParser("MULTILINESTRING ((1 2, 3 4, 5 6), EMPTY, (2 3), EMPTY)").parse();
            assertEquals(4, line.size());
            assertArrayEquals(
                    new Point[]{new Point(1, 2), new Point(3, 4), new Point(5, 6)},
                    line.get(0).toArray(new Point[]{})
            );
            assertTrue(line.get(1).isEmpty());
            assertArrayEquals(
                    new Point[]{new Point(2, 3)},
                    line.get(2).toArray(new Point[]{})
            );
            assertTrue(line.get(3).isEmpty());
        }

        @Test
        void floats() {
            var line = new WKTParser("MULTILINESTRING ((-50.60 165.97), (-50.60 164.02, -0.002 0.2), (-50.60 165.97))").parse();
            assertEquals(3, line.size());
            assertArrayEquals(new Point[]{new Point(-50.60, 165.97)}, line.get(0).toArray(new Point[]{}));
            assertArrayEquals(new Point[]{new Point(-50.60, 164.02), new Point(-0.002, 0.2)}, line.get(1).toArray(new Point[]{}));
            assertArrayEquals(new Point[]{new Point(-50.60, 165.97)}, line.get(2).toArray(new Point[]{}));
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

                var expected = new Point[]{new Point(i, i * 2), new Point(i * 3, i * 4), new Point(i * 5, i * 6), new Point(0, i * i)};
                assertArrayEquals(expected, l.toArray(new Point[]{}));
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
                assertArrayEquals(expected, l.toArray(new Point[]{}));
            }
        }

        @Test
        void inconsistentWhitespace() {
            var line = new WKTParser(" MULTILINESTRING    ((1\t1)   ,  (0 0)  , ( -1 -1 ,  -2 2 ) ,EMPTY, (10000    \t\t\t 40000))").parse();

            assertEquals(5, line.size());

            assertArrayEquals(
                    new Point[]{new Point(1, 1)},
                    line.get(0).toArray(new Point[]{})
            );
            assertArrayEquals(
                    new Point[]{new Point(0, 0)},
                    line.get(1).toArray(new Point[]{})
            );
            assertArrayEquals(
                    new Point[]{new Point(-1, -1), new Point(-2, 2)},
                    line.get(2).toArray(new Point[]{})
            );
            assertTrue(line.get(3).isEmpty());
            assertArrayEquals(
                    new Point[]{new Point(10000, 40000)},
                    line.get(4).toArray(new Point[]{})
            );
        }
    }
}
