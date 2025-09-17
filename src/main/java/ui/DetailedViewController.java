package ui;


import data.*;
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


    MapPoint mapPoint;
    Font ptUIRootFont;
    ObservableList<Node> children;

    @FXML private Label nameLabel;
    @FXML private Label descriptionLabel;
    @FXML private Label difficultyLabel;
    @FXML private Label completionTimeLabel;
    @FXML private Button addCulturalContButton;
    @FXML private Button docPageButton;
    @FXML private Button createNewTripButton;
    @FXML private VBox culturalContentContainer;
    @FXML private VBox actionsContainer;
    @FXML private VBox labelsVBox;
    // Campsite & Hut labels
    @FXML private Label placeLabel;
    @FXML private Label regionLabel;
    @FXML private Label bookableLabel;
    @FXML private Label facilitiesLabel;
    @FXML private Label categoryLabel;
    @FXML private Label activitiesLabel;
    @FXML private Label accessibleVehiclesLabel;


    public DetailedViewController(MapPoint mapPoint) {
        this.mapPoint = mapPoint;
    }

    @FXML
    public void initialize() {
        children = labelsVBox.getChildren();
        hideAllLabels();
        setStylings();
        setLabels();
        alterButtons();
        AddCulturalContentCards();
    }

    /**
     * Hides all labels of routes, campsites and huts
     */
    void hideAllLabels() {
        difficultyLabel.setVisible(false);
        completionTimeLabel.setVisible(false);
        placeLabel.setVisible(false);
        regionLabel.setVisible(false);
        bookableLabel.setVisible(false);
        facilitiesLabel.setVisible(false);
        categoryLabel.setVisible(false);
        activitiesLabel.setVisible(false);
        accessibleVehiclesLabel.setVisible(false);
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
            e.printStackTrace();
        }
        descriptionLabel.setFont(ptUIRootFont);
        addCulturalContButton.setFont(ptUIRootFont);
        docPageButton.setFont(ptUIRootFont);
        createNewTripButton.setFont(ptUIRootFont);
    }

    /**
     * Sets the walking route labels
     *
     * @param route is the WalkingRoute passed in as Map Point
     */
    void setWalkingRouteLabels(WalkingRoute route) {
        String formattedDifficulty = Character.toTitleCase(route.getDifficulty().toString().charAt(0))
                + route.getDifficulty().toString().substring(1).toLowerCase();
        difficultyLabel.setText("Difficulty: " + formattedDifficulty);
        completionTimeLabel.setText("Completion Time: " + route.getCompletionTime() + "hrs");
        difficultyLabel.setFont(ptUIRootFont);
        completionTimeLabel.setFont(ptUIRootFont);
        difficultyLabel.setVisible(true);
        completionTimeLabel.setVisible(true);
        children.remove(difficultyLabel);
        children.addFirst(difficultyLabel);
        children.remove(completionTimeLabel);
        children.addFirst(completionTimeLabel);

    }


    void setCampsiteLabels(Campsite campsite) {
        placeLabel.setVisible(true);
        regionLabel.setVisible(true);
        bookableLabel.setVisible(true);
        facilitiesLabel.setVisible(true);
        categoryLabel.setVisible(true);
        activitiesLabel.setVisible(true);
        accessibleVehiclesLabel.setVisible(true);
        placeLabel.setText("Place: " + campsite.getPlace());
        regionLabel.setText("Region: " + campsite.getRegion());
        if (campsite.isBookable()) {
            bookableLabel.setText("Bookable?: Yes");
        } else {
            bookableLabel.setText("Bookable?: No");
        }
        facilitiesLabel.setText("Facilities: " + String.join(", ", campsite.getFacilities()));
        categoryLabel.setText("Category: " + campsite.getCategory());
        activitiesLabel.setText("Activities: " + String.join(", ", campsite.getActivities()));
        accessibleVehiclesLabel.setText("Accessible Vehicles: " + String.join(", ", campsite.getAccessibleVehicles()));
        placeLabel.setFont(ptUIRootFont);
        regionLabel.setFont(ptUIRootFont);
        bookableLabel.setFont(ptUIRootFont);
        facilitiesLabel.setFont(ptUIRootFont);
        categoryLabel.setFont(ptUIRootFont);
        activitiesLabel.setFont(ptUIRootFont);
        accessibleVehiclesLabel.setFont(ptUIRootFont);
        children.remove(difficultyLabel);
        children.remove(completionTimeLabel);
        children.add(difficultyLabel);
        children.add(completionTimeLabel);

    }

    void setHutLabels(Hut hut) {
        placeLabel.setVisible(true);
        placeLabel.setText("Place: " + hut.getPlace());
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
        placeLabel.setFont(ptUIRootFont);
        regionLabel.setFont(ptUIRootFont);
        bookableLabel.setFont(ptUIRootFont);
        facilitiesLabel.setFont(ptUIRootFont);
        children.remove(difficultyLabel);
        children.remove(completionTimeLabel);
        children.add(difficultyLabel);
        children.add(completionTimeLabel);
    }

    /**
     * Set the text of all the labels based on the route passed in the constructor
     */
    void setLabels() {
        nameLabel.setText(mapPoint.getName());
        descriptionLabel.setText(mapPoint.getDescription());

        if (mapPoint instanceof WalkingRoute) {
            WalkingRoute route = (WalkingRoute) mapPoint;
            setWalkingRouteLabels(route);
        } else if (mapPoint instanceof Campsite) {
            Campsite campsite = (Campsite) mapPoint;
            setCampsiteLabels(campsite);
        } else if (mapPoint instanceof Hut) {
            Hut hut = (Hut) mapPoint;
            setHutLabels(hut);
        }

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
    void AddCulturalContentCards() {
        culturalContentContainer.getChildren().clear();
        List<CulturalContent> culturalContents;
        if (mapPoint instanceof WalkingRoute) {
            culturalContents = getDao().getCulturalContent((MapRoute)this.mapPoint);
        } else {
            culturalContents = getDao().getCulturalContent(mapPoint);
        }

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
            rt.exec("rundll32 url.dll,FileProtocolHandler " + mapPoint.getWebpage());

        } else if (os.contains("mac")) {
            Runtime rt = Runtime.getRuntime();
            rt.exec("open " + mapPoint.getWebpage());
        } else if (os.contains("nux") || os.contains("lin")) {
            Runtime rt = Runtime.getRuntime();
            String[] browsers = { "google-chrome", "firefox", "mozilla", "epiphany", "konqueror",
                    "netscape", "opera", "links", "lynx" };
            StringBuffer cmd = new StringBuffer();
            for (int i = 0; i < browsers.length; i++)
                if(i == 0)
                    cmd.append(String.format(    "%s \"%s\"", browsers[i], mapPoint.getWebpage()));
                else
                    cmd.append(String.format(" || %s \"%s\"", browsers[i], mapPoint.getWebpage()));
            // If the first didn't work, try the next browser and so on
            rt.exec(new String[] { "sh", "-c", cmd.toString() });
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
        AddCulturalContentController controller = new AddCulturalContentController(mapPoint, getDao());
        setupAddCulturalContentScene(controller);
    }

    @FXML
    void handleCreateNewTrip() throws IOException {
        getNavigationManager().setScreen(new TripPlannerController(this.mapPoint));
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

