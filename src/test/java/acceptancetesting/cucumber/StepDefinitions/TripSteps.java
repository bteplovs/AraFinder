package acceptancetesting.cucumber.StepDefinitions;

import static org.junit.jupiter.api.Assertions.*;

import data.dao.TripDao;
import data.dao.WalkingRouteDao;
import data.model.*;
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
import java.time.LocalDate;
import java.util.Map;
import java.util.regex.Pattern;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openpdf.text.pdf.PdfReader;
import org.openpdf.text.pdf.parser.PdfTextExtractor;
import service.TripPdfExporter;

public class TripSteps {

    private static final Logger logger = LogManager.getLogger(TripSteps.class);

    private Trip trip;
    private WalkingRoute walkingRoute;
    private TripDao tripDao;

    private Path exportPath;
    private static Path tempDir;

    private static final String DATABASE_NAME = "test_database.db";

    @BeforeAll
    public static void beforeAll() throws IOException {
        tempDir = Files.createTempDirectory("culturalContentTest");
    }

    @Before
    public void setup() throws IOException {
        Path dbFile = tempDir.resolve(DATABASE_NAME);
        String dbUrl = "jdbc:sqlite:" + dbFile;

        DatabaseManager databaseManager = new DatabaseManager(dbUrl);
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
                        .startDate(LocalDate.now())
                        .endDate(LocalDate.now().plusDays(1))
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
        exportPath = Files.createTempFile(tempDir, "exported_trip", ".pdf");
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

        logger.info(pdfContent);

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
        logger.error(tripDao.getAll());

        assertNotNull(tripFromDb, "Trip should not be null");
        assertEquals(tripFromDb.getTripName(), trip.getTripName(), "Trip should be the same");
    }

    @AfterAll
    public static void afterAll() throws IOException {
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
