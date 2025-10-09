package acceptancetesting.cucumber.StepDefinitions;

import static org.junit.jupiter.api.Assertions.*;

import data.dao.CulturalContentDao;
import data.dao.builder.CulturalContentBuilder;
import data.model.CulturalContent;
import data.model.Hut;
import data.model.Point;
import data.repository.DatabaseManager;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CulturalContentSteps {

    private static final Logger logger = LogManager.getLogger(CulturalContentSteps.class);

    private static Path tempDir;

    private CulturalContentDao culturalContentDao;
    private CulturalContentBuilder culturalContentBuilder;

    private Hut hut;

    private static final String DATABASE_NAME = "test_database.db";

    @BeforeAll
    public static void beforeAll() throws IOException {
        tempDir = Files.createTempDirectory("CulturalContentSteps");
    }

    @Before
    public void setUp() throws IOException {
        Path dbFile = tempDir.resolve(DATABASE_NAME);
        String dbUrl = "jdbc:sqlite:" + dbFile;

        DatabaseManager databaseManager = new DatabaseManager(dbUrl);

        culturalContentDao = new CulturalContentDao(databaseManager);

        Set<String> facilities = new HashSet<>(Set.of("Toilet", "Fire"));
        hut =
                new Hut(
                        1,
                        "fake",
                        "testing purposes only",
                        new Point(-50.604167, 165.973),
                        null,
                        null,
                        "Canterbury",
                        false,
                        facilities);
    }

    @Given("the user chooses to add cultural content")
    public void theUserChoosesToAddCulturalContent() {

        culturalContentBuilder = culturalContentDao.create();
        culturalContentBuilder.point(hut);
    }

    @When("the user enters the English and Māori versions of the content")
    public void theUserEntersTheEnglishAndMaoriVersionsOfTheContent() {
        culturalContentBuilder.info("English Text");
    }

    @When("the user saves the content")
    public void theUserSavesTheContent() {
        culturalContentBuilder.build();
    }

    @Then("the system saves the cultural content successfully")
    public void theSystemSavesTheCulturalContentSuccessfully() {
        List<CulturalContent> culturalContent = culturalContentDao.getAll();

        assertEquals(1, culturalContent.size());
        assertEquals("English Text", culturalContent.getFirst().getInfo());
    }

    @AfterAll
    public static void tearDown() throws IOException {
        // Delete temp directory and all contents
        if (tempDir != null && Files.exists(tempDir)) {
            Files.walk(tempDir)
                    .forEach(
                            path -> {
                                try {
                                    Files.delete(path);
                                } catch (IOException e) {
                                    logger.warn("Failed to delete temp file: {}", path, e);
                                }
                            });
        }
    }
}
