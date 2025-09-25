package filter;

import data.dao.MapPointSpecification;
import data.dao.SqlSpecification;
import data.model.MapPoint;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

public abstract class FilterBuilder<T extends MapPoint> {
    protected String textQuery;
    protected Set<String> regionsAnyOf;

    public FilterBuilder<T> withTextQuery(String textQuery) {
        this.textQuery = textQuery;
        return this;
    }

    public FilterBuilder<T> regionsAnyOf(Collection<String> var) {
        this.regionsAnyOf = FilterBuilder.normaliseSet(var);
        return this;
    }

    public SqlSpecification<T> build() {
        MapPointSpecification<T> spec = MapPointSpecification.alwaysTrue();
        if (textQuery != null && !textQuery.isEmpty())
            spec = spec.and(MapPointSpecification.name(textQuery));
        if (regionsAnyOf != null)
            spec = spec.and(MapPointSpecification.region(regionsAnyOf));
        return spec;
    }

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
     * @see CampsiteFilterBuilder#normalise(String)
     */
    protected static Set<String> normaliseSet(Collection<String> set) {
        if (set == null || set.isEmpty()) {
            return null;
        }
        Set<String> normalisedSet = new LinkedHashSet<>(set.size());
        for (String s : set) {
            String n = FilterBuilder.normalise(s);
            if (n != null) {
                normalisedSet.add(n);
            }
        }
        return normalisedSet.isEmpty() ? null : Set.copyOf(normalisedSet);
    }
}
