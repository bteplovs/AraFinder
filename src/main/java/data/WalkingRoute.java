package data;

import org.apache.commons.lang3.builder.Diff;
import service.CompletionTimeNormaliser.CompletionTime;

import java.util.EnumSet;

public class WalkingRoute {

    public enum Difficulty {
        EASY, INTERMEDIATE, ADVANCED, EXPERT, UNKNOWN;
    }

    private int objectId;
    private String name;
    private String description;
    private final EnumSet<Difficulty> difficulty;
    private final CompletionTime completionTime;

    // TODO: URL for thumbnail, webpage
    // TODO: MapRoute


    public WalkingRoute(int objectId, String name, String description, EnumSet<Difficulty> difficulty, CompletionTime completionTime) {
        this.objectId = objectId;
        this.name = name;
        this.description = description;
        this.difficulty = difficulty;
        this.completionTime = completionTime;
    }

    public String getName() {
        return name;
    }
    public String getDescription() { return description; }
    public CompletionTime getCompletionTime() { return completionTime; }
    public EnumSet<Difficulty> getDifficulty() { return difficulty; }
    public int getObjectId() { return objectId; }
}
