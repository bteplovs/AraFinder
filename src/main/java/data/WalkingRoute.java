package data;

import java.net.URL;
import java.util.List;

public class WalkingRoute extends MapRoute {

    private final String description;
    private final String difficulty; // TODO: make Enum
    private final String completionTime; // TODO: This should not be string. Should be the type of a LocalTime but this requires processing from csv

    protected WalkingRoute(int objectId, Point point, String name, String webpage, URL thumbnail, String description, String difficulty, String completionTime, List<Point> route) {
        super(objectId, point, name, webpage, thumbnail, route);
        this.description = description;
        this.difficulty = difficulty;
        this.completionTime = completionTime;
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

    public String getMapIcon() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
