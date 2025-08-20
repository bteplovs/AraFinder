package filter;

import java.util.*;

/**
 * Builder for {@link FilterParameters}
 * This builder collects optional filter criteria and produces an immutable instance via {@link #build()}
 */

public class FilterParametersBuilder {

    private String textQuery;
    private Set<String> regionsAnyOf;
    private Set<String> difficultiesAnyOf;
    private Set<String> facilitiesAnyOf;
    private Set<String> activitiesAnyOf;
    private Set<String> accessByAnyOf;
    private Set<String> landscapesAnyOf;

    /**
<<<<<<< HEAD
     * @param string String to normalise (trims, collapses whitespace, lowercases)
     * @return normalised A normalised string or null if input is null/blank
=======
     * Normalises a string by trimming it, collapsing whitespace and converting to lowercase.
     * @param string String to normalise
     * @return Normalised string or null if input is null/blank
>>>>>>> 9d37c506a0d46e38ac5d78985ddc534755b501ff
     */
    private static String normalise(String string) {
        if (string == null) {
            return null;
        }
        String normalised = string.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
        return normalised.isEmpty() ? null : normalised;
    }

    /**
<<<<<<< HEAD
     * @param set Set to be normalised (trims, collapses whitespace, lowercases
     * @return normalisedSet Normalised set or null if normalisedSet is empty
=======
     * Normalises each string in the colllection, removing duplicates once normalized
     * @param set Collection of strings to be normalised
     * @return normalisedSet: normalised set or null if normalisedSet is empty
     * @see FilterParametersBuilder#normalise(String) 
>>>>>>> 9d37c506a0d46e38ac5d78985ddc534755b501ff
     */
    private static Set<String> normaliseSet(Collection<String> set) {
        if (set == null || set.isEmpty()) {
            return null;
        }
        Set<String> normalisedSet = new LinkedHashSet<>(set.size());
        for (String s : set) {
            String n = normalise(s);
            if (n != null) {
                normalisedSet.add(n);
            }
        }
        return normalisedSet.isEmpty() ? null : Set.copyOf(normalisedSet);
    }


    public FilterParametersBuilder textQuery(String textQuery) {
        this.textQuery = normalise(textQuery);
        return this;
    }

    public FilterParametersBuilder regionsAnyOf(Collection<String> var) {  this.regionsAnyOf = normaliseSet(var); return this; }
    public FilterParametersBuilder difficultiesAnyOf(Collection<String> var) { this.difficultiesAnyOf = normaliseSet(var); return this; }
    public FilterParametersBuilder facilitiesAnyOf(Collection<String> var) { this.facilitiesAnyOf = normaliseSet(var); return this; }
    public FilterParametersBuilder activitiesAnyOf(Collection<String> var) { this.activitiesAnyOf = normaliseSet(var); return this; }
    public FilterParametersBuilder accessByAnyOf(Collection<String> var) { this.accessByAnyOf = normaliseSet(var); return this; }
    public FilterParametersBuilder landscapesAnyOf(Collection<String> var) { this.landscapesAnyOf = normaliseSet(var); return this; }

    public FilterParametersBuilder regionsAnyOf(String... var) { return regionsAnyOf(var == null ? null : Arrays.asList(var)); }
    public FilterParametersBuilder difficultiesAnyOf(String... var) { return difficultiesAnyOf(var == null ? null : Arrays.asList(var)); }
    public FilterParametersBuilder facilitiesAnyOf(String... var) { return facilitiesAnyOf(var == null ? null : Arrays.asList(var)); }
    public FilterParametersBuilder activitiesAnyOf(String... var) { return activitiesAnyOf(var == null ? null : Arrays.asList(var)); }
    public FilterParametersBuilder accessByAnyOf(String... var) { return accessByAnyOf(var == null ? null : Arrays.asList(var)); }
    public FilterParametersBuilder landscapesAnyOf(String... var) { return landscapesAnyOf(var == null ? null : Arrays.asList(var)); }

    public FilterParameters build() {
        return new FilterParameters(
                textQuery,
                regionsAnyOf,
                difficultiesAnyOf,
                facilitiesAnyOf,
                activitiesAnyOf,
                accessByAnyOf,
                landscapesAnyOf
        );
    }
}