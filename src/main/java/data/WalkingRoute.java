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

    public WalkingRoute(int objectId, String name, String description, Point location, String webpage, URL thumbnail, String route, int length, Difficulty difficulty, int minTime, int maxTime, RouteType routeType) {
        super(objectId, name, description, location, webpage, thumbnail, route, length);
        this.difficulty = difficulty;
        this.minTime = minTime;
        this.maxTime = maxTime;
    }


    public Difficulty getDifficulty() {
        return difficulty;
    }

    public int getMinTime() { return minTime; }

    public int getMaxTime() { return maxTime; }

    public String getMapIcon() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
