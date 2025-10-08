package acceptancetesting.cucumber.StepDefinitions;

import static org.junit.jupiter.api.Assertions.*;

import data.model.*;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openpdf.text.pdf.PdfReader;
import org.openpdf.text.pdf.parser.PdfTextExtractor;
import service.TripPdfExporter;

public class TripExportSteps {

    private static final Logger logger = LogManager.getLogger(TripExportSteps.class);

    private Trip trip;

    private Path exportPath;
    private Path tempDir;


    @Before
    public void setup() throws IOException {

        tempDir = Files.createTempDirectory("culturalContentTest");
    }

    @Given("the user selects the trip named {string} that they want to export")
    public void theUserSelectsTheTripTheyWantToExport(String tripName) {

        WalkingRoute route =
                new WalkingRoute(
                        1,
                        tripName,
                        "testing purposes only",
                        new Point(-49.604167, 165.973),
                        null,
                        null,
                        "Ruapehu",
                        "LINESTRING (0 0)",
                        100,
                        Difficulty.EASY,
                        200,
                        400,
                        WalkingRoute.RouteType.ONE_WAY);

        Map<String, Boolean> gear = Map.of("Boots", true);

        trip =
                new Trip(
                        1,
                        "Fun trip",
                        LocalDate.now(),
                        LocalDate.now().plusDays(1),
                        "Notes",
                        gear,
                        route);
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
