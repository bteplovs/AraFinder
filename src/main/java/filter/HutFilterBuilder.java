package filter;

import data.dao.MapPointSpecification;
import data.dao.SqlSpecification;
import data.model.Hut;
import java.util.Collection;
import java.util.Set;

public class HutFilterBuilder extends FilterBuilder<Hut> {
    private Set<String> facilitiesAnyOf;

    @Override
    public SqlSpecification<Hut> build() {
        SqlSpecification<Hut> base = super.build();

        if (facilitiesAnyOf != null)
            base = base.and(MapPointSpecification.facilities(facilitiesAnyOf));

        return base;
    }

    public HutFilterBuilder facilitiesAnyOf(Collection<String> var) {
        this.facilitiesAnyOf = normaliseSet(var);
        return this;
    }
}
