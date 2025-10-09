package acceptancetesting.cucumber.StepDefinitions;

import static org.junit.jupiter.api.Assertions.*;

import data.dao.WalkingRouteDao;
import data.filter.WalkingRouteFilterBuilder;
import data.model.Difficulty;
import data.model.WalkingRoute;
import data.repository.DatabaseManager;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;
import service.DifficultyNormaliser;
import service.xlsximporter.XlsxImporter;
import service.xlsximporter.parsers.WalkingRouteRowParser;

public class SearchAndFilterSteps {

    private static Path tempDir;

    private WalkingRouteDao walkingRouteDao;
    private WalkingRouteFilterBuilder walkingRouteFilterBuilder;

    private int numberOfWalkingRoutes;

    private static final String DATABASE_NAME = "test_database.db";

    @BeforeAll
    public static void beforeAll() throws IOException {
        tempDir = Files.createTempDirectory("SearchAndFilterSteps");
    }

    @Before
    public void before() throws IOException {
        Path dbFile = tempDir.resolve(DATABASE_NAME);
        String dbUrl = "jdbc:sqlite:" + dbFile;

        DatabaseManager databaseManager = new DatabaseManager(dbUrl);
        walkingRouteDao = new WalkingRouteDao(databaseManager);

        walkingRouteFilterBuilder = new WalkingRouteFilterBuilder();

        XlsxImporter<WalkingRoute> xlsxImporter = new XlsxImporter<>(new WalkingRouteRowParser());
        List<WalkingRoute> walkingRoutes =
                xlsxImporter.importFromStream(
                        getClass().getResourceAsStream("/data/test_walking_data.xlsx"));

        walkingRouteDao.createAll(walkingRoutes);
    }

    @Given("the dataset is loaded")
    public void theDatasetIsLoaded() {
        assertNotNull(walkingRouteDao);
        assertFalse(walkingRouteDao.getAll().isEmpty());
        numberOfWalkingRoutes = walkingRouteDao.getAll().size();
    }

    @When("the user searches for {string}")
    public void theUserEntersTextSearchCriteria(String text) {
        walkingRouteFilterBuilder.textQuery(text);
    }

    @When("the user filters routes by difficulty {string}")
    public void theUserEntersDifficultySearchCriteria(String difficultiesStr) {
        walkingRouteFilterBuilder.difficultiesAnyOf(
                DifficultyNormaliser.normalise(difficultiesStr));
    }

    @When("the user doesnt apply any filters")
    public void theUserDoesntApplyAnyFilters() {
        // clean filters
        walkingRouteFilterBuilder = new WalkingRouteFilterBuilder();
    }

    @When("the user filters by routes with a minimum distance of {int} km")
    public void theUserSearchesForRoutesWithAMinimumDistanceOfKm(Integer minDistance) {
        // we need to convert to meters
        walkingRouteFilterBuilder.minDistance(minDistance.doubleValue() * 1000);
    }

    @When("the user filters by routes with a maximum distance of {int} km")
    public void theUserSearchesForRoutesWithAMaximumDistanceOfKm(Integer maxDistance) {
        // We need to convert to meters
        walkingRouteFilterBuilder.maxDistance(maxDistance.doubleValue() * 1000);
    }

    @When("the user searches for routes in {string}")
    public void theUserSearchesForRoutesIn(String regionStr) {
        walkingRouteFilterBuilder.regionsAnyOf(normaliseRegionStr(regionStr));
    }

    @Then("only routes matching {string} are displayed")
    public void theSystemFiltersTheDatasetAndDisplaysOnlyRoutesMatching(String name) {
        List<WalkingRoute> walkingRoutes = walkingRouteDao.get(walkingRouteFilterBuilder.build());

        assertNotNull(walkingRoutes);
        assertFalse(walkingRoutes.isEmpty());
        walkingRoutes.forEach(
                walkingRoute ->
                        assertTrue(
                                walkingRoute.getName().contains(name)
                                        || walkingRoute.getName().contains(name.toLowerCase())));
    }

    @Then("no routes are displayed")
    public void theSystemDisplaysZeroMatchingRoutes() {
        List<WalkingRoute> walkingRoutes = walkingRouteDao.get(walkingRouteFilterBuilder.build());
        assertNotNull(walkingRoutes);
        assertTrue(walkingRoutes.isEmpty(), "Expected no routes, but some were returned");
    }

    @Then("all routes are displayed")
    public void theSystemFiltersTheDatasetAndDisplaysAllRoutes() {
        List<WalkingRoute> walkingRoutes = walkingRouteDao.get(walkingRouteFilterBuilder.build());
        assertNotNull(walkingRoutes);
        assertFalse(walkingRoutes.isEmpty(), "Expected routes, but none were returned");
        assertEquals(numberOfWalkingRoutes, walkingRoutes.size());
    }

    @Then("only routes with difficulty {string} are displayed")
    public void theSystemFiltersTheDatasetAndDisplaysOnlyRoutesWithDifficulty(
            String difficultiesStr) {
        EnumSet<Difficulty> difficulties = DifficultyNormaliser.normalise(difficultiesStr);

        List<WalkingRoute> walkingRoutes = walkingRouteDao.get(walkingRouteFilterBuilder.build());

        assertNotNull(walkingRoutes);
        assertFalse(walkingRoutes.isEmpty(), "Expected routes, but none were returned");
        assertTrue(
                walkingRoutes.stream()
                        .allMatch(
                                walkingRoute ->
                                        difficulties.contains(walkingRoute.getDifficulty())));
    }

    @Then("only routes longer than {int} km are displayed")
    public void theSystemFiltersTheDatasetAndDisplaysOnlyRoutesWithLengthGreaterThan(
            int minDistance) {
        List<WalkingRoute> walkingRoutes = walkingRouteDao.get(walkingRouteFilterBuilder.build());

        assertNotNull(walkingRoutes);
        assertFalse(walkingRoutes.isEmpty(), "Expected routes, but none were returned");
        assertTrue(
                walkingRoutes.stream()
                        .allMatch(walkingRoute -> walkingRoute.getLength() >= minDistance * 1000));
    }

    @Then("only routes shorter than {int} km are displayed")
    public void theSystemFiltersTheDatasetAndDisplaysOnlyRoutesWithLengthLessThan(int maxDistance) {
        List<WalkingRoute> walkingRoutes = walkingRouteDao.get(walkingRouteFilterBuilder.build());

        assertNotNull(walkingRoutes);
        assertFalse(walkingRoutes.isEmpty(), "Expected routes, but none were returned");
        assertTrue(
                walkingRoutes.stream()
                        .allMatch(walkingRoute -> walkingRoute.getLength() <= maxDistance * 1000));
    }

    @Then("only routes in {string} are displayed")
    public void onlyRoutesInAreDisplayed(String regionStr) {
        Set<String> regions = normaliseRegionStr(regionStr);

        List<WalkingRoute> walkingRoutes = walkingRouteDao.get(walkingRouteFilterBuilder.build());

        assertNotNull(walkingRoutes);
        assertFalse(walkingRoutes.isEmpty(), "Expected routes, but none were returned");
        assertTrue(
                walkingRoutes.stream()
                        .allMatch(
                                walkingRoute ->
                                        regions.contains(walkingRoute.getRegion().toLowerCase())));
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

    /**
     * Normalizes a comma-separated string of regions into a Set. This is just a helper for taking an array in cucumber
     *
     * @param regionStr A comma-separated string of regions (e.g., "canterbury, northland, Southland ").
     * @return A {@code Set<String>} containing the normalized, unique, and lowercase region names.
     */
    private Set<String> normaliseRegionStr(String regionStr) {
        return Arrays.stream(regionStr.split("\\s*,\\s*"))
                .map(String::trim)
                .map(String::toLowerCase)
                .collect(Collectors.toSet());
    }
}
