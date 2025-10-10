package ui;

import javafx.fxml.FXML;
import javafx.scene.text.Text;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.awt.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.stream.Collectors;

//TODO: make this close when the app closes, rather than keeping it running.
/** The controller for the 3rd party licenses popup screen */
public class LicensesController extends ScreenController {
    @FXML
    private Text licensesText;
    private static final Logger logger = LogManager.getLogger(LicensesController.class);

    private static final String[] licenses = {
            "Apache-2.0",
            "ControlsFx-BSD",
            "MPL-2.0",
            "Sql02-MIT",
            "ONNX-MIT",
    };

    private String getLicenseText(String license) {
        license = "/licenses/" + license;
        try (InputStream resource = getClass().getResourceAsStream(license)) {
            if (resource == null) {
                String error = "Could not find license file: " + license;
                logger.error(error);
                return error;
            }
            BufferedReader stringReader = new BufferedReader(new InputStreamReader(resource));
            return stringReader.lines().collect(Collectors.joining("\n"));
        } catch (IOException e) {
            String error = "Could not read license file: " + license + "\n" + e.getMessage();
            logger.error(error);
            logger.error(e);
            return error;
        }
    }

    @FXML
    private void initialize() {
        StringBuilder builder = new StringBuilder();
        for (String license : licenses) {
            builder.append(getLicenseText(license)).append("\n\n\n");
        }
        licensesText.setFont(javafx.scene.text.Font.font(Font.MONOSPACED));
        licensesText.setText(builder.toString());
    }

    @Override
    public String getFxmlFile() {
        return "/fxml/licensesPopup.fxml";
    }

    @Override
    public String getTitle() {
        return "3rd Party Licenses";
    }

    @Override
    public Screen getScreenId() {
        return Screen.LICENSES;
    }
}
