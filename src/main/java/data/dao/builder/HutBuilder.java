package data.dao.builder;

import data.model.Hut;
import java.util.Set;

/** Builds and saves a {@link Hut} from provided parameters. */
public interface HutBuilder extends MapPointBuilder<Hut> {
    HutBuilder withBookable(Boolean bookable);

    HutBuilder withFacilities(Set<String> facilities);
}
