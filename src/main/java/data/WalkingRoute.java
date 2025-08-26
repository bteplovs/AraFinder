package data;

import java.net.URL;
import java.util.List;

public class WalkingRoute extends MapPoint {

    private final String description;
    private final String difficulty; // TODO: make Enum
    private final String completionTime; // TODO: This should not be string. Should be the type of a LocalTime but this requires processing from csv
    private final List<Point> route;

    protected WalkingRoute(int objectId, Point point, String name, String webpage, URL thumbnail, String description, String difficulty, String completionTime, List<Point> route) {
        super(objectId, point, name, webpage, thumbnail);
        this.description = description;
        this.difficulty = difficulty;
        this.completionTime = completionTime;
        this.route = route;
    }

    public String getDescription() {
        return description;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getCompletionTime() {
        return completionTime;
    }

    public List<Point> getRoute() {
        return route;
    }

    public String getMapIcon() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
