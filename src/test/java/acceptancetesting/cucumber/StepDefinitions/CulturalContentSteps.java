package acceptancetesting.cucumber.StepDefinitions;

import static acceptancetesting.cucumber.StepDefinitions.CucumberTestContext.createDatabaseManager;
import static org.junit.jupiter.api.Assertions.*;

import data.dao.CulturalContentDao;
import data.dao.builder.CulturalContentBuilder;
import data.model.CulturalContent;
import data.model.Hut;
import data.model.Point;
import data.repository.DatabaseManager;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CulturalContentSteps {

    private CulturalContentDao culturalContentDao;
    private CulturalContentBuilder culturalContentBuilder;

    private Hut hut;

    @Before
    public void setUp() {
        DatabaseManager databaseManager = createDatabaseManager();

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
        culturalContentBuilder.info("English Text").maoriInfo("Maori text");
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
        assertEquals("Maori text", culturalContent.getFirst().getMaoriInfo());

        culturalContentDao.delete(culturalContent.getFirst());
    }

    @When("the user enters the English information, Māori information and URL")
    public void theUserEntersTheEnglishInformationMaoriInformationAndURL() {
        culturalContentBuilder
                .info("English Text")
                .maoriInfo("Maori text")
                .url("https://www.newzealand.com/nz/maori-culture/")
                .build();
    }

    @Then("the system save the cultural content with URL successfully")
    public void theSystemSaveTheCulturalContentWithURLSuccessfully() {
        List<CulturalContent> culturalContent = culturalContentDao.getAll();
        assertEquals(
                "https://www.newzealand.com/nz/maori-culture/",
                culturalContent.getFirst().getUrl());

        culturalContentDao.delete(culturalContent.getFirst());
    }

    @When("the user enters the English and Māori versions of the content with no selected image")
    public void theUserEntersTheEnglishAndMaoriVersionsOfTheContentWithNoSelectedImage() {
        culturalContentBuilder
                .info("English Text")
                .maoriInfo("Maori text")
                .image(getClass().getResource("/assets/Icon.png").toString())
                .build();
    }

    @Then(
            "the system saves the cultural content successfully with the default AraFinder logo path as the image")
    public void
            theSystemSavesTheCulturalContentSuccessfullyWithTheDefaultAraFinderLogoPathAsTheImage() {
        List<CulturalContent> culturalContent = culturalContentDao.getAll();
        String filePath = getClass().getResource("/assets/Icon.png").toString();
        assertEquals(filePath, culturalContent.getFirst().getImage());

        culturalContentDao.delete(culturalContent.getFirst());
    }

    @When("the user enters the English and Maori versions of the content with a image")
    public void theUserEntersTheEnglishAndMaoriVersionsOfTheContentWithAImage() {
        String userImage =
                "file:/C:/Programming%20Second%20Year/softwareeng_COURSE/AraFinderProject/build/classes/java/KaupapaImages/images.png";
        culturalContentBuilder
                .info("English Text")
                .maoriInfo("Maori text")
                .image(userImage)
                .build();
    }

    @Then("the system saves the cultural content successfully with the image")
    public void theSystemSavesTheCulturalContentSuccesfullyWithTheImage() {
        String userImage =
                "file:/C:/Programming%20Second%20Year/softwareeng_COURSE/AraFinderProject/build/classes/java/KaupapaImages/images.png";
        List<CulturalContent> culturalContent = culturalContentDao.getAll();

        assertEquals(userImage, culturalContent.getFirst().getImage());

        culturalContentDao.delete(culturalContent.getFirst());
    }

    @When("the user enter the English version, Maori version, an image and an URL")
    public void theUserEnterTheEnglishVersionMaoriVersionAnImageAndAnURL() {
        String userImage =
                "file:/C:/Programming%20Second%20Year/softwareeng_COURSE/AraFinderProject/build/classes/java/KaupapaImages/images.png";
        String userURL = "https://www.newzealand.com/nz/maori-culture/";
        culturalContentBuilder
                .info("English Text")
                .maoriInfo("Maori text")
                .image(userImage)
                .url(userURL)
                .build();
    }

    @Then(
            "the system saves the cultural content successfully with the english info, maori info, image and url")
    public void
            theSystemSavesTheCulturalContentSuccessfullyWithTheEnglishInfoMaoriInfoImageAndUrl() {
        String userImage =
                "file:/C:/Programming%20Second%20Year/softwareeng_COURSE/AraFinderProject/build/classes/java/KaupapaImages/images.png";
        String userURL = "https://www.newzealand.com/nz/maori-culture/";
        List<CulturalContent> culturalContent = culturalContentDao.getAll();

        assertEquals(userImage, culturalContent.getFirst().getImage());
        assertEquals(userURL, culturalContent.getFirst().getUrl());
        assertEquals("English Text", culturalContent.getFirst().getInfo());
        assertEquals("Maori text", culturalContent.getFirst().getMaoriInfo());
    }
}
// file:/C:/Programming%20Second%20Year/softwareeng_COURSE/AraFinderProject/build/classes/java/KaupapaImages/images.png
