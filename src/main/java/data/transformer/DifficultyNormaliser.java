package data.transformer;

import java.util.EnumSet;
import java.util.Locale;

/**
 * Converts DOC-style difficulty strings into a set of normalised {@link Difficulty} levels.
 * <h2>Behaviour</h2>
 * <ul>
 *   <li>Case-insensitive.</li>
 *   <li>Multiple difficulties are expected to comma separated looking through the dataset.</\li>
 *   <li>Multiple difficulties will include both.</li>
 *   <li>Unrecognised strings are ignored; if nothing matches, returns {@code {UNKNOWN}}.</li>
 * </ul>
 *
 * <p>Examples:</p>
 * <pre>
 * normalise("Easy")                             == [EASY]
 * normalise("Easiest")                          == [EASY]
 * normalise("Intermediate")                     == [INTERMEDIATE]
 * normalise("Intermediate, Advanced")           == [INTERMEDIATE, ADVANCED]
 * normalise("Advanced, Expert")                 == [ADVANCED, EXPERT]
 * normalise("Advanced, Expert, Easy")           == [ADVANCED, EXPERT, EASY]
 * normalise("  ") or normalise(null)            == [UNKNOWN]
 * </pre>
 */

public class DifficultyNormaliser {

    private DifficultyNormaliser() {}

    public enum Difficulty {
        EASY,
        INTERMEDIATE,
        ADVANCED,
        EXPERT,
        UNKNOWN
    }

    /**
     * Converts a raw difficulty string to a set of {@link Difficulty} enums
     * @param raw is the faw field from the dataset (may be null or blank)
     * @return an {@link EnumSet} of matched difficulties
     */

    public static EnumSet<Difficulty> normalise(String raw) {

        if (raw == null || raw.isBlank()) {
            return EnumSet.of(Difficulty.UNKNOWN);
        }

        String s = raw.trim();

        EnumSet<Difficulty> normalised = EnumSet.noneOf(Difficulty.class);

        // Split into the separate components via comma
        String[] components = s.split(",");
        for (String component : components) {
            String split = component.trim().toLowerCase(Locale.ROOT);
            if (split.isEmpty()) continue;

            switch (split) {
                case "easy", "easiest":
                    normalised.add(Difficulty.EASY);
                    break;
                case "intermediate":
                    normalised.add(Difficulty.INTERMEDIATE);
                    break;
                case "advanced":
                    normalised.add(Difficulty.ADVANCED);
                    break;
               case "expert":
                   normalised.add(Difficulty.EXPERT);
                   break;
               default:
                   // ignore the unknown tokens
            }
        }
        return normalised.isEmpty() ? EnumSet.of(Difficulty.UNKNOWN) : normalised;
    }
}
