package data.transformer;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Normalises "Completion time" values from DOC Walking Experiences dataset
 * into a standardised, machine-readable format (minutes).
 *
 * <p>Understands:</p>
 *
 * <pre>
 * Singles:   "30 min", "1.5 hr", "1 hr 30 min", "7 days"
 * Ranges:    "15-30 min", "1-2 hr", "1 hr 30 min - 1 hr 45 min", "3 to 5 days"
 * Multiple:  "8 hr return, 3-4 hr one way"
 * </pre>
 *
 * Detects route type from hints:
 * ONE_WAY, RETURN, LOOP, EITHER (if both appear), otherwise UNKNOWN.
 *
 * <p>Assumptions:</p>
 * <ul>
 *   <li>Dashes are the same (hyphen/en dash)</li>
 *   <li>Future improvement: detect "3-4 hr to hut" as ONE_WAY</li>
 * </ul>
 *
 * <hr>
 * <p><b>Regex atoms & notation guide</b> (defined once, reused in patterns):</p>
 * <pre>
 * CASE_I   = (?i)               // case-insensitive flag for the whole pattern
 * NUM_DEC  = (\d+(?:\.\d+)?)    // integer or decimal number (e.g., 2, 2.5)
 * INT_1_2  = (\d{1,2})          // 1–2 digit integer (e.g., 5, 30)
 * INT_1_3  = (\d{1,3})          // 1–3 digit integer (e.g., 5, 90, 120)
 * WS       = \s*                // optional whitespace
 * WB       = \b                 // word boundary
 * </pre>
 */


public final class CompletionTimeNormaliser {

    /* --  Route types present in dataset -- */
    public enum RouteType {
        ONE_WAY, RETURN, LOOP, EITHER, UNKNOWN
    }

    /**
     * Normalised completion time:
     * @param minMinutes lowest minutes found across all alternatives
     * @param maxMinutes highest minutes found across all alternatives
     * @param routeType route type (key-word based)
     */

    public record CompletionTime(Integer minMinutes, Integer maxMinutes, RouteType routeType) {
    }

    private CompletionTimeNormaliser() {
    }

    /* -- Regex Units -- */
    private static final String MIN = "(?:m|min|mins|minute|minutes)";
    private static final String HR = "(?:h|hr|hrs|hour|hours)";
    private static final String DAY = "(?:d|day|days)";
    private static final String RANGE = "(?:-|\\bto\\b)";
    private static final String EXTERNAL_RANGE = "\\s*(?:\\||,|\\bor\\b)\\s*";
    // TODO: check if dashes are consistent - en/em dashes may need a normaliser -  NOT A BLOCKER

    /* -- HOURS_MIN --
     *
     * Examples: "1 hr 30 min" , "2.5 h 5 m"
     * Groups: (1) hours - decimal ok, (2) minutes (1-2 digits)
     */
    private static final Pattern HOURS_MIN = Pattern.compile(
            "(?i)(\\d+(?:\\.\\d+)?)\\s*" + HR + "\\s*(\\d{1,2})\\s*" + MIN);

    /* -- HOURS_ONLY --
     *
     * Examples: "1 hr", "2.5 hours"
     * Groups (1) hours - decimal ok
     */
    private static final Pattern HOURS_ONLY = Pattern.compile(
            "(?i)(\\d+(?:\\.\\d+)?)\\s*" + HR);

    /* -- MINUTES_ONLY --
     *
     * Examples: "2 hours", "1 h"
     * Groups (1) minutes (1-3) digits
     */
    private static final Pattern MINUTES_ONLY = Pattern.compile(
            "(?i)\\b(\\d{1,3})\\s*" + MIN + "\\b");

    /* ---- DAYS_ONLY ----
     *
     * Examples: "1 days", 3.5 days"
     * Groups (1) days - decimal ok
     */
    private static final Pattern DAYS_ONLY = Pattern.compile(
            "(?i)(\\d+(?:\\.\\d+)?)\\s*" + DAY + "\\b");

    /* ---- RANGE_SAME_UNIT ----
     *
     * Examples: "15-30 min", "1-2 hr", "3 to 5 days"
     * Groups: (1) left num, (2) right num, (3) shared unit
     */
    private static final Pattern RANGE_SAME_UNIT = Pattern.compile(
            "(?i)(\\d+(?:\\.\\d+)?)\\s*" + RANGE + "\\s*(\\d+(?:\\.\\d+)?)\\s*(" + MIN + "|" + HR + "|" + DAY + ")");

    /* ---- RANGE_COMPOSITE ----
     *
     * Examples: "1 hr 30 min - 2 hr 15 min"
     * Groups: (1) left hrs, (2) left minutes, (3) right hours, (4) right minutes
     */
    private static final Pattern RANGE_COMPOSITE = Pattern.compile(
            "(?i)(\\d+(?:\\.\\d+)?)\\s*" + HR + "\\s*(\\d{1,2})\\s*" + MIN + "\\s*" + RANGE + "\\s*"
                    + "(\\d+(?:\\.\\d+)?)\\s*" + HR + "\\s*(\\d{1,2})\\s*" + MIN);
    // TODO: Implement pattern to detect "to x" as type ONE_WAY - NOT A BLOCKER

    public static CompletionTime parse(String raw) {

        if (raw == null || raw.isBlank()) {
            return new CompletionTime(null, null, RouteType.UNKNOWN);
        }


        final RouteType routeType = detectForm(raw);

        Integer minValue = null, maxValue = null;

        for (String alt : raw.split(EXTERNAL_RANGE)) {

            int[] mm = rangeParser(alt);
            if (mm != null) {
                minValue = (minValue == null) ? mm[0] : Math.min(minValue, mm[0]);
                maxValue = (maxValue == null) ? mm[1] : Math.max(maxValue, mm[1]);
            }
        }
        return new CompletionTime(minValue, maxValue, routeType);
    }

    /**
     * Turns strings with multiple ranges/options into one range
     * @param string to be parsed to determine range of
     * @return int[] of min and max found in parsed string
     */
    private static int[] rangeParser(String string) {

        int aMin = Integer.MAX_VALUE, aMax = Integer.MIN_VALUE;

        // 1) Composite ranges: hr, min range e.g., "1 hr 30 min - 2 hr 15 min"
        Matcher compositeRange = RANGE_COMPOSITE.matcher(string);
        while (compositeRange.find()) {
            int left = toMinutes(Double.parseDouble(compositeRange.group(1)), Double.parseDouble(compositeRange.group(2)));
            int right = toMinutes(Double.parseDouble(compositeRange.group(3)), Double.parseDouble(compositeRange.group(4)));
            int lo = Math.min(left, right), hi = Math.max(left, right);
            aMin = Math.min(aMin, lo);
            aMax = Math.max(aMax, hi);

        }

        // 2) Same-unit ranges: e.g., "15-30 min", "5-7 days"
        Matcher sameRange = RANGE_SAME_UNIT.matcher(string);
        while (sameRange.find()) {
            int left = unitToMinutes(Double.parseDouble(sameRange.group(1)), sameRange.group(3));
            int right = unitToMinutes(Double.parseDouble(sameRange.group(2)), sameRange.group(3));
            int lo = Math.min(left, right), hi = Math.max(left, right);
            aMin = Math.min(aMin, lo);
            aMax = Math.max(aMax, hi);

        }

        // 3) Singles - only if range not matched
        if (aMin == Integer.MAX_VALUE && aMax == Integer.MIN_VALUE) {
            // X hr Y min
            Matcher hourMinute = HOURS_MIN.matcher(string);
            while (hourMinute.find()) {
                int v = toMinutes(Double.parseDouble(hourMinute.group(1)), Double.parseDouble(hourMinute.group(2)));
                aMin = Math.min(aMin, v);
                aMax = Math.max(aMax, v);

            }

            // X hr/s
            Matcher hour = HOURS_ONLY.matcher(string);
            while (hour.find()) {
                int v = unitToMinutes(Double.parseDouble(hour.group(1)), "hr");
                aMin = Math.min(aMin, v);
                aMax = Math.max(aMax, v);

            }

            // Y min/s
            Matcher minute = MINUTES_ONLY.matcher(string);
            while (minute.find()) {
                int v = Integer.parseInt(minute.group(1));
                aMin = Math.min(aMin, v);
                aMax = Math.max(aMax, v);

            }

            // Z day/s
            Matcher day = DAYS_ONLY.matcher(string);
            while (day.find()) {
                int v = unitToMinutes(Double.parseDouble(day.group(1)), "day");
                aMin = Math.min(aMin, v);
                aMax = Math.max(aMax, v);

            }
        }
        return (aMin == Integer.MAX_VALUE)
                ? null
                : new int[]{aMin, aMax};
    }


    private static int toMinutes(double hours, double minutes) {
        return (int) Math.round(hours * 60.0 + minutes);
    }


    /**
     * Converts parsed unit to minutes based on first char of unit
     * @param value the value to be converted
     * @param unit the unit to be converted
     * @return value in minutes from unit conversion
     */
    // TODO: integrate with diff normaliser
    private static int unitToMinutes(double value, String unit) {
        String u = unit.toLowerCase(Locale.ROOT);

        if (u.startsWith("m")) { return (int) Math.round(value); }

        if (u.startsWith("h")) { return (int) Math.round(value * 60.0); }

        if (u.startsWith("d")) { return (int) Math.round(value * 60.0 * 24.0); }

        return (int) (Math.round(value));
    }

    /**
     * Detects route type based on completion time keywords
     * @param string of completion time
     * @return the type of route
     */
    public static RouteType detectForm(String string) {

        if (string == null) {
            return RouteType.UNKNOWN;
        }
        string = string.toLowerCase(Locale.ROOT);

        boolean oneWay = string.contains("one way");
        boolean returnTrip = string.contains("return");
        boolean loop = string.contains("loop");

        if (oneWay && returnTrip) {
            return RouteType.EITHER;
        }
        if (oneWay) {
            return RouteType.ONE_WAY;
        }
        if (returnTrip) {
            return RouteType.RETURN;
        }
        if (loop) {
            return RouteType.LOOP;
        }
        return RouteType.UNKNOWN;
    }
}







