package filter;

import data.Difficulty;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;

public class FilterParametersBuilder {

    private static final Logger logger = LogManager.getLogger(FilterParametersBuilder.class);

    private String textQuery;
    private Set<String> regionsAnyOf;
    private Set<Difficulty> difficultiesAnyOf;
    private Set<String> facilitiesAnyOf;
    private Set<String> activitiesAnyOf;
    private Set<String> accessByAnyOf;
    private Set<String> landscapesAnyOf;
    private Double minDistance;
    private Double maxDistance;

    /**
     * Normalises a string by trimming it, collapsing whitespace and converting to lowercase.
     * @param string String to normalise
     * @return Normalised string or null if input is null/blank
     */
    private static String normalise(String string) {
        if (string == null) {
            return null;
        }
        String normalised = string.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
        return normalised.isEmpty() ? null : normalised;
    }

    /**
     * Normalises each string in the colllection, removing duplicates once normalised
     * @param set Collection of strings to be normalised
     * @return normalisedSet: normalised set or null if normalisedSet is empty
     * @see FilterParametersBuilder#normalise(String)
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
    public FilterParametersBuilder difficultiesAnyOf(Collection<Difficulty> var) { this.difficultiesAnyOf = new LinkedHashSet<>(var); return this; }
    public FilterParametersBuilder facilitiesAnyOf(Collection<String> var) { this.facilitiesAnyOf = normaliseSet(var); return this; }
    public FilterParametersBuilder activitiesAnyOf(Collection<String> var) { this.activitiesAnyOf = normaliseSet(var); return this; }
    public FilterParametersBuilder accessByAnyOf(Collection<String> var) { this.accessByAnyOf = normaliseSet(var); return this; }
    public FilterParametersBuilder landscapesAnyOf(Collection<String> var) { this.landscapesAnyOf = normaliseSet(var); return this; }

    public FilterParametersBuilder regionsAnyOf(String... var) { return regionsAnyOf(var == null ? null : Arrays.asList(var)); }
    public FilterParametersBuilder difficultiesAnyOf(Difficulty... var) { return difficultiesAnyOf(var == null ? null : Arrays.asList(var)); }
    public FilterParametersBuilder facilitiesAnyOf(String... var) { return facilitiesAnyOf(var == null ? null : Arrays.asList(var)); }
    public FilterParametersBuilder activitiesAnyOf(String... var) { return activitiesAnyOf(var == null ? null : Arrays.asList(var)); }
    public FilterParametersBuilder accessByAnyOf(String... var) { return accessByAnyOf(var == null ? null : Arrays.asList(var)); }
    public FilterParametersBuilder landscapesAnyOf(String... var) { return landscapesAnyOf(var == null ? null : Arrays.asList(var)); }

    public FilterParametersBuilder minDistance(Double var) { this.minDistance = var; return this; }
    public FilterParametersBuilder maxDistance(Double var) { this.maxDistance = var; return this; }

    public FilterParameters build() {
        return new FilterParameters(
                textQuery,
                minDistance,
                maxDistance,
                regionsAnyOf,
                difficultiesAnyOf,
                facilitiesAnyOf,
                activitiesAnyOf,
                accessByAnyOf,
                landscapesAnyOf
        );
    }
}
