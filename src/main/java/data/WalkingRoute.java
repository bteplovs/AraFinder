package data;

public class WalkingRoute extends MapRoute {
    private int objectId;
    private String name;
    private String description;
    private String difficulty; // TODO: make Enum
    private String completionTime; // TODO: This should not be string. Should be the type of a LocalTime but this requires processing from csv

    // TODO: URL for thumbnail, webpage
    // TODO: MapRoute


    public WalkingRoute(int objectId, String name, String description, String difficulty, String completionTime) {
        this.objectId = objectId;
        this.name = name;
        this.description = description;
        this.difficulty = difficulty;
        this.completionTime = completionTime;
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
}
