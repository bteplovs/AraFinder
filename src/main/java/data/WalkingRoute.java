package data;

import java.net.URL;
import java.time.Duration;

public class WalkingRoute extends MapRoute {

    private final Difficulty difficulty;
    private final Duration completionTime;

    //remember to make protected again
    public WalkingRoute(int objectId, String name, String description, Point location, String webpage, URL thumbnail, String route, int length, Difficulty difficulty, Duration completionTime) {
        super(objectId, name, description, location, webpage, thumbnail, route, length);
        this.difficulty = difficulty;
        this.completionTime = completionTime;
    }


    public Difficulty getDifficulty() {
        return difficulty;
    }

    public Duration getCompletionTime() {
        return completionTime;
    }

    public String getMapIcon() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
