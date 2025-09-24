package data.dao;

import data.model.Campsite;
import java.util.Set;

public class CampsiteFilter extends FilterParameters<Campsite> {

    private final Set<String> facilitiesAnyOf;
    private final Set<String> activitiesAnyOf;
    private final Set<String> accessByAnyOf;

    public CampsiteFilter(
            String textQuery,
            Set<String> regionsAnyOf,
            Set<String> facilitiesAnyOf,
            Set<String> activitiesAnyOf,
            Set<String> accessByAnyOf) {
        super(textQuery, regionsAnyOf);
        this.facilitiesAnyOf = facilitiesAnyOf;
        this.activitiesAnyOf = activitiesAnyOf;
        this.accessByAnyOf = accessByAnyOf;
    }

    public Set<String> getFacilitiesAnyOf() {
        return facilitiesAnyOf;
    }

    public Set<String> getActivitiesAnyOf() {
        return activitiesAnyOf;
    }

    public Set<String> getAccessByAnyOf() {
        return accessByAnyOf;
    }
}
