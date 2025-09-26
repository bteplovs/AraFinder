package data.dao.builder;

import data.model.Campsite;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

public interface CampsiteBuilder extends MapPointBuilder<Campsite> {
    CampsiteBuilder withBookable(@Nullable Boolean bookable);

    CampsiteBuilder withFacilities(@Nullable Set<String> facilities);

    CampsiteBuilder withCategory(@Nullable String category);

    CampsiteBuilder withActivities(@Nullable Set<String> activities);

    CampsiteBuilder withAccessibleVehicles(@Nullable Set<String> accessibleVehicles);
}
