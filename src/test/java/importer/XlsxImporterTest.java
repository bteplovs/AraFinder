package importer;

import data.Hut;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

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
            fail("Failed to create workbok stream for testing");
            return null;
        }
    }

    @BeforeEach
    void setUp() {
        xlsxImporter = new XlsxImporter<>(mockHutParser);
    }

    @Test
    void importFromStreamWithMissingHeaderReturnsEmptyList()  {
        // simulate sheet with no rows
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            workbook.createSheet("TestSheet"); //exists but no rows
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            InputStream stream = new ByteArrayInputStream(outputStream.toByteArray());

            List<Hut> result = xlsxImporter.importFromStream(stream);

            assertTrue(result.isEmpty());
        } catch (Exception e) {
            fail("Failed to create workbok stream for testing");
        }
    }
}
