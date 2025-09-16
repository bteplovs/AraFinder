package ui;


import data.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.util.InputMismatchException;
import java.util.List;


public class DetailedViewController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(DetailedViewController.class);


    WalkingRoute route;
    CulturalContent culturalContent;
    Font ptUIRootFont;

    @FXML private VBox weatherContainer;
    @FXML private Label nameLabel;
    @FXML private Label descriptionLabel;
    @FXML private Label difficultyLabel;
    @FXML private Label completionTime;
    @FXML private Button addCulturalContButton;
    @FXML private Button docPageButton;
    @FXML private Button createNewTripButton;
    @FXML private VBox culturalContentContainer;
    @FXML private VBox actionsContainer;


    public DetailedViewController(WalkingRoute route) {
        this.route = route;
    }

    @FXML
    public void initialize() {
        setLabels();
        setStylings();
        alterButtons();
        AddCulturalContentCards();
        loadWeatherForecast();
    }

    private void loadWeatherForecast() {
        Point startPoint = route.getLocation();

        if (startPoint == null) {
            logger.warn("startPoint is null, can't load weather");
            return;
        }

        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/weatherForecast.fxml"));
            Node weatherNode = fxmlLoader.load();
            WeatherForecastController controller = fxmlLoader.getController();

            weatherContainer.getChildren().add(weatherNode);
            controller.loadWeatherData(startPoint);
        } catch (IOException e) {
            logger.warn("Failed to load weatherForecast fxml file", e);
        }
    }

    /**
     * Sets the details of the border and background to certain colors and radius. Sets font of all labels to 'ptRootUIFont'
     */
    void setStylings() {
        actionsContainer.setStyle("-fx-border-color: black; " +
                "-fx-border-width: 1; " +
                "-fx-border-style: solid; " +
                "-fx-border-radius: 5; " +
                "-fx-border-insets: 5;" +
                "-fx-background-color: #d7d9d8;" +
                "-fx-background-radius: 10;");
        try {
            InputStream fontStream = getClass().getResourceAsStream("/fonts/pt-root-ui.light.ttf");
            this.ptUIRootFont = Font.loadFont(fontStream, 14);
        } catch ( InputMismatchException e ) {
            logger.warn("Failed to load pt font stream", e);
        }
        descriptionLabel.setFont(ptUIRootFont);
        difficultyLabel.setFont(ptUIRootFont);
        completionTime.setFont(ptUIRootFont);
        addCulturalContButton.setFont(ptUIRootFont);
        docPageButton.setFont(ptUIRootFont);
        createNewTripButton.setFont(ptUIRootFont);
    }

    /**
     * Set the text of all the labels based on the route passed in the constructor
     */
    void setLabels() {
        nameLabel.setText(route.getName());
        descriptionLabel.setText(route.getDescription());
        String formattedDifficulty = Character.toTitleCase(route.getDifficulty().toString().charAt(0))
                + route.getDifficulty().toString().substring(1).toLowerCase();
        difficultyLabel.setText("Difficulty: " + formattedDifficulty);
        completionTime.setText("Completion Time: " + route.getCompletionTime() + "hrs");
    }

    /**
     *
     * Checks if the url is valid or random strings of characters
     *
     * @param url is an url to website/video
     * @return a boolean value of true if the url is valid, false otherwise.
     */
    Boolean validateURL(String url) {
        try {
            URI uri = new URI(url);
            URL contenturl = uri.toURL();
            return true;
        } catch (java.net.MalformedURLException | java.net.URISyntaxException | java.lang.IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * if no url is passed in (null value), then disable the go to Doc Page button
     */
    void alterButtons() {
        if (route.getWebpage() != null && validateURL(route.getWebpage())) {
            docPageButton.setVisible(true);
            docPageButton.setDisable(false);
        } else {
            docPageButton.setVisible(false);
            docPageButton.setDisable(true);
        }
    }

    /**
     * Gets the list of cultural content for the corresponding route from the simpleDao class. If not null, it loops
     * through each Culture Content object and creates a new card which is placed in a Vbox in the more details screen.
     */
    void AddCulturalContentCards() {
        culturalContentContainer.getChildren().clear();
        List<CulturalContent> culturalContents = getDao().getCulturalContent(route);
        if (culturalContents != null) {
            for (CulturalContent culturalContent : culturalContents) {
                System.out.println(culturalContent);
                try {
                    FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/culturalContentCards.fxml"));
                    GridPane culturalCard = (GridPane) fxmlLoader.load();
                    CulturalCardController controller = fxmlLoader.getController();
                    controller.setCulturalContent(culturalContent);
                    controller.setSceneDetails();
                    culturalContentContainer.getChildren().add(culturalCard);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } else {
            Label noContentLabel = new Label("No cultural content found");
            noContentLabel.setAlignment(Pos.CENTER);
            noContentLabel.setFont(ptUIRootFont);
            noContentLabel.setPrefSize(300, 40);
            culturalContentContainer.getChildren().add(noContentLabel);
        }

    }

    /**
     * This method is called when the user want to add cultural content. Creates a new window for adding cultural content
     *
     * @param controller is a new instance of the AddCulturalContentController with appropriate parameters passed in.
     * @throws IOException when the fxml is corrupted or the FXML
     */
    void setupAddCulturalContentScene(AddCulturalContentController controller) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/addCulturalContent.fxml"));
        fxmlLoader.setController(controller);
        controller.setDetailedViewController(this);
        Parent root = fxmlLoader.load();
        Scene scene = new Scene(root);
        Stage stage = new Stage();
        stage.setTitle("Add Cultural Content");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Takes the users to URL specified for the DOC Page. Does this by getting the system name and checking if it's
     * a Mac, Windows or Linux machine. Based on this, it either simply called an Runtime.exec method to open the file.
     * For linux, it does more data validating and has a list of browsers. This is inspired from stack overflow
     * <a href="https://stackoverflow.com/questions/5226212/how-to-open-url-in-default-webbrowser-using-java">...</a>
     *
     * @throws IOException
     */
    @FXML
    void goDocPage() throws IOException {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            Runtime rt = Runtime.getRuntime();
            rt.exec("rundll32 url.dll,FileProtocolHandler " + route.getWebpage());

        } else if (os.contains("mac")) {
            Runtime rt = Runtime.getRuntime();
            rt.exec("open " + route.getWebpage());
        } else if (os.contains("nux") || os.contains("lin")) {
            Runtime rt = Runtime.getRuntime();
            String[] browsers = { "google-chrome", "firefox", "mozilla", "epiphany", "konqueror",
                    "netscape", "opera", "links", "lynx" };
            StringBuffer cmd = new StringBuffer();
            for (int i = 0; i < browsers.length; i++)
                if(i == 0)
                    cmd.append(String.format(    "%s \"%s\"", browsers[i], route.getWebpage()));
                else
                    cmd.append(String.format(" || %s \"%s\"", browsers[i], route.getWebpage()));
            // If the first didn't work, try the next browser and so on
            rt.exec(new String[] { "sh", "-c", cmd.toString() });
        }
    }

    /**
     * Handles when add cultural content button is pressed, call the method to start the window for it.
     *
     * @throws IOException if there is an error during instantiation of the AddCulturalContentController
     */
    @FXML
    void handleAddCulturalContent() throws IOException {
        AddCulturalContentController controller = new AddCulturalContentController(route, getDao());
        setupAddCulturalContentScene(controller);
    }

    @FXML
    void handleCreateNewTrip() throws IOException {
        getNavigationManager().setScreen(new TripPlannerController());
    }


    @Override
    public String getFxmlFile() {
        return "/fxml/moreDetails.fxml";
    }

    @Override
    public String getTitle() {
        return "Detailed View";
    }

    @Override
    public Screen getScreenId() {
        return Screen.DETAILED;
    }
}

