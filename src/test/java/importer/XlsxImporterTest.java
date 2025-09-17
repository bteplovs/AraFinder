package importer;

import data.Hut;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import org.apache.logging.log4j.core.config.Configurator;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class XlsxImporterTest {

    @Mock
    private RowParser<Hut> mockHutParser;

    @Mock
    private Workbook mockWorkbook;

    @Mock
    private Sheet mockSheet;

    @Mock
    private Row mockHeaderRow, mockDataRow1, mockDataRow2;

    @Mock
    private Cell mockHeaderCell1, mockHeaderCell2;

    private XlsxImporter<Hut> xlsxImporter;

    private InputStream createEmptyWorkbookStream() {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return new ByteArrayInputStream(outputStream.toByteArray());
        } catch (Exception e) {
            fail("Failed to create workbook stream for testing");
            return null;
        }
    }

    private InputStream createWorkbookStream(String sheetname, List<String[]> data) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(sheetname);
            for (int i = 0; i < data.size(); i++) {
                Row row = sheet.createRow(i);
                String[] dataRow = data.get(i);
                for (int j = 0; j < dataRow.length; j++) {
                    Cell cell = row.createCell(j);
                    cell.setCellValue(dataRow[j]);
                }
            }
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return new ByteArrayInputStream(outputStream.toByteArray());
        }
    }



    @BeforeEach
    void setUp() {
        xlsxImporter = new XlsxImporter<>(mockHutParser);
    }

    @Test
    void importFromStreamWithMissingHeaderReturnsEmptyList() {
        // simulate sheet with no rows
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            workbook.createSheet("TestSheet"); //exists but no rows
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            InputStream stream = new ByteArrayInputStream(outputStream.toByteArray());

            List<Hut> result = xlsxImporter.importFromStream(stream);

            assertTrue(result.isEmpty());
        } catch (Exception e) {
            fail("Failed to create workbook stream for testing");
        }
    }

    @Test
    void importFromStreamEmptySheetReturnsEmptyList() throws IOException {
        List<String[]> data = List.of();
        InputStream stream = createWorkbookStream("Huts", data);

        List<Hut> result = xlsxImporter.importFromStream(stream);

        assertTrue(result.isEmpty());
    }

    @Test
    void importFromSteamInvalidStreamReturnsEmptyList() throws IOException {

        Logger xlsxImporterLogger = (Logger) LogManager.getLogger(XlsxImporter.class);
        Level originalLevel = xlsxImporterLogger.getLevel();
        Configurator.setLevel(XlsxImporter.class.getName(), Level.OFF);

        try {
            InputStream invalidStream = new ByteArrayInputStream("Not a file".getBytes());
            List<Hut> result = xlsxImporter.importFromStream(invalidStream);
            assertTrue(result.isEmpty());
        } finally {
            Configurator.setLevel(XlsxImporter.class.getName(), originalLevel);
        }
    }

    @Test
    void importStreamFromSuccessfulImportReturnsPopulatedList() throws IOException, RowParseException {

        List<String[]> data = List.of(
                new String[]{"Name", "Region"},
                new String[]{"Mueller Hut", "Canterbury"}, // been there
                new String[]{"Pioneer Hut", "West Coast"}
        );

        InputStream stream = createWorkbookStream("Huts", data);
        Hut mockHut1 = mock(Hut.class); // did I mention I've been here?
        Hut mockHut2 = mock(Hut.class);

        when(mockHut1.getName()).thenReturn("Mueller Hut");
        when(mockHut2.getName()).thenReturn("Pioneer Hut");

        when(mockHutParser.parse(any(Row.class), any(Map.class))).thenReturn(mockHut1).thenReturn(mockHut2);

        List<Hut> result = xlsxImporter.importFromStream(stream);

        assertEquals(2, result.size());
        assertEquals("Mueller Hut", result.get(0).getName());
        assertEquals("Pioneer Hut", result.get(1).getName());
        verify(mockHutParser, times(2)).parse(any(Row.class), any(Map.class));

    }

    @Test
    void importStreamFromRowsParserThrowsExceptionSkipsInvalidRow() throws IOException, RowParseException {

        List<String[]> data = List.of(
                new String[]{"Name", "Region"},
                new String[]{"I am cool"},
                new String[]{"Mueller Hut", "Canterbury"}, // been there
                new String[]{"Pioneer Hut", "West Coast"}
        );

        InputStream stream = createWorkbookStream("Huts", data);
        Hut mockHutValid = mock(Hut.class);
        when(mockHutValid.getName()).thenReturn("Mueller Hut");

        when(mockHutParser.parse(any(Row.class), any(Map.class))).thenThrow(new RowParseException("Missing Region"))
                .thenReturn(mockHutValid);

        List<Hut> result = xlsxImporter.importFromStream(stream);

        assertEquals(2, result.size());
        assertEquals("Mueller Hut", result.get(0).getName());
        verify(mockHutParser, times(3)).parse(any(Row.class), any(Map.class));
    }

    @Test
    void importStreamFromHasEmptyRowAndSkips() throws IOException, RowParseException {

        InputStream stream;

        try(XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("TestSheet");
            sheet.createRow(0).createCell(0).setCellValue("Name");
            sheet.createRow(1).createCell(0).setCellValue("Mueller Hut");
            // skip row 2
            sheet.createRow(3).createCell(0).setCellValue("Pioneer Hut");

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            stream = new ByteArrayInputStream(outputStream.toByteArray());
        }

        Hut mockHut1 = mock(Hut.class);
        Hut mockHut2 = mock(Hut.class);
        when(mockHutParser.parse(any(Row.class), any(Map.class))).thenReturn(mockHut1).thenReturn(mockHut2);

        List<Hut> result = xlsxImporter.importFromStream(stream);

        assertEquals(2, result.size());
        verify(mockHutParser, times(2)).parse(any(Row.class), any(Map.class));
    }


}
