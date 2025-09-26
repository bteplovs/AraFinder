package data.dao.builder;

import data.model.Hut;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

public interface HutBuilder extends MapPointBuilder<Hut> {
    HutBuilder withBookable(@Nullable Boolean bookable);

    HutBuilder withFacilities(@Nullable Set<String> facilities);
}
