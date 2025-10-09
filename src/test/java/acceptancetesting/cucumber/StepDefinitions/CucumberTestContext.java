package acceptancetesting.cucumber.StepDefinitions;

import data.repository.DatabaseManager;
import io.cucumber.java.AfterAll;
import io.cucumber.java.BeforeAll;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

public class CucumberTestContext {

    private static Path tempDir;

    private static final String DATABASE_NAME = "test_database.db";

    @BeforeAll
    public static void setup() throws IOException {
        tempDir = Files.createTempDirectory("SearchAndFilterSteps");
    }

    @AfterAll
    public static void tearDown() throws IOException {
        if (tempDir != null && Files.exists(tempDir)) {
            try (var walk = Files.walk(tempDir)) {
                walk.sorted(Comparator.reverseOrder())
                        .forEach(
                                path -> {
                                    try {
                                        Files.deleteIfExists(path);
                                    } catch (IOException e) {
                                        throw new RuntimeException(e);
                                    }
                                });
            }
        }
    }

    public static Path getTempDir() {
        return tempDir;
    }

    public static DatabaseManager createDatabaseManager() {
        Path dbFile = tempDir.resolve(DATABASE_NAME);
        String dbUrl = "jdbc:sqlite:" + dbFile;
        return new DatabaseManager(dbUrl);
    }
}
