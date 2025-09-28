package data.filter;

import data.model.MapPoint;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

/**
 * Base class for building filters for filtering {@link MapPoint} objects. Contains builder fields for common fields used in
 * filtering for all {@link MapPoint} implementations.
 * @param <T> The type that this builds filters for. Primarily for type safety, has little functional use.
 * @see data.dao.SqlDao#get(SqlSpecification)
 */
@NotNullByDefault
public abstract class FilterBuilder<T extends MapPoint> {
    @Nullable protected String textQuery;
    @Nullable protected Set<String> regionsAnyOf;

    public FilterBuilder<T> textQuery(String textQuery) {
        this.textQuery = textQuery;
        return this;
    }

    public FilterBuilder<T> regionsAnyOf(Collection<String> var) {
        this.regionsAnyOf = FilterBuilder.normaliseSet(var);
        return this;
    }

    /**
     * Build the currently collected parameters into a {@link SqlSpecification}.
     * Subclasses overriding this method should use {@code super.build()}
     * then {@link SqlSpecification#and(SqlSpecification)} to build their specifications.
     * @return The built specification.
     */
    public SqlSpecification<T> build() {
        SqlSpecification<T> spec = Specifications.alwaysTrue();
        if (textQuery != null && !textQuery.isEmpty())
            spec = spec.and(Specifications.name(textQuery));
        if (regionsAnyOf != null) spec = spec.and(Specifications.region(regionsAnyOf));
        return spec;
    }

    /**
     * Normalises a string by trimming it, collapsing whitespace and converting to lowercase.
     * @param string String to normalise
     * @return Normalised string or null if input is null/blank
     */
    @Nullable
    private static String normalise(@Nullable String string) {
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
    @Nullable
    protected static Set<String> normaliseSet(@Nullable Collection<String> set) {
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
