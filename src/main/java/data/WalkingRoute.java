package data;


import java.net.URL;
import java.time.Duration;

public class WalkingRoute extends MapRoute {

    public enum RouteType {
        ONE_WAY, RETURN, LOOP, EITHER, UNKNOWN
    }

    private final Difficulty difficulty;
    private final int minTime;
    private final int maxTime;
    private final RouteType routeType;

    public WalkingRoute(int objectId, String name, String description, Point location, String webpage, URL thumbnail, String region, String route, int length, Difficulty difficulty, int minTime, int maxTime, RouteType routeType) {
        super(objectId, name, description, location, webpage, thumbnail, region, route, length);
        this.difficulty = difficulty;
        this.minTime = minTime;
        this.maxTime = maxTime;
        this.routeType = routeType;
    }


    public Difficulty getDifficulty() {
        return difficulty;
    }

    public int getMinTime() { return minTime; }

    public int getMaxTime() {
        return maxTime;
    }

    public RouteType getRouteType() {
        return routeType;
    }

    public String getMapIcon() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
