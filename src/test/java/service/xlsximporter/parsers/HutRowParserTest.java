package service.xlsximporter.parsers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import data.model.Hut;
import java.util.HashMap;
import java.util.Map;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import service.xlsximporter.RowParseException;

@DisplayName("Tests for hut row parser")
@ExtendWith(MockitoExtension.class)
class HutRowParserTest {

    @Mock private Row mockRow;

    private HutRowParser parser;
    private Map<String, Integer> headerMap;

    @BeforeEach
    void setUp() {

        parser = new HutRowParser();

        headerMap = new HashMap<>();
        headerMap.put("name", 0);
        headerMap.put("description", 1);
        headerMap.put("region", 2);
        headerMap.put("bookable", 3);
        headerMap.put("facilities", 4);
        headerMap.put("lat", 5);
        headerMap.put("long", 6);
        headerMap.put("elevation_m", 7);
    }

    // Helper for simulateing a cell in mock row
    private void mockCellWithValue(int index, Object value) {
        Cell mockCell = Mockito.mock(Cell.class);
        when(mockRow.getCell(index)).thenReturn(mockCell);

        if (value instanceof String) {
            when(mockCell.getStringCellValue()).thenReturn((String) value);
            when(mockCell.getCellType()).thenReturn(CellType.STRING);
        } else if (value instanceof Double) {
            when(mockCell.getNumericCellValue()).thenReturn((Double) value);
            when(mockCell.getCellType()).thenReturn(CellType.NUMERIC);
        }
    }

    @Nested
    class rowValidationTests {

        @Test
        void parseWithAllFieldsValidReturnsPopulatedHut() throws RowParseException {

            mockCellWithValue(0, "Pioneer Hut");
            mockCellWithValue(1, "Pioneer Hut description");
            mockCellWithValue(2, "West Coast");
            mockCellWithValue(3, "Yes");
            mockCellWithValue(4, "Bunks, Toilets - non-flush");
            mockCellWithValue(5, -43.5);
            mockCellWithValue(6, 170.2);
            mockCellWithValue(7, 100.1);

            Hut result = parser.parse(mockRow, headerMap);

            assertNotNull(result);
            assertEquals("Pioneer Hut", result.getName());
            assertEquals("Pioneer Hut description", result.getDescription());
            assertEquals("West Coast", result.getRegion());
            assertTrue(result.isBookable());
            assertEquals(2, result.getFacilities().size());
            assertTrue(result.getFacilities().contains("Bunks"));
            assertTrue(result.getFacilities().contains("Toilets - non-flush"));
            assertEquals(170.2, result.getLocation().getLatitude());
            assertEquals(-43.5, result.getLocation().getLongitude());
            assertEquals(100.1, result.getLocation().getElevation());
        }
    }

    @Test
    void parseWithSomeEmptyFieldsReturnsDefaults() throws RowParseException {
        mockCellWithValue(0, "Pioneer Hut");
        mockCellWithValue(2, "West Coast");
        mockCellWithValue(3, "Yes");
        mockCellWithValue(5, -43.5);
        mockCellWithValue(6, 170.2);
        mockCellWithValue(7, 170.2);

        // so mockito knows we expect null
        when(mockRow.getCell(1)).thenReturn(null);
        when(mockRow.getCell(4)).thenReturn(null);

        Hut result = parser.parse(mockRow, headerMap);

        assertNotNull(result);
        assertEquals("Pioneer Hut", result.getName());
        assertEquals("West Coast", result.getRegion());
        assertTrue(result.isBookable());
        assertTrue(result.getFacilities().isEmpty());
    }
}
