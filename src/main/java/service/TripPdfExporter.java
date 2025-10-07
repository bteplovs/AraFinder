package service;

import data.model.Trip;
import data.model.WalkingRoute;
import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openpdf.text.*;
import org.openpdf.text.pdf.PdfWriter;

public class TripPdfExporter {

    private static final Logger logger = LogManager.getLogger(TripPdfExporter.class);

    private final Trip trip;

    private static final Font FONT_TITLE = new Font(Font.HELVETICA, 18, Font.BOLD);
    private static final Font FONT_HEADER = new Font(Font.HELVETICA, 14, Font.BOLD);
    private static final Font FONT_BODY = new Font(Font.HELVETICA, 12);

    private static final float LEADING_PARAGRAPH = 14f;
    private static final int ALIGN_LEFT = Element.ALIGN_LEFT;
    private static final int ALIGN_RIGHT = Element.ALIGN_RIGHT;

    public TripPdfExporter(Trip trip) {
        this.trip = trip;
    }

    /**
     * Takes a user selected output path then builds and saves a pdf from the selected trip
     * opening the pdf in the users default pdf viewer once successful
     *
     * @param outputPath User selected output path
     */
    public void savePDF(String outputPath) {

        if (outputPath == null) {
            return; // user cancelled save
        }

        Document document = new Document();
        try {
            PdfWriter.getInstance(document, new FileOutputStream(outputPath));
            document.open();

            // Get image
            URL imageUrl = getClass().getResource("/assets/Icon512x512.png");
            Image img = Image.getInstance(imageUrl);
            img.scaleToFit(75, 75);
            img.setAlignment(ALIGN_RIGHT);
            document.add(img);

            // Get trip name
            Paragraph header = new Paragraph(trip.getTripName(), FONT_TITLE);
            header.setAlignment(ALIGN_LEFT);
            document.add(header);
            document.add(Chunk.NEWLINE);

            // get mappoint name and description
            Paragraph mapPointName = new Paragraph(trip.getDestination().getName(), FONT_HEADER);
            document.add(mapPointName);

            if (trip.getDestination().getDescription() != null) {
                Paragraph mapPointDescription =
                        new Paragraph(trip.getDestination().getDescription(), FONT_BODY);
                mapPointDescription.setAlignment(ALIGN_LEFT);
                mapPointDescription.setLeading(LEADING_PARAGRAPH);
                document.add(mapPointDescription);
                document.add(Chunk.NEWLINE);
            }

            // If trip is a walking route then draw difficulty, completion time, and distance
            if (trip.getDestination() instanceof WalkingRoute walkingRoute) {
                Paragraph mapPointDifficulty =
                        new Paragraph(
                                "Difficulty: " + String.valueOf(walkingRoute.getDifficulty()),
                                FONT_BODY);
                mapPointDifficulty.setAlignment(ALIGN_LEFT);
                mapPointDifficulty.setLeading(LEADING_PARAGRAPH);
                document.add(mapPointDifficulty);
                document.add(Chunk.NEWLINE);

                Paragraph mapPointCompletionTime =
                        new Paragraph(
                                "Completion Time: "
                                        + walkingRoute.getMinTime()
                                        + "–"
                                        + walkingRoute.getMaxTime()
                                        + "min",
                                FONT_BODY);
                mapPointCompletionTime.setAlignment(ALIGN_LEFT);
                mapPointCompletionTime.setLeading(LEADING_PARAGRAPH);
                document.add(mapPointCompletionTime);
                document.add(Chunk.NEWLINE);

                Paragraph mapPointLength =
                        new Paragraph(
                                "Distance: " + String.valueOf(walkingRoute.getLength()) + " meters",
                                FONT_BODY);
                mapPointLength.setAlignment(ALIGN_LEFT);
                mapPointLength.setLeading(LEADING_PARAGRAPH);
                document.add(mapPointLength);
                document.add(Chunk.NEWLINE);
            }

            // Get notes if they have been written/exist
            if (trip.getNotes() != null && !trip.getNotes().isEmpty()) {
                Paragraph notesTitle = new Paragraph("Notes:", FONT_HEADER);
                document.add(notesTitle);

                Paragraph notes = new Paragraph(trip.getNotes(), FONT_BODY);
                notes.setAlignment(Element.ALIGN_LEFT);
                notes.setLeading(LEADING_PARAGRAPH);
                document.add(notes);
                document.add(Chunk.NEWLINE);
            }

            // draw gear list if it exists/is not empty
            if (trip.getGear() != null && !trip.getGear().isEmpty()) {
                Paragraph gearTitle = new Paragraph("Gear List:", FONT_HEADER);
                document.add(gearTitle);

                for (Map.Entry<String, Boolean> entry : trip.getGear().entrySet()) {
                    if (entry.getValue()) {
                        String checkbox = "□ ";
                        ListItem item = new ListItem(checkbox + entry.getKey(), FONT_BODY);
                        document.add(item);
                    }
                }
            }
        } catch (Exception e) {
            logger.error(e);
        } finally {
            document.close();
        }
        // Causes Deadlock on linux. Fix coming in next release.
        // openPDF(outputPath);
    }

    private void openPDF(String path) {
        try {
            File file = new File(path);
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            }
        } catch (IOException e) {
            logger.error(e);
        }
    }
}
