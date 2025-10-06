package data.model;

import java.net.URL;
import java.util.Objects;

public class WalkingRoute extends MapRoute {

    public enum RouteType {
        ONE_WAY,
        RETURN,
        LOOP,
        EITHER,
        UNKNOWN
    }

    private final Difficulty difficulty;
    private final int minTime;
    private final int maxTime;
    private final RouteType routeType;

    public WalkingRoute(
            int objectId,
            String name,
            String description,
            Point location,
            String webpage,
            URL thumbnail,
            String region,
            String route,
            int length,
            Difficulty difficulty,
            int minTime,
            int maxTime,
            RouteType routeType) {
        super(objectId, name, description, location, webpage, thumbnail, region, route, length);
        this.difficulty = difficulty;
        this.minTime = minTime;
        this.maxTime = maxTime;
        this.routeType = routeType;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public int getMinTime() {
        return minTime;
    }

    public int getMaxTime() {
        return maxTime;
    }

    public RouteType getRouteType() {
        return routeType;
    }

    public String getMapIcon() {
        return "icon/walking_route.png";
    }

    @Override
    public String toString() {
        // Spotless:off
        return "WalkingRoute{"
                + "name="
                + getName()
                + ", difficulty="
                + difficulty
                + ", minTime="
                + minTime
                + ", maxTime="
                + maxTime
                + ", routeType="
                + routeType
                + ", description='"
                + description
                + '\''
                + '}';
        // Spotless:on
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof WalkingRoute oRoute)) return false;
        return super.equals(oRoute)
                && minTime == oRoute.minTime
                && maxTime == oRoute.maxTime
                && difficulty == oRoute.difficulty
                && routeType == oRoute.routeType;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), difficulty, minTime, maxTime, routeType);
    }
}
