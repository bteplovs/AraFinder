package data.dao.builder;

import data.model.Difficulty;
import data.model.WalkingRoute;

/** Builds and saves a {@link WalkingRoute} from provided parameters. */
public interface WalkingRouteBuilder extends MapPointBuilder<WalkingRoute> {
    WalkingRouteBuilder difficulty(Difficulty difficulty);

    WalkingRouteBuilder minTime(Integer minTime);

    WalkingRouteBuilder maxTime(Integer maxTime);

    WalkingRouteBuilder routeType(WalkingRoute.RouteType routeType);

    WalkingRouteBuilder route(String route);

    WalkingRouteBuilder length(Integer length);
}
