package acceptancetesting.cucumber.StepDefinitions;

import static acceptancetesting.cucumber.StepDefinitions.CucumberTestContext.createDatabaseManager;
import static acceptancetesting.cucumber.StepDefinitions.CucumberTestContext.getTempDir;
import static org.junit.jupiter.api.Assertions.*;

import data.dao.TripDao;
import data.dao.WalkingRouteDao;
import data.model.*;
import data.repository.DatabaseManager;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;
import org.openpdf.text.pdf.PdfReader;
import org.openpdf.text.pdf.parser.PdfTextExtractor;
import service.TripPdfExporter;

public class TripSteps {

    private Trip trip;
    private WalkingRoute walkingRoute;
    private TripDao tripDao;

    private Path exportPath;

    @Before
    public void before() {
        DatabaseManager databaseManager = createDatabaseManager();

        tripDao = new TripDao(databaseManager);

        // make test walking route
        WalkingRouteDao walkingRouteDao = new WalkingRouteDao(databaseManager);
        walkingRoute =
                walkingRouteDao
                        .create()
                        .length(100)
                        .route("LINESTRING (0 0)")
                        .difficulty(Difficulty.EASY)
                        .maxTime(400)
                        .minTime(200)
                        .routeType(WalkingRoute.RouteType.ONE_WAY)
                        .withName("Test name")
                        .withDescription("Testing description")
                        .withLocation(new Point(-49.604167, 165.973))
                        .withWebpage(null)
                        .withThumbnail(null)
                        .withRegion("Region")
                        .build();
    }

    @Given("the user has a trip named {string} with notes {string}")
    public void theUserHasATripSavedNamed(String tripName, String notes) {

        Map<String, Boolean> gear = Map.of("Boots", true);

        trip =
                tripDao.create()
                        .tripName(tripName)
                        .destination(walkingRoute)
                        .notes(notes)
                        .gear(gear)
                        .startDate(LocalDate.of(2003, 10, 9))
                        .endDate(LocalDate.of(2003, 10, 11))
                        .build();

        assertNotNull(trip, "Trip should not be null");
    }

    @When("the user updates the trip name to {string}")
    public void theUserUpdatesTheTripNameTo(String newTripName) {
        trip = tripDao.update(trip).tripName(newTripName).build();
    }

    @When("the user chooses where to save the exported trip")
    public void theUserChoosesWhereToSaveTheExportedTrip() throws Exception {
        // Simulate file chooser
        exportPath = Files.createTempFile(getTempDir(), "exported_trip", ".pdf");
    }

    @Then("the trip is saved in PDF format to the chosen file location")
    public void theTripIsSavedInPDFFormatToTheChosenFileLocation() {
        TripPdfExporter tripPdfExporter = new TripPdfExporter(trip);
        tripPdfExporter.savePDF(exportPath.toString());

        String pdfContent;
        try (PdfReader reader = new PdfReader(exportPath.toString())) {
            PdfTextExtractor extractor = new PdfTextExtractor(reader);
            pdfContent = extractor.getTextFromPage(1, false);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        assertNotNull(pdfContent, "PDF content should not be null");
        assertTrue(Files.exists(exportPath), "PDF file should exist");
        assertTrue(pdfContent.contains(trip.getTripName()), "PDF should contain the trip name");
        assertTrue(pdfContent.contains(trip.getNotes()), "PDF should contain the trip notes");
        assertTrue(
                Pattern.compile("Gear List:\\s*□\\s*Boots").matcher(pdfContent).find(),
                "gear list should match");
    }

    @Then("the trip is saved in the database")
    public void theTripIsSavedInTheDatabase() {
        Trip tripFromDb = tripDao.getById(trip.getId());

        assertNotNull(tripFromDb, "Trip should not be null");
        assertEquals(tripFromDb.getTripName(), trip.getTripName(), "Trip should be the same");
    }

    /// //////
    ///
    @Given("the user chooses a map point called {string}")
    public void theUserChoosesAMapPointCalled(String mapPoint) {
        DatabaseManager databaseManager = createDatabaseManager();

        tripDao = new TripDao(databaseManager);

        WalkingRouteDao walkingRouteDao = new WalkingRouteDao(databaseManager);
        walkingRoute =
                walkingRouteDao
                        .create()
                        .length(100)
                        .route("LINESTRING (0 0)")
                        .difficulty(Difficulty.EASY)
                        .maxTime(400)
                        .minTime(200)
                        .routeType(WalkingRoute.RouteType.ONE_WAY)
                        .withName(mapPoint)
                        .withDescription("Testing description")
                        .withLocation(new Point(-49.604167, 165.973))
                        .withWebpage(null)
                        .withThumbnail(null)
                        .withRegion("Region")
                        .build();

        assertNotNull(walkingRoute, "route should not be null");
    }

    @When("the user selects a dates {string} {string} and a title {string}")
    public void theUserSelectsADateAndATitle(String start, String end, String title) {
        trip =
                tripDao.create()
                        .tripName(title)
                        .destination(walkingRoute)
                        .startDate(LocalDate.parse(start))
                        .endDate(LocalDate.parse(end))
                        .build();
    }

    @Then("a new trip {string} is created on route {string} with dates {string} {string}")
    public void aNewTripIsCreatedOnRouteWithDates(
            String tripName, String route, String startDate, String endDate) {
        assertNotNull(trip, "Trip should not be null");
        assertEquals(trip.getTripName(), tripName);
        assertEquals(trip.getDestination().getName(), route);
        assertEquals(trip.getStartDate(), LocalDate.parse(startDate));
        assertEquals(trip.getEndDate(), LocalDate.parse(endDate));
    }

    // @Given("the user has a trip named {string} with notes {string}")

    @When("the user updates the gear list to add {string}")
    public void theUserUpdatesTheGearListToAdd(String gearItem) {

        Map<String, Boolean> gear = new HashMap<>();
        gear.put(gearItem, true);
        trip = tripDao.update(trip).gear(gear).build();

        assertEquals(true, gear.get(gearItem), "gear list should match");
    }

    @Then("the trip is updated in the database")
    public void theTripIsUpdatedInTheDatabase() {
        assertEquals(
                trip.getGear(),
                Objects.requireNonNull(tripDao.getById(trip.getId())).getGear(),
                "gear list should match");
    }

    /// ///////

    // @Given("the user has a trip named {string} with notes {string}")

    @When("the user updates the dates from {string} to {string}")
    public void theUserUpdatesTheDatesFromTo(String start, String end) {
        LocalDate startDate = LocalDate.parse(start);
        LocalDate endDate = LocalDate.parse(end);

        trip = tripDao.update(trip).startDate(startDate).endDate(endDate).build();

        assertNotEquals(trip.getStartDate(), endDate, "start date should not match");
    }

    @Then("the dates are updated in the database")
    public void theDatesAreUpdatedInTheDatabase() {
        assertNotEquals(
                trip.getStartDate(),
                LocalDate.of(2003, 10, 9),
                "start date should be updated from previous");
        assertNotEquals(
                trip.getEndDate(),
                LocalDate.of(2003, 10, 11),
                "end date should be updated from previous");
    }

    /// ///

    @Given("Given the user has a trip named {string} with a single gear item {string}")
    public void givenTheUserHasATripNamedWithAGearItem(String TripName, String gearItem) {
        DatabaseManager databaseManager = createDatabaseManager();

        tripDao = new TripDao(databaseManager);

        WalkingRouteDao walkingRouteDao = new WalkingRouteDao(databaseManager);
        walkingRoute =
                walkingRouteDao
                        .create()
                        .length(100)
                        .route("LINESTRING (0 0)")
                        .difficulty(Difficulty.EASY)
                        .maxTime(400)
                        .minTime(200)
                        .routeType(WalkingRoute.RouteType.ONE_WAY)
                        .withName("Test route")
                        .withDescription("Testing description")
                        .withLocation(new Point(-49.604167, 165.973))
                        .withWebpage(null)
                        .withThumbnail(null)
                        .withRegion("Region")
                        .build();

        assertNotNull(walkingRoute, "route should not be null");

        Map<String, Boolean> gear = new HashMap<>();
        gear.put(gearItem, true);

        trip =
                tripDao.create()
                        .tripName(TripName)
                        .destination(walkingRoute)
                        .startDate(LocalDate.now())
                        .endDate(LocalDate.now().plusDays(1))
                        .gear(gear)
                        .build();
    }

    @When("the user removes the gear item {string}")
    public void theUserRemovesTheGearItem(String gearItem) {
        Map<String, Boolean> gear = new HashMap<>(trip.getGear());
        gear.remove(gearItem);

        trip = tripDao.update(trip).gear(gear).build();

        Map<String, Boolean> map = new HashMap<String, Boolean>();
        assertEquals(map, trip.getGear(), "gear list should match. both should be empty");
    }

    @Then("the {string} is removed from the trip gear list")
    public void theIsRemovedFromTheTripGearList(String gearItem) {}

    /// /////

    // @Given("the user has a trip named {string} with notes {string}")

    @When("the user deletes the trip from their trips")
    public void theUserDeletesTheTripFromTheirTrips() {
        tripDao.delete(trip);
    }

    @Then("the trip is deleted from the database")
    public void theTripIsDeletedFromTheDatabase() {
        assertNull(tripDao.getById(trip.getId()), "trip should not be null");
    }
}
