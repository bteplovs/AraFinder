package data.transformer;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import service.CompletionTimeNormaliser;

import static org.junit.jupiter.api.Assertions.*;

public class CompletionTimeNormaliserTest {

    @Nested
    class Parsing {

        @Test
        void parsesMinutesRangeWithTo() {

            var ct = CompletionTimeNormaliser.parse("20 to 45 min");
            assertEquals(20, ct.minMinutes());
            assertEquals(45, ct.maxMinutes());
        }

        @Test
        void parsesCompositeHoursMinutesRange() {
            var ct = CompletionTimeNormaliser.parse("1 hr 30 min - 2 hr 15 min");
            assertEquals(90, ct.minMinutes());
            assertEquals(135, ct.maxMinutes());
        }

        @Test
        void parsesSingleHoursAndMinutes() {
            var ct = CompletionTimeNormaliser.parse("1.5 hr");
            assertEquals(90, ct.minMinutes());
            assertEquals(90, ct.maxMinutes());
        }

        @Test
        void daysAreCalculated() {
            var ct = CompletionTimeNormaliser.parse("1-2 days");
            assertEquals(24 * 60, ct.minMinutes());
            assertEquals(48 * 60, ct.maxMinutes());
        }

        @Test
        void unparseableReturnsUNKNOWN() {
            var ct = CompletionTimeNormaliser.parse("At your leisure");
            assertNull(ct.minMinutes());
            assertNull(ct.maxMinutes());
            assertEquals(CompletionTimeNormaliser.RouteType.UNKNOWN, ct.routeType());
        }
    }


    @Nested
    class RouteType {

        @Test
        void detectsReturn() {

            var type = CompletionTimeNormaliser.detectForm("8 hr return");
            assertEquals(CompletionTimeNormaliser.RouteType.RETURN, type);
        }

        @Test
        void detectsLoop() {
            var type = CompletionTimeNormaliser.detectForm("3 hr loop");
            assertEquals(CompletionTimeNormaliser.RouteType.LOOP, type);
        }

        @Test
        void detectsOneWay() {
            var type = CompletionTimeNormaliser.detectForm("1 hr one way");
            assertEquals(CompletionTimeNormaliser.RouteType.ONE_WAY, type);
        }

        @Test
        void detectsEither() {
            var type = CompletionTimeNormaliser.detectForm("1 hr one way, 2 hr return");
            assertEquals(CompletionTimeNormaliser.RouteType.EITHER, type);
        }

        @Test
        void caseInsensitive() {
            var type = CompletionTimeNormaliser.detectForm("ONE WAY 3 HR");
            assertEquals(CompletionTimeNormaliser.RouteType.ONE_WAY, type);
        }
    }
}

