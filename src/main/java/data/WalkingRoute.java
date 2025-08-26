package data;

import java.net.URL;
import java.util.List;

public class WalkingRoute extends MapPoint {
    private final int objectId;
    private final String name;
    private final String description;
    private final String difficulty; // TODO: make Enum
    private final String completionTime; // TODO: This should not be string. Should be the type of a LocalTime but this requires processing from csv
    private final URL thumbnail;
    private final String webpage;
    private final List<Point> route;


    public WalkingRoute(int objectId, String name, String description, String difficulty, String completionTime, URL thumbnail, String webpage, List<Point> route, Point start) {
        super(start);
        this.objectId = objectId;
        this.name = name;
        this.description = description;
        this.difficulty = difficulty;
        this.completionTime = completionTime;
        this.thumbnail = thumbnail;
        this.webpage = webpage;
        this.route = route;

    }

    public WalkingRoute(int objectId, String name, String description, String difficulty, String completionTime, URL thumbnail, String webpage, List<Point> route) {
        this(objectId, name, description, difficulty, completionTime, thumbnail, webpage, route, route.getFirst());
    }

    public String getMapIcon() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public String getName() {
        return name;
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

    public int getObjectId() {
        return objectId;
    }

    public URL getThumbnail() {
        return thumbnail;
    }

    public String getWebpage() {
        return webpage;
    }

    public List<Point> getRoute() {
        return route;
    }
}
