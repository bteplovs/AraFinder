package ui.utils;

import data.Trip;
import data.WalkingRoute;
import org.openpdf.text.*;
import org.openpdf.text.pdf.PdfWriter;

import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Map;

public class TripPDFBuilder {

    private final Trip trip;
    private final String outputPath;

    public TripPDFBuilder(Trip trip) {
        this.trip = trip;
        this.outputPath = getDesktopPath(trip.getTripName() + ".pdf");
    }

    /**
     * Gets the users desktop pathway
     *
     * @param fileName The filename which the pdf will be saved as
     * @return returns a full path to the users desktop including the pdf to be saved
     */
    private String getDesktopPath(String fileName) {
        String userHome = System.getProperty("user.home");
        return userHome + File.separator + "Desktop" + File.separator + fileName;
    }

    /**
     * Builds a trip PDF using the attributes of the trip passed in
     *
     */
    public void buildPDF() {
        Document document = new Document();
        try {
            PdfWriter.getInstance(document, new FileOutputStream(outputPath));
            document.open();

            // Get image
            java.net.URL imageUrl = getClass().getResource("/assets/Icon.png");
            Image img = Image.getInstance(imageUrl);
            img.scaleToFit(75, 75);
            img.setAlignment(Element.ALIGN_RIGHT);
            document.add(img);

            // Get trip name
            Font tripName = new Font(Font.HELVETICA, 18, Font.BOLD);
            Paragraph header = new Paragraph(trip.getTripName(), tripName);
            header.setAlignment(Element.ALIGN_LEFT);
            document.add(header);
            document.add(Chunk.NEWLINE);

            // get mappoint name and description
            Font mapPointFont = new Font(Font.HELVETICA, 12);
            Paragraph mapPointName = new Paragraph(trip.getDestination().getName(), new Font(Font.HELVETICA, 14, Font.BOLD));
            document.add(mapPointName);

            if (trip.getDestination().getDescription() != null) {
                Paragraph mapPointDescription = new Paragraph(trip.getDestination().getDescription(), mapPointFont);
                mapPointDescription.setAlignment(Element.ALIGN_LEFT);
                mapPointDescription.setLeading(14);
                document.add(mapPointDescription);
                document.add(Chunk.NEWLINE);
            }

            // If trip is a walking route then draw difficulty, completion time, and distance
            if (trip.getDestination() instanceof WalkingRoute)
            {

                Paragraph mapPointDifficulty = new Paragraph("Difficulty: " + String.valueOf(((WalkingRoute) trip.getDestination()).getDifficulty()), mapPointFont);
                mapPointDifficulty.setAlignment(Element.ALIGN_LEFT);
                mapPointDifficulty.setLeading(14);
                document.add(mapPointDifficulty);
                document.add(Chunk.NEWLINE);

                Paragraph mapPointCompletionTime = new Paragraph("Completion Time: " + String.valueOf(((WalkingRoute) trip.getDestination()).getCompletionTime()) + " hours", mapPointFont);
                mapPointCompletionTime.setAlignment(Element.ALIGN_LEFT);
                mapPointCompletionTime.setLeading(14);
                document.add(mapPointCompletionTime);
                document.add(Chunk.NEWLINE);

                Paragraph mapPointLength= new Paragraph("Distance: " + String.valueOf(((WalkingRoute) trip.getDestination()).getLength()) + " meters", mapPointFont);
                mapPointLength.setAlignment(Element.ALIGN_LEFT);
                mapPointLength.setLeading(14);
                document.add(mapPointLength);
                document.add(Chunk.NEWLINE);
            }

            // Get notes if they have been written/exist
            if (trip.getNotes() != null && !trip.getNotes().isEmpty()) {
                Font notesFont = new Font(Font.HELVETICA, 12);
                Paragraph notesTitle = new Paragraph("Notes:", new Font(Font.HELVETICA, 14, Font.BOLD));
                document.add(notesTitle);

                Paragraph notes = new Paragraph(trip.getNotes(), notesFont);
                notes.setAlignment(Element.ALIGN_LEFT);
                notes.setLeading(14);
                document.add(notes);
                document.add(Chunk.NEWLINE);
            }

            // get gear list if it exists
            if (trip.getGear() != null && !trip.getGear().isEmpty()) {
                Paragraph gearTitle = new Paragraph("Gear List:", new Font(Font.HELVETICA, 14, Font.BOLD));
                document.add(gearTitle);

                for (Map.Entry<String, Boolean> entry : trip.getGear().entrySet()) {
                    if (entry.getValue()) {
                        String checkbox = "□ ";
                        ListItem item = new ListItem(checkbox + entry.getKey());
                        document.add(item);
                    }
                }
            }

            document.close();
            openPDF();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Opens pdf on users device using the output path
     *
     */
    private void openPDF() {
        try {
            File file = new File(outputPath);
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            }
        } catch (IOException e) {
            System.err.println("Cannot open PDF: " + e.getMessage());
        }
    }
}
