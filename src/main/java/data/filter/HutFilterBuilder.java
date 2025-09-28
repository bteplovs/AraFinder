package data.filter;

import data.model.Hut;
import java.util.Collection;
import java.util.Set;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

/**
 * A builder for building filters for filtering huts with {@link data.dao.HutDao}
 * @see data.dao.HutDao#get(SqlSpecification)
 */
@NotNullByDefault
public class HutFilterBuilder extends FilterBuilder<Hut> {
    @Nullable private Set<String> facilitiesAnyOf;

    @Override
    public SqlSpecification<Hut> build() {
        SqlSpecification<Hut> base = super.build();

        if (facilitiesAnyOf != null) base = base.and(Specifications.facilities(facilitiesAnyOf));

        return base;
    }

    public HutFilterBuilder facilitiesAnyOf(Collection<String> var) {
        this.facilitiesAnyOf = normaliseSet(var);
        return this;
    }
}
