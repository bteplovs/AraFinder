package filter;

import data.dao.MapPointSpecification;
import data.dao.SqlSpecification;
import data.model.Campsite;
import java.util.Collection;
import java.util.Set;

public class CampsiteFilterBuilder extends FilterBuilder<Campsite> {
    private Set<String> facilitiesAnyOf;

    @Override
    public SqlSpecification<Campsite> build() {
        SqlSpecification<Campsite> base = super.build();
        if (facilitiesAnyOf != null)
            base = base.and(MapPointSpecification.facilities(facilitiesAnyOf));
        return base;
    }

    public CampsiteFilterBuilder facilitiesAnyOf(Collection<String> var) {
        this.facilitiesAnyOf = normaliseSet(var);
        return this;
    }

    public CampsiteFilterBuilder activitiesAnyOf(Collection<String> var) {
        this.activitiesAnyOf = normaliseSet(var);
        return this;
    }

    public CampsiteFilterBuilder accessByAnyOf(Collection<String> var) {
        this.accessByAnyOf = normaliseSet(var);
        return this;
    }
}
