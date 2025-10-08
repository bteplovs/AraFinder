package acceptancetesting.cucumber.StepDefinitions;

import data.dao.CulturalContentDao;
import data.dao.WalkingRouteDao;
import data.filter.WalkingRouteFilterBuilder;
import data.model.Difficulty;
import data.model.WalkingRoute;
import data.repository.DatabaseManager;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import service.DifficultyNormaliser;
import service.xlsximporter.XlsxImporter;
import service.xlsximporter.parsers.WalkingRouteRowParser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SearchAndFilterSteps {

    private static final Logger logger = LogManager.getLogger(CulturalContentDao.class);

    private Path tempDir;

    private WalkingRouteDao walkingRouteDao;
    private WalkingRouteFilterBuilder walkingRouteFilterBuilder;

    private int numberOfWalkingRoutes;

    private static final String DATABASE_NAME = "test_database.db";

    @Before
    public void before() throws IOException {
        tempDir = Files.createTempDirectory("culturalContentTest");

        Path dbFile = tempDir.resolve(DATABASE_NAME);
        String dbUrl = "jdbc:sqlite:" + dbFile;

        DatabaseManager databaseManager = new DatabaseManager(dbUrl);
        walkingRouteDao = new WalkingRouteDao(databaseManager);

        walkingRouteFilterBuilder = new WalkingRouteFilterBuilder();

        XlsxImporter<WalkingRoute> xlsxImporter = new XlsxImporter<>(new WalkingRouteRowParser());
        List<WalkingRoute> walkingRoutes =  xlsxImporter.importFromStream(getClass().getResourceAsStream("/data/test_walking_data.xlsx"));

        walkingRouteDao.createAll(walkingRoutes);

        logger.info("Walking Routes created");
    }


    @Given("the dataset is loaded")
    public void theDatasetIsLoaded() {
        assertNotNull(walkingRouteDao);
        assertFalse(walkingRouteDao.getAll().isEmpty());
        numberOfWalkingRoutes = walkingRouteDao.getAll().size();
        logger.info("{} walking routes in the database", numberOfWalkingRoutes);
    }

    @When("the user enters text search criteria, {string}")
    public void theUserEntersTextSearchCriteria(String text) {
        walkingRouteFilterBuilder.textQuery(text);
    }

    @When("the user enters difficulty search criteria, {string}")
    public void theUserEntersDifficultySearchCriteria(String difficultiesStr) {
        walkingRouteFilterBuilder.difficultiesAnyOf(DifficultyNormaliser.normalise(difficultiesStr));
    }

    @When("the user doesnt apply any filters")
    public void theUserDoesntApplyAnyFilters() {
        // clean filters
        walkingRouteFilterBuilder = new WalkingRouteFilterBuilder();
    }

    @Then("the system filters the dataset and displays only routes matching {string}")
    public void theSystemFiltersTheDatasetAndDisplaysOnlyRoutesMatching(String name) {
        List<WalkingRoute> walkingRoutes = walkingRouteDao.get(walkingRouteFilterBuilder.build());


        assertNotNull(walkingRoutes);
        assertFalse(walkingRoutes.isEmpty());
        assertTrue(walkingRoutes.stream().allMatch(walkingRoute -> walkingRoute.getName().contains(name) || walkingRoute.getName().contains(name.toLowerCase())));
    }

    @Then("the system filters the dataset and displays zero matching routes")
    public void the_system_displays_zero_matching_routes() {
        List<WalkingRoute> walkingRoutes = walkingRouteDao.get(walkingRouteFilterBuilder.build());
        assertNotNull(walkingRoutes);
        assertTrue(walkingRoutes.isEmpty(), "Expected no routes, but some were returned");
    }

    @Then("the system filters the dataset and displays All routes")
    public void theSystemFiltersTheDatasetAndDisplaysAllRoutes() {
        List<WalkingRoute> walkingRoutes = walkingRouteDao.get(walkingRouteFilterBuilder.build());
        assertNotNull(walkingRoutes);
        assertFalse(walkingRoutes.isEmpty(), "Expected routes, but none were returned");
        assertEquals(numberOfWalkingRoutes, walkingRoutes.size());
    }


    @Then("the system filters the dataset and displays only routes with difficulty {string}")
    public void theSystemFiltersTheDatasetAndDisplaysOnlyRoutesWithDifficulty(String difficultiesStr) {
        EnumSet<Difficulty> difficulties = DifficultyNormaliser.normalise(difficultiesStr);

        List<WalkingRoute> walkingRoutes = walkingRouteDao.get(walkingRouteFilterBuilder.build());


        assertNotNull(walkingRoutes);
        assertFalse(walkingRoutes.isEmpty(), "Expected routes, but none were returned");
        assertTrue(walkingRoutes.stream().allMatch(walkingRoute -> difficulties.contains(walkingRoute.getDifficulty())));
    }

    @After
    public void tearDown() throws IOException {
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
