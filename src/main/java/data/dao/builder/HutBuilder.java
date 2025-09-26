package data.dao.builder;

import data.model.Hut;
import java.util.Set;

public interface HutBuilder extends MapPointBuilder<Hut> {
    HutBuilder withBookable(Boolean bookable);

    HutBuilder withFacilities(Set<String> facilities);
}
