package ui.utils;

import java.io.File;
import java.io.IOError;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FileHandler {

    private static final Logger logger = LogManager.getLogger(FileHandler.class);

    /**
     * Stores a file to a user specified directory relative to the jar file in builds/libs when the app is run as a
     * jar. Otherwise, stores it to the build/classes/java folder. The directory is created if it does not exist.
     *
     * @param file a file object to save
     * @return the new filepath of the stored file object
     * @throws URISyntaxException when converting a URL object to a URI object
     *
     * Code for retrieving jar file parent directory - <a href="https://stackoverflow.com/questions/320542/how-to-get-the-path-of-a-running-jar-file#comment12681848_6849255">...</a>
     */
    public String storeFile(File file, String dirName) throws URISyntaxException {
        // Get Jar file
        File jarFileDir =
                new File(
                                getClass()
                                        .getProtectionDomain()
                                        .getCodeSource()
                                        .getLocation()
                                        .toURI()
                                        .getPath())
                        .getParentFile();
        File directory = new File(jarFileDir.getAbsolutePath(), dirName);

        // Check if directory exists, if not then create it
        if (!directory.exists() || !directory.isDirectory()) {
            Path newDirPath = Paths.get(jarFileDir.getAbsolutePath(), dirName);
            try {
                Files.createDirectories(newDirPath);
            } catch (IOException e) {
                logger.error(e);
            }
        }

        // Copy the file to the new directory
        File targetFile = new File(directory, file.getName());
        try {
            Files.copy(
                    file.toPath(),
                    targetFile.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (java.io.IOException e) {
            logger.error(e);
        }

        String filePath = "";
        try {
            filePath = targetFile.toURI().toURL().toExternalForm();
        } catch (java.net.MalformedURLException e) {
            logger.error(e);
        }

        return filePath;
    }
}
