package service;

import data.Point;
import org.apache.commons.text.CharacterPredicate;
import org.jetbrains.annotations.VisibleForTesting;

import java.util.ArrayList;
import java.util.List;

/**
 * Parses a subset of WKT into {@code List<List<Point>>}. Only supports LINESTRING and MULTILINESTRING.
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

    /// @return if there is at least one more character left to be parsed
    private boolean hasNext() {
        return hasNext(1);
    }

    private boolean hasNext(int i) {
        return (index + i) <= string.length();
    }

    private boolean isEOF() {
        return !hasNext(0);
    }

    private void next() {
        next(1);
    }

    private void next(int i) {
        this.index += i;
    }

    private char peek() {
        if (isEOF()) throw new WKTParseException("!!?peek!!");
        return peek(0);
    }

    private char peek(int lookahead) {
        if (!hasNext(lookahead)) throw new WKTParseException("!!?peek!!");
        return string.charAt(index + lookahead);
    }

    private String peekTill(int lookahead) {
        if (!hasNext(lookahead)) throw new WKTParseException("!!?peekTill!!");
        return string.substring(index, index + lookahead);
    }

    private boolean consumeIf(char c) {
        if (isEOF()) throw new WKTParseException("!!?consumeIf '" + c + "'!!");

        if (peek() == c) {
            next();
            return true;
        }
        return false;
    }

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

    private boolean consumeIf(CharacterPredicate predicate) {
        if (isEOF()) throw new WKTParseException("!!?consumeIf " + predicate + "!!");

        if (predicate.test(peek())) {
            next();
            return true;
        }
        return false;
    }

    private boolean consumeAll(CharacterPredicate predicate) {
        boolean consumed = false;
        while (hasNext() && consumeIf(predicate)) {
            consumed = true;
        }
        return consumed;
    }

    private boolean skipWhitespace() {
        return consumeAll(Character::isWhitespace);
    }

    private void throwIfNot(char c) {
        if (!consumeIf(c))
            throw new WKTParseException(String.valueOf(c));
    }

    private double parseNumber() {
        int i;
        try {
            for (i = index; i < string.length(); i++) {
                char c = string.charAt(i);
                // if it's not one of these valid number chars, break out and stop the number here
                if (!(Character.isDigit(c) || c == '-' || c == '.'))
                    break;
            }
            String s = string.substring(index, i);
            double n = Double.parseDouble(s);
            next(s.length());
            return n;
        } catch (NumberFormatException e) {
            throw new WKTParseException("!!number!!", e);
        }
    }

    List<Point> parseList() {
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
            if (!skipWhitespace())
                throw new WKTParseException("!!whitespace!!");
            double r = parseNumber();

            collected.add(new Point(l, r));
            skipWhitespace();

        } while (consumeIf(','));

        skipWhitespace();
        throwIfNot(')');
        skipWhitespace();

        return collected;
    }

    List<List<Point>> parseListList() {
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

    @VisibleForTesting
    List<List<Point>> parse() {
        skipWhitespace();

        if (consumeIf("LINESTRING")) {
            var parsed = parseList();
            if (hasNext())
                throw new WKTParseException("!!EOF!!");
            return List.of(parsed);
        }

        if (consumeIf("MULTILINESTRING")){
            var parsed = parseListList();
            if (hasNext())
                throw new WKTParseException("!!EOF!!");
            return parsed;
        }

        throw new WKTParseException("!!LINESTRING or MULTILINESTRING!!");
    }

    /**
     * An exception for errors encountered while parsing a WKT string.
     * Constructs an in depth detail message based on what was expected and what was actually there.
     * Errors with text surrounded in !! indicates a non-literal string, ie {@code '!!EOF!!'} means we reached the end of the string,
     * or {@code '!!number!!'} means it expected a number.
     * !!? indicates a method failing, ie {@code '!!?peek!!'}.
     */
     public class WKTParseException extends RuntimeException {

        public WKTParseException(char expected, Throwable cause) {
            super("Expected: '" + expected + "' but found '" + (hasNext() ? peek() : "!!EOF!!") + "' at index " + index + " while parsing '" + string + "'", cause);
        }

        public WKTParseException(String expected) {
            this(expected, null);
        }

        public WKTParseException(String expected, Throwable cause) {
            super("Expected: '" + expected +
                            "' but found '" +                       // This complicated ternary mess gets as much of a substring as we
                            (hasNext(expected.length()) ?           // can without throwing an IndexOutOfBounds exception. Cannot be done neatly an if before this
                                    peekTill(expected.length()) :   // as we cannot run code before a call to super (unless we update to Java 25).
                                    (hasNext() ? string.substring(index) : "!!EOF!!")) +
                            "' at index " + index + " while parsing '" + string + "'"
                    , cause);
        }
    }
}
