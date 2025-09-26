package data.dao.builder;

import data.model.Campsite;
import java.util.Set;

public interface CampsiteBuilder extends MapPointBuilder<Campsite> {
    CampsiteBuilder withBookable(Boolean bookable);

    CampsiteBuilder withFacilities(Set<String> facilities);

    CampsiteBuilder withCategory(String category);

    CampsiteBuilder withActivities(Set<String> activities);

    CampsiteBuilder withAccessibleVehicles(Set<String> accessibleVehicles);
}
