import data.SummarizationHelper;
import data.dao.*;
import data.model.WalkingRoute;
import data.repository.DatabaseManager;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import service.xlsximporter.XlsxImporter;
import service.xlsximporter.parsers.WalkingRouteRowParser;
import ui.NavigationManager;
import ui.WelcomeController;

public class App extends Application {

    private static final Logger logger = LogManager.getLogger(App.class);

    @Override
    public void start(Stage primaryStage) throws IOException {
        NavigationManager navigationManager = new NavigationManager(primaryStage);

        // Set the DAO
        // TODO: the dao will likely have some overhead when its being created so should be moved to
        // a run later.
        DatabaseManager database = new DatabaseManager();

        if (database.isTableEmpty("walking_routes")) addDefaultWalkingRoutes(database);
        if (database.isTableEmpty("cultural_content")) addDefaultCulturalContent(database);

        navigationManager.setCampsiteDao(new CampsiteDao(database));
        navigationManager.setHutDao(new HutDao(database));
        navigationManager.setWalkingRouteDao(new WalkingRouteDao(database));
        navigationManager.setTripDao(new TripDao(database));
        navigationManager.setCulturalContentDao(new CulturalContentDao(database));
        navigationManager.setSummarizationHelper(new SummarizationHelper(database));

        AnchorPane root = new AnchorPane();
        root.getChildren().addAll(navigationManager);

        Scene scene = new Scene(root);
        loadFonts();
        scene.getStylesheets()
                .add(
                        Objects.requireNonNull(getClass().getResource("/style/style.css"))
                                .toExternalForm());

        primaryStage.setScene(scene);
        primaryStage.setResizable(true);

        // set window size
        primaryStage.setWidth(1200.0);
        primaryStage.setHeight(800.0);

        // Sets the minimum size to 400 (content) + decoration
        primaryStage.setOnShown(
                e -> {
                    // Timeline is required for Linux to allow an adequate delay
                    Timeline timeline =
                            new Timeline(
                                    new KeyFrame(
                                            Duration.millis(150),
                                            event -> {
                                                double decorationWidth =
                                                        primaryStage.getWidth() - scene.getWidth();
                                                double decorationHeight =
                                                        primaryStage.getHeight()
                                                                - scene.getHeight();

                                                primaryStage.setMinWidth(600 + decorationWidth);
                                                primaryStage.setMinHeight(400 + decorationHeight);
                                            }));
                    timeline.play();
                });

        // Set icon of stage
        try {
            Image icon =
                    new Image(
                            Objects.requireNonNull(
                                    getClass().getResourceAsStream("/assets/Icon512x512.png")));
            primaryStage.getIcons().add(icon);
        } catch (Exception e) {
            logger.warn("Failed to load icon", e);
        }

        // Bind the size of the Containing screen controller to the width of the window
        // This allows resizing of elements
        navigationManager.prefWidthProperty().bind(root.widthProperty());
        navigationManager.prefHeightProperty().bind(root.heightProperty());

        navigationManager.setScreen(new WelcomeController());
    }

    private void loadFonts() {
        try {
            Font.loadFont(getClass().getResourceAsStream("/assets/fonts/DMSans-Regular.ttf"), 14);
            Font.loadFonts(getClass().getResourceAsStream("/assets/fonts/DMSans-Bold.ttf"), 14);
        } catch (Exception e) {
            logger.warn("Failed to load font", e);
        }
    }

    public static void main(String[] args) {
        launch();
    }

    private void addDefaultCulturalContent(DatabaseManager database) {
        CulturalContentDao dao = new CulturalContentDao(database);
        WalkingRouteDao wrDao = new WalkingRouteDao(database);
        WalkingRoute hookerValley = wrDao.getById(707147); // Hooker Valley Track
        dao.create()
                .point(hookerValley)
                .url(
                        "https://ngaitahu.iwi.nz/ngai-tahu/creation-stories/the-settlement/settlement-offer/cultural-redress/ownership-and-control/mana-recognition/#:~:text=T%C5%8Dpuni")
                .info(
                        """
                        Hooker Valley Track passes through the sacred Tōpuni area of the Hooker Valley, which has special significance and values to Ngāi Tahu iwi.
                        """)
                .maoriInfo(
                        """
                        Ka haere te ara o te riu o Hooker ki roto i te rohe topuni tapu o te riu o Hooker, he hiranga motuhake me ona uara ki nga iwi o Ngāi Tahu.
                        """)
                .build();
        WalkingRoute peakHill = wrDao.getById(706932); // Peak Hill Route
        dao.create()
                .point(peakHill)
                .image(getClass().getResource("/assets/view_of_lake_coleridge.jpg").toString())
                .info(
                        """
                        Whakamatau (Lake Coleridge) is referred to in the tradition of Ngā Puna Wai Karikari o Rakaihautu, which tells how the principal lakes of the south island were dug by the Waitaha ancestor Rakaihautu.
                        """)
                .maoriInfo(
                        """
                        Ko Whakamatau te korero i roto i nga korero tuku iho a Nga Puna Wai Karikari o Rakaihautu, e whakaatu ana i te keria o nga roto matua o te motu ki te tonga e te tipuna o Waitaha a Rakaihautu.
                        """)
                .url("https://www.lakecoleridge.co.nz/history.html")
                .build();
        WalkingRoute tongariro = wrDao.getById(707933); // Tongariro River Trail
        dao.create()
                .point(tongariro)
                .info(
                        """
                        Tongariro is the mountain
                        Taupo is the lake
                        Ngāti Tuwharetoa is the tribe
                        te Heuheu is the man / Chief
                        Source: Department of Conservation
                        """)
                .maoriInfo(
                        """
                        Ko Tongariro te maunga
                        Ko Taupo te moana
                        Ko Ngāti Tuwharetoa te iwi
                        Ko te Heuheu te tangata
                        Puna: Te Papa Atawhai
                        """)
                .url(
                        "https://www.doc.govt.nz/parks-and-recreation/places-to-go/central-north-island/places/tongariro-national-park/about-tongariro-national-park/history-and-culture/")
                .build();
    }

    private static void addDefaultWalkingRoutes(DatabaseManager database) {
        XlsxImporter<WalkingRoute> xlsxImporter = new XlsxImporter<>(new WalkingRouteRowParser());
        List<WalkingRoute> walkingRoutes =
                xlsxImporter.importFromStream(
                        App.class.getResourceAsStream("/data/walking_data_with_elevation.xlsx"));

        new WalkingRouteDao(database).createAll(walkingRoutes);
        logger.info("Loaded {} default routes", walkingRoutes.size());
    }
}
