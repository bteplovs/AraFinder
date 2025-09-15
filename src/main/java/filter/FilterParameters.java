package filter;

import data.Difficulty;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;

public class FilterParameters {

    private static final Logger logger = LogManager.getLogger(FilterParameters.class);

    private final String textQuery;
    private final Double minDistance;
    private final Double maxDistance;
    private final Set<String> regionsAnyOf;
    private final Set<Difficulty> difficultiesAnyOf;
    private final Set<String> facilitiesAnyOf;
    private final Set<String> activitiesAnyOf;
    private final Set<String> accessByAnyOf;

    FilterParameters(
            String textQuery,
            Double minDistance,
            Double maxDistance,
            Set<String> regionsAnyOf,
            Set<Difficulty> difficultiesAnyOf,
            Set<String> facilitiesAnyOf,
            Set<String> activitiesAnyOf,
            Set<String> accessByAnyOf
    ) {
        this.textQuery = textQuery;
        this.minDistance = minDistance;
        this.maxDistance = maxDistance;
        this.regionsAnyOf = regionsAnyOf;
        this.difficultiesAnyOf = difficultiesAnyOf;
        this.facilitiesAnyOf = facilitiesAnyOf;
        this.activitiesAnyOf = activitiesAnyOf;
        this.accessByAnyOf = accessByAnyOf;
    }

    public String getTextQuery() { return textQuery; }
    public Double getMinDistance() { return minDistance; }
    public Double getMaxDistance() { return maxDistance; }
    public Set<String> getRegionsAnyOf() { return regionsAnyOf; }
    public Set<Difficulty> getDifficultiesAnyOf() { return difficultiesAnyOf; }
    public Set<String> getFacilitiesAnyOf() { return facilitiesAnyOf; }
    public Set<String> getActivitiesAnyOf() { return activitiesAnyOf; }
    public Set<String> getAccessByAnyOf() { return accessByAnyOf; }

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


