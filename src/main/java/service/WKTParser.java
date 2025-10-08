package service;

import data.model.Point;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.text.CharacterPredicate;
import org.jetbrains.annotations.Nullable;

/**
 * Parses a subset of WKT into {@code List<List<Point>>}. Only supports LINESTRING and MULTILINESTRING.
 * The class is only public to allow access to the non-static inner class {@link WKTParseException} for catching.
 * It is not intended for use, or able to be used, outside this package.
 */
public class WKTParser {
    private final String string;
    private int index = 0;

    /**
     * Make a new parser for parsing the specified string.
     * Parsers are single use.
     */
    WKTParser(String string) {
        this.string = string;
    }

    /** @return if there is at least one more character left to be parsed. */
    private boolean hasNext() {
        return hasNext(1);
    }

    /** @return if there is at least {@code i} more character(s) left to be parsed. */
    private boolean hasNext(int i) {
        return (index + i) <= string.length();
    }

    /** @return if we have reached the end of the string and there is nothing more to parse. */
    private boolean isEOF() {
        return !hasNext(0);
    }

    /** advances the index by one. */
    private void next() {
        next(1);
    }

    /** advances the index by {@code i}. */
    private void next(int i) {
        this.index += i;
    }

    /** @return the current character. */
    private char peek() {
        if (isEOF()) throw new WKTParseException("!!?peek!!");
        return peek(0);
    }

    /** @return the charater {@code lookahead} ahead. */
    private char peek(int lookahead) {
        if (!hasNext(lookahead)) throw new WKTParseException("!!?peek!!");
        return string.charAt(index + lookahead);
    }

    /** @return true if the next character is {@code c}. if so it also advances the index by one. */
    private boolean consumeIf(char c) {
        if (isEOF()) throw new WKTParseException("!!?consumeIf '" + c + "'!!");

        if (peek() == c) {
            next();
            return true;
        }
        return false;
    }

    /** @return true if {@code s} matches exactly, starting from index. if so it also advances the index to the end of the match */
    private boolean consumeIf(String s) {
        if (!hasNext(s.length())) throw new WKTParseException("!!?consumeIf '" + s + "'!!");

        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (peek(i) != c) {
                return false;
            }
        }

        next(s.length());
        return true;
    }

    /** @return true if the next character matches {@code predicate}. if so it aso advances the index by one. */
    private boolean consumeIf(CharacterPredicate predicate) {
        if (isEOF()) throw new WKTParseException("!!?consumeIf " + predicate + "!!");

        if (predicate.test(peek())) {
            next();
            return true;
        }
        return false;
    }

    /**
     * Consumes all characters that match the provided predicate.
     * @return if any characters were consumed.
     */
    private boolean consumeAll(CharacterPredicate predicate) {
        boolean consumed = false;
        while (hasNext() && consumeIf(predicate)) {
            consumed = true;
        }
        return consumed;
    }

    /**
     * Advances the index past all whitespace.
     * @return if any whitespace was skipped over.
     */
    private boolean skipWhitespace() {
        return consumeAll(Character::isWhitespace);
    }

    /** @throws WKTParseException if the next character is not {@code c}. */
    private void throwIfNot(char c) {
        if (!consumeIf(c)) throw new WKTParseException(String.valueOf(c));
    }

    /**
     * Parses a double from the current index until a non [0-9.-] character.
     * @throws WKTParseException if parsing fails.
     */
    private double parseNumber() {
        int i;
        try {
            for (i = index; i < string.length(); i++) {
                char c = string.charAt(i);
                // if it's not one of these valid number chars, break out and stop the number here
                if (!(Character.isDigit(c) || c == '-' || c == '.')) break;
            }
            String s = string.substring(index, i);
            double n = Double.parseDouble(s);
            next(s.length());
            return n;
        } catch (NumberFormatException e) {
            throw new WKTParseException("!!number!!", e);
        }
    }

    /**
     * Parses a list of points from the current index.
     * @throws WKTParseException if the list format is malformed.
     */
    private List<Point> parseList() {
        skipWhitespace();

        if (consumeIf("EMPTY")) return List.of();
        throwIfNot('(');
        skipWhitespace();
        if (consumeIf(')')) return List.of();

        // collect all elements into a list, stopping when we don't encounter a comma
        List<Point> collected = new ArrayList<>();
        do {
            skipWhitespace();

            double l = parseNumber();
            if (!skipWhitespace()) throw new WKTParseException("!!whitespace!!");
            double r = parseNumber();

            // optional third number,
            skipWhitespace();
            double z = 0.0;
            if (hasNext() && (Character.isDigit(peek()) || peek() == '-' || peek() == '.')) {
                z = parseNumber();
            }

            collected.add(new Point(l, r, z));
            skipWhitespace();

        } while (consumeIf(','));

        skipWhitespace();
        throwIfNot(')');
        skipWhitespace();

        return collected;
    }

    /**
     * Parses a list of lists of points
     * @throws WKTParseException if the list is malformed.
     */
    private List<List<Point>> parseListList() {
        skipWhitespace();

        if (consumeIf("EMPTY")) return List.of();
        throwIfNot('(');
        skipWhitespace();
        if (consumeIf(')')) return List.of();

        // collect all elements into a list, stopping when we don't encounter a comma
        List<List<Point>> collected = new ArrayList<>();
        do {
            skipWhitespace();

            List<Point> l = parseList();

            collected.add(l);
            skipWhitespace();

        } while (consumeIf(','));

        skipWhitespace();
        throwIfNot(')');
        skipWhitespace();

        return collected;
    }

    /**
     * Parses and outputs the result of parsing.
     * This method should only be called once!
     * @throws WKTParseException if the input is malformed.
     */
    List<List<Point>> parse() {
        skipWhitespace();

        if (consumeIf("LINESTRING")) {
            var parsed = parseList();
            if (hasNext()) throw new WKTParseException("!!EOF!!");
            return List.of(parsed);
        }

        if (consumeIf("MULTILINESTRING")) {
            var parsed = parseListList();
            if (hasNext()) throw new WKTParseException("!!EOF!!");
            return parsed;
        }

        throw new WKTParseException("!!LINESTRING or MULTILINESTRING!!");
    }

    /**
     * Parses the first point from a Linestring
     * @return single {@link Point}
     */
    private Point parseFirstCoordinateFromList() {
        skipWhitespace();

        if (consumeIf("EMPTY")) return null;
        throwIfNot('(');
        skipWhitespace();
        if (consumeIf(')')) return null;

        skipWhitespace();

        double l = parseNumber();
        if (!skipWhitespace()) throw new WKTParseException("!!whitespace!!");
        double r = parseNumber();

        // optional elevation
        skipWhitespace();
        double z = 0.0;
        if (hasNext() && (Character.isDigit(peek()) || peek() == '-' || peek() == '.')) {
            z = parseNumber();
        }
        return new Point(l, r, z);
    }

    /**
     * Parses the first point from a MultiLinestring
     * @return single {@link Point}
     */
    private Point parseFirstCoordinateFromListList() {
        skipWhitespace();
        if (consumeIf("EMPTY")) return null;
        throwIfNot('(');
        skipWhitespace();
        if (consumeIf(')')) return null;

        skipWhitespace();

        return parseFirstCoordinateFromList();
    }

    /**
     * Gets the first coordinate from a WKT LINESTRING or MULTILINESTRING.
     *
     * @return The first Point found in the geometry, or null if the geometry is empty
     * @throws WKTParseException if the WKT string is malformed or not a LINESTRING/MULTILINESTRING
     */
    private Point parseFirstCoordinate() {
        skipWhitespace();

        if (consumeIf("LINESTRING")) {
            return parseFirstCoordinateFromList();
        }

        if (consumeIf("MULTILINESTRING")) {
            return parseFirstCoordinateFromListList();
        }

        return null;
    }

    /**
     * Gets the first coordinate from a WKT LINESTRING or MULTILINESTRING without parsing the entire geometry.
     * This is more efficient as it stops parsing as soon as the first coordinate is found.
     * @param wkt The WKT string to parse
     * @return The first Point found in the geometry, or null if the geometry is empty
     * @throws WKTParseException if the WKT string is malformed or not a LINESTRING/MULTILINESTRING
     */
    public static Point getFirstCoordinate(String wkt) {
        WKTParser parser = new WKTParser(wkt);
        return parser.parseFirstCoordinate();
    }

    /**
     * An exception for errors encountered while parsing a WKT string.
     * Constructs an in depth detail message based on what was expected and what was actually there.
     * Errors with text surrounded in !! indicates a non-literal string, ie {@code '!!EOF!!'} means we reached the end of the string,
     * or {@code '!!number!!'} means it expected a number.
     * !!? indicates a method failing, ie {@code '!!?peek!!'}.
     */
    public class WKTParseException extends RuntimeException {

        /** @see WKTParseException#WKTParseException(String, Throwable) */
        public WKTParseException(String expected) {
            this(expected, null);
        }

        /**
         * @param expected The string that was expected to be found starting at the current index.
         * @param cause The inner cause of the parse error, such as if a number failed to parse.
         */
        public WKTParseException(String expected, @Nullable Throwable cause) {
            super(
                    "Expected: '"
                            + expected
                            + "' but found '"
                            +
                            // This complicated ternary mess gets as much of a substring as we
                            // can without throwing an IndexOutOfBounds exception. Cannot be done
                            // neatly in an if before this
                            // as we cannot have statements before a call to super (unless we update
                            // to Java 25).
                            (hasNext(expected.length())
                                    ? string.substring(index, index + expected.length())
                                    : (hasNext() ? string.substring(index) : "!!EOF!!"))
                            + "' at index "
                            + index
                            + " while parsing '"
                            + string
                            + "'",
                    cause);
        }
    }
}
