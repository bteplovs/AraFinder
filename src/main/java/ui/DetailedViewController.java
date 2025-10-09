package ui;

import data.filter.Specifications;
import data.model.Campsite;
import data.model.CulturalContent;
import data.model.Hut;
import data.model.MapPoint;
import data.model.WalkingRoute;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.List;
import javafx.collections.ObservableList;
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
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import service.weather.DailyWeatherSummary;
import ui.components.CulturalCardController;
import ui.components.WeatherForecastController;

/** The controller for the detailed view page that shows detailed information (including cultural content) of a map point */
public class DetailedViewController extends ScreenController {

    private static final Logger logger = LogManager.getLogger(DetailedViewController.class);
    public Button createNewTripButton;

    MapPoint mapPoint;
    ObservableList<Node> children;

    private WeatherForecastController weatherForecastController;

    // action buttons
    @FXML private Button docPageButton;
    // Container Labels
    @FXML private VBox culturalContentContainer;
    @FXML private VBox actionsContainer;
    @FXML private VBox labelsVBox;
    // Name & description Labels
    @FXML private Label nameLabel;
    @FXML private Label descriptionLabel;
    // Route specific Labels
    @FXML private Label difficultyLabel;
    @FXML private Label completionTimeLabel;
    @FXML private Label lengthLabel;
    @FXML private Label routeTypeLabel;
    @FXML private Label regionLabel;
    // Campsite & Hut related labels
    @FXML private Label bookableLabel;
    @FXML private Label facilitiesLabel;
    @FXML private Label categoryLabel;
    @FXML private Label activitiesLabel;
    @FXML private Label accessibleVehiclesLabel;

    // Weather related
    @FXML private VBox weatherContainerVBox;

    public DetailedViewController(MapPoint mapPoint) {
        this.mapPoint = mapPoint;
    }

    @FXML
    public void initialize() {
        children = labelsVBox.getChildren();
        hideAllLabels();
        setLabels();
        alterButtons();
        addCulturalContentCards();
        integrateWeatherView();
        weatherForecastController.loadWeatherData(mapPoint.getLocation());

        if (!(mapPoint instanceof WalkingRoute)) {
            createNewTripButton.setDisable(true);
            createNewTripButton.setVisible(false);
        }
    }

    private void integrateWeatherView() {
        try {
            FXMLLoader loader =
                    new FXMLLoader(getClass().getResource("/fxml/weatherForecast.fxml"));
            Node weatherView = loader.load();
            weatherForecastController = loader.getController();

            weatherForecastController.setOnDayDoubleClicked(
                    day -> {
                        if (day != null && day.getIntervals() != null) {
                            // spotless:off
                            List<DailyWeatherSummary> allSummaries = weatherForecastController.getDailySummaries();
                            getNavigationManager().setScreen(new WeatherChartsController(day, allSummaries));
                            // spotless:on
                        } else {
                            logger.warn("No interval data to show for selected day");
                        }
                    });
            weatherContainerVBox.getChildren().add(weatherView);
        } catch (IOException e) {
            logger.error("Failed to display weather VBox", e);
        }
    }

    /**
     * Hides all labels of routes, campsites and huts initially
     */
    void hideAllLabels() {
        setLabelVisible(
                false,
                List.of(
                        difficultyLabel,
                        completionTimeLabel,
                        lengthLabel,
                        routeTypeLabel,
                        regionLabel,
                        bookableLabel,
                        facilitiesLabel,
                        categoryLabel,
                        activitiesLabel,
                        accessibleVehiclesLabel));
    }

    /**
     * Sets all the labels to either visibile or not visible
     *
     * @param visible - boolean on whether the labels should be visible or not
     * @param labels  - List of labels
     */
    void setLabelVisible(Boolean visible, List<Label> labels) {
        for (Label label : labels) {
            label.setVisible(visible);
            label.setManaged(visible);
        }
    }

    /**
     * Move the labels from bottom of the vbox to the top
     *
     * @param labels - list of labels
     */
    void moveLabelBottomToTop(List<Label> labels) {
        for (Label label : labels) {
            children.remove(label);
            children.addFirst(label);
        }
    }

    /**
     * Sets the walking route labels
     *
     * @param route is the WalkingRoute passed in as Map Point
     */
    void setWalkingRouteLabels(WalkingRoute route) {
        String formattedDifficulty =
                Character.toTitleCase(route.getDifficulty().toString().charAt(0))
                        + route.getDifficulty().toString().substring(1).toLowerCase();
        difficultyLabel.setText("Difficulty: " + formattedDifficulty);
        completionTimeLabel.setText(
                "Completion Time: " + route.getMinTime() + "-" + route.getMaxTime() + "mins");
        lengthLabel.setText("Length: " + route.getLength() + "m");
        routeTypeLabel.setText(
                "Route Type: "
                        + Character.toTitleCase(route.getRouteType().toString().charAt(0))
                        + route.getRouteType()
                                .toString()
                                .replace("_", " ")
                                .substring(1)
                                .toLowerCase());
        regionLabel.setText("Region: " + route.getRegion());
        setLabelVisible(
                true,
                List.of(
                        difficultyLabel,
                        completionTimeLabel,
                        lengthLabel,
                        routeTypeLabel,
                        regionLabel));
        moveLabelBottomToTop(
                List.of(routeTypeLabel, lengthLabel, difficultyLabel, completionTimeLabel));
    }

    /**
     * Sets Visibility, text, font & placement of campsite related variables
     *
     * @param campsite - campsite object
     */
    void setCampsiteLabels(Campsite campsite) {
        accessibleVehiclesLabel.setVisible(true);
        regionLabel.setText("Region: " + campsite.getRegion());
        if (campsite.isBookable()) {
            bookableLabel.setText("Bookable?: Yes");
        } else {
            bookableLabel.setText("Bookable?: No");
        }
        facilitiesLabel.setText("Facilities: " + String.join(", ", campsite.getFacilities()));
        categoryLabel.setText("Category: " + campsite.getCategory());
        activitiesLabel.setText("Activities: " + String.join(", ", campsite.getActivities()));
        accessibleVehiclesLabel.setText(
                "Accessible Vehicles: " + String.join(", ", campsite.getAccessibleVehicles()));
        setLabelVisible(
                true,
                List.of(
                        regionLabel,
                        bookableLabel,
                        facilitiesLabel,
                        categoryLabel,
                        activitiesLabel,
                        accessibleVehiclesLabel));
        moveLabelBottomToTop(
                List.of(
                        accessibleVehiclesLabel,
                        activitiesLabel,
                        categoryLabel,
                        facilitiesLabel,
                        bookableLabel,
                        regionLabel));
    }

    /**
     * Sets Visibility, text, font & placement of campsite related variables
     *
     * @param hut - hut object to be passed through
     */
    void setHutLabels(Hut hut) {
        regionLabel.setVisible(true);
        regionLabel.setText("Region: " + hut.getRegion());
        bookableLabel.setVisible(true);
        if (hut.isBookable()) {
            bookableLabel.setText("Bookable?: Yes");
        } else {
            bookableLabel.setText("Bookable?: No");
        }
        facilitiesLabel.setVisible(true);
        facilitiesLabel.setText("Facilities: " + String.join(", ", hut.getFacilities()));
        setLabelVisible(true, List.of(regionLabel, bookableLabel, facilitiesLabel));
        moveLabelBottomToTop(List.of(facilitiesLabel, bookableLabel, regionLabel));
    }

    /**
     * Set the text of all the labels based on the route passed in the constructor
     */
    void setLabels() {
        nameLabel.setText(mapPoint.getName());
        descriptionLabel.setText(mapPoint.getDescription());

        if (mapPoint instanceof WalkingRoute route) {
            setWalkingRouteLabels(route);
        } else if (mapPoint instanceof Campsite campsite) {
            setCampsiteLabels(campsite);
        } else if (mapPoint instanceof Hut hut) {
            setHutLabels(hut);
        }
    }

    /**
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
        } catch (java.net.MalformedURLException
                | java.net.URISyntaxException
                | java.lang.IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * if no url is passed in (null value), then disable the go to the Doc Page button
     */
    void alterButtons() {
        if (mapPoint.getWebpage() != null && validateURL(mapPoint.getWebpage())) {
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
    public void addCulturalContentCards() {
        culturalContentContainer.getChildren().clear();
        List<CulturalContent> culturalContents =
                getNavigationManager()
                        .getCulturalContentDao()
                        .get(Specifications.culturalContentOf(this.mapPoint));

        if (!culturalContents.isEmpty()) {
            for (CulturalContent culturalContent : culturalContents) {
                try {
                    FXMLLoader fxmlLoader =
                            new FXMLLoader(
                                    getClass().getResource("/fxml/culturalContentCards.fxml"));
                    GridPane culturalCard = fxmlLoader.load();
                    CulturalCardController controller = fxmlLoader.getController();
                    controller.setCardVariables(
                            culturalContent,
                            this,
                            getNavigationManager().getCulturalContentDao(),
                            mapPoint);
                    controller.setSceneDetails();
                    culturalContentContainer.getChildren().add(culturalCard);
                } catch (IOException e) {
                    logger.error(e);
                }
            }
        } else {
            Label noContentLabel = new Label("No cultural content found");
            noContentLabel.setAlignment(Pos.CENTER);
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
    public void setupAddCulturalContentScene(
            AddCulturalContentController controller, Boolean editMode, CulturalContent content)
            throws IOException {
        FXMLLoader fxmlLoader =
                new FXMLLoader(getClass().getResource("/fxml/addCulturalContent.fxml"));
        fxmlLoader.setController(controller);
        controller.setDetailedViewController(this);
        Parent root = fxmlLoader.load();
        Scene scene = new Scene(root);
        Stage stage = new Stage();
        stage.setTitle("Add Cultural Content");
        stage.setScene(scene);

        if (editMode && content != null) {
            controller.configureEditMode(content);
        }

        stage.show();
    }

    /**
     * Takes the users to URL specified for the DOC Page. Does this by getting the system name and checking if it's
     * a Mac, Windows or Linux machine. Based on this, it either simply called an Runtime.exec method to open the file.
     * For linux, it does more data validating and has a list of browsers. This is inspired from stack overflow
     * <a href="https://stackoverflow.com/questions/5226212/how-to-open-url-in-default-webbrowser-using-java">...</a>
     *
     * @throws IOException if opening the url fails
     */
    @FXML
    void goDocPage() throws IOException {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            Runtime rt = Runtime.getRuntime();
            rt.exec("rundll32 url.dll,FileProtocolHandler " + mapPoint.getWebpage());

        } else if (os.contains("mac")) {
            Runtime rt = Runtime.getRuntime();
            rt.exec("open " + mapPoint.getWebpage());
        } else if (os.contains("nux") || os.contains("lin")) {
            Runtime rt = Runtime.getRuntime();
            String[] browsers = {
                "google-chrome",
                "firefox",
                "mozilla",
                "epiphany",
                "konqueror",
                "netscape",
                "opera",
                "links",
                "lynx"
            };
            StringBuilder cmd = new StringBuilder();
            for (int i = 0; i < browsers.length; i++)
                if (i == 0)
                    cmd.append(String.format("%s \"%s\"", browsers[i], mapPoint.getWebpage()));
                else cmd.append(String.format(" || %s \"%s\"", browsers[i], mapPoint.getWebpage()));
            // If the first didn't work, try the next browser and so on
            rt.exec(new String[] {"sh", "-c", cmd.toString()});
        } else {
            throw new IllegalStateException("Unknown subclass of MapRoute: " + mapPoint.getClass());
        }
    }

    /**
     * Handles when add cultural content button is pressed, call the method to start the window for it.
     *
     * @throws IOException if there is an error during instantiation of the AddCulturalContentController
     */
    @FXML
    void handleAddCulturalContent() throws IOException {
        AddCulturalContentController controller =
                new AddCulturalContentController(
                        mapPoint, getNavigationManager().getCulturalContentDao());
        setupAddCulturalContentScene(controller, false, null);
    }

    @FXML
    void handleCreateNewTrip()
            throws IOException { // this cast is safe as the button that calls this is disabled
        // when this is not a walking route page
        getNavigationManager().setScreen(new TripPlannerController((WalkingRoute) this.mapPoint));
    }

    /**
     * Converts a time given in total minutes into a human-readable string.
     * For example:<br>
     * - 135 minutes → "2h 15m" <br>
     * - 120 minutes → "2h"<br>
     * - 45 minutes → "45m"<br>
     *
     * @param totalMinutes the total number of minutes to format; must be non-negative
     * @return a string representing the duration in hours and minutes
     */
    public static String formatMinutes(int totalMinutes) {
        int hours = totalMinutes / 60;
        int minutes = totalMinutes % 60;

        if (hours > 0 && minutes > 0) {
            return hours + "h " + minutes + "m";
        } else if (hours > 0) {
            return hours + "h";
        } else {
            return minutes + "m";
        }
    }

    @FXML
    void goBackAction() {
        getNavigationManager().navigateToPreviousScreen();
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
