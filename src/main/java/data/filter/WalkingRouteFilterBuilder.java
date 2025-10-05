package data.filter;

import data.model.Difficulty;
import data.model.WalkingRoute;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

/**
 * A builder for building filters for filtering huts with {@link data.dao.WalkingRouteDao}
 * @see data.dao.WalkingRouteDao#get(SqlSpecification)
 */
@NotNullByDefault
public class WalkingRouteFilterBuilder extends FilterBuilder<WalkingRoute> {

    @Nullable private Double minDistance;
    @Nullable private Double maxDistance;
    @Nullable private Set<Difficulty> difficultiesAnyOf;

    @Override
    public SqlSpecification<WalkingRoute> build() {
        SqlSpecification<WalkingRoute> base = super.build();

        if (minDistance != null) base = base.and(Specifications.minDistance(minDistance));
        if (maxDistance != null) base = base.and(Specifications.maxDistance(maxDistance));
        if (difficultiesAnyOf != null)
            base = base.and(Specifications.difficulties(difficultiesAnyOf));

        return base;
    }

    public WalkingRouteFilterBuilder difficultiesAnyOf(Collection<Difficulty> var) {
        this.difficultiesAnyOf = new LinkedHashSet<>(var);
        return this;
    }

    public WalkingRouteFilterBuilder minDistance(Double var) {
        this.minDistance = var;
        return this;
    }

    public WalkingRouteFilterBuilder maxDistance(Double var) {
        this.maxDistance = var;
        return this;
    }
}
