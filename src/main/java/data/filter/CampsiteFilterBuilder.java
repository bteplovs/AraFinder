package data.filter;

import data.model.Campsite;
import java.util.Collection;
import java.util.Set;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

/**
 * A builder for building filters for filtering campsites with {@link data.dao.CampsiteDao}
 * @see data.dao.CampsiteDao#get(SqlSpecification)
 */
@NotNullByDefault
public class CampsiteFilterBuilder extends FilterBuilder<Campsite> {

    @Nullable private Set<String> facilitiesAnyOf;
    @Nullable private Set<String> activitiesAnyOf;
    @Nullable private Set<String> accessByAnyOf;

    @Override
    public SqlSpecification<Campsite> build() {
        SqlSpecification<Campsite> base = super.build();
        if (facilitiesAnyOf != null) base = base.and(Specifications.facilities(facilitiesAnyOf));
        if (activitiesAnyOf != null) base = base.and(Specifications.activities(activitiesAnyOf));
        if (accessByAnyOf != null) base = base.and(Specifications.accessBy(accessByAnyOf));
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
