package data;


import java.net.URL;
import java.time.Duration;

public class WalkingRoute extends MapRoute {

    public enum RouteType {
        ONE_WAY, RETURN, LOOP, EITHER, UNKNOWN
    }

    private final Difficulty difficulty;
    private final int completionTime;
    private final int minTime;
    private final int maxTime;
    // Change back to protected
    public WalkingRoute(int objectId, String name, String description, Point location, String webpage, URL thumbnail, String route, int length, Difficulty difficulty, int completionTime, int minTime, int maxTime, RouteType routeType) {
        super(objectId, name, description, location, webpage, thumbnail, route, length);
        this.difficulty = difficulty;
        this.completionTime = completionTime;
        this.minTime = minTime;
        this.maxTime = maxTime;
    }


    public Difficulty getDifficulty() {
        return difficulty;
    }

    public int getCompletionTime() {
        return completionTime;
    }

    public int getMinTime() { return minTime; }

    public int getMaxTime() { return maxTime; }

    public String getMapIcon() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
