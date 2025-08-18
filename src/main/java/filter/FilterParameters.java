package filter;


import java.util.*;



public final class FilterParameters {

    private final String textQuery;
    private final Set<String> regionsAnyOf;
    private final Set<String> difficultiesAnyOf;
    private final Set<String> facilitiesAnyOf;
    private final Set<String> activitiesAnyOf;
    private final Set<String> accessByAnyOf;
    private final Set<String> landscapesAnyOf;

    FilterParameters(
            String textQuery,
            Set<String> regionsAnyOf,
            Set<String> difficultiesAnyOf,
            Set<String> facilitiesAnyOf,
            Set<String> activitiesAnyOf,
            Set<String> accessByAnyOf,
            Set <String> landscapesAnyOf
    ) {
        this.textQuery = textQuery;
        this.regionsAnyOf = regionsAnyOf;
        this.difficultiesAnyOf = difficultiesAnyOf;
        this.facilitiesAnyOf = facilitiesAnyOf;
        this.activitiesAnyOf = activitiesAnyOf;
        this.accessByAnyOf = accessByAnyOf;
        this.landscapesAnyOf = landscapesAnyOf;
    }

    public String getTextQuery() { return textQuery; }
    public Set<String> getRegionsAnyOf() { return regionsAnyOf; }
    public Set<String> getDifficultiesAnyOf() { return difficultiesAnyOf; }
    public Set<String> getFacilitiesAnyOf() { return facilitiesAnyOf; }
    public Set<String> getActivitiesAnyOf() { return activitiesAnyOf; }
    public Set<String> getAccessByAnyOf() { return accessByAnyOf; }
    public Set<String> getLandscapesAnyOf() { return landscapesAnyOf; }


    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private static <T> Set<T> copyOrNull(Set<T> set) {
        return  (set == null || set.isEmpty()) ? null : Set.copyOf(set);
    }
}
