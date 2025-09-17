package filter;

import data.Difficulty;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;

public class FilterParameters {

    private static final Logger logger = LogManager.getLogger(FilterParameters.class);

    private final String textQuery;
    private final Double minLength;
    private final Double maxLength;
    private final Set<String> regionsAnyOf;
    private final Set<Difficulty> difficultiesAnyOf;
    private final Set<String> facilitiesAnyOf;
    private final Set<String> activitiesAnyOf;
    private final Set<String> accessByAnyOf;
    private final Set<String> landscapesAnyOf;

    FilterParameters(
            String textQuery,
            Double minLength,
            Double maxLength,
            Set<String> regionsAnyOf,
            Set<Difficulty> difficultiesAnyOf,
            Set<String> facilitiesAnyOf,
            Set<String> activitiesAnyOf,
            Set<String> accessByAnyOf,
            Set <String> landscapesAnyOf
    ) {
        this.textQuery = textQuery;
        this.minLength = minLength;
        this.maxLength = maxLength;
        this.regionsAnyOf = regionsAnyOf;
        this.difficultiesAnyOf = difficultiesAnyOf;
        this.facilitiesAnyOf = facilitiesAnyOf;
        this.activitiesAnyOf = activitiesAnyOf;
        this.accessByAnyOf = accessByAnyOf;
        this.landscapesAnyOf = landscapesAnyOf;
    }

    public String getTextQuery() { return textQuery; }
    public Double getMinLength() { return minLength; }
    public Double getMaxLength() { return maxLength; }
    public Set<String> getRegionsAnyOf() { return regionsAnyOf; }
    public Set<Difficulty> getDifficultiesAnyOf() { return difficultiesAnyOf; }
    public Set<String> getFacilitiesAnyOf() { return facilitiesAnyOf; }
    public Set<String> getActivitiesAnyOf() { return activitiesAnyOf; }
    public Set<String> getAccessByAnyOf() { return accessByAnyOf; }
    public Set<String> getLandscapesAnyOf() { return landscapesAnyOf; }

    /**
     * @param string String to be determined if is null/blank or not
     * @return Boolean value based on whether string is null/blank or not
     */
    private static boolean isBlank(String string) {
        return string == null || string.isBlank();
    }


    /**
     * @param set Set to be determined if is null/blank or not
     * @return null if set is null/empty, otherwise a copy of set

     */
    private static <T> Set<T> copyOrNull(Set<T> set) {
        return  (set == null || set.isEmpty()) ? null : Set.copyOf(set);
    }
}


