package service.xlsximporter.parsers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import data.model.Campsite;
import java.util.HashMap;
import java.util.Map;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import service.xlsximporter.RowParseException;

@DisplayName("Tests for CampsiteRowParser")
@ExtendWith(MockitoExtension.class)
public class CampsiteRowParserTest {

    @Mock private Row mockRow;

    private CampsiteRowParser parser;
    private Map<String, Integer> headerMap;

    @BeforeEach
    void setUp() {
        parser = new CampsiteRowParser();
        headerMap = new HashMap<>();
        headerMap.put("name", 0);
        headerMap.put("description", 1);
        headerMap.put("region", 2);
        headerMap.put("bookable", 3);
        headerMap.put("facilities", 4);
        headerMap.put("category", 5);
        headerMap.put("activities", 6);
        headerMap.put("access by", 7);
        headerMap.put("url_thumbnail", 8);
        headerMap.put("url_website", 9);
        headerMap.put("lat", 10);
        headerMap.put("long", 11);
        headerMap.put("elevation_m", 12);
    }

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

    @Test
    void parseWithAllFieldsValidReturnsPopulatedCampsite() throws RowParseException {
        mockCellWithValue(0, "Mavora Lakes Campsite");
        mockCellWithValue(1, "A Campsite somewhere");
        mockCellWithValue(2, "Southland");
        mockCellWithValue(3, "Yes");
        mockCellWithValue(4, "Toilets - non-flush, Water from stream");
        mockCellWithValue(5, "Standard");
        mockCellWithValue(6, "Fishing, Boating");
        mockCellWithValue(7, "4WD, Vehicle");
        mockCellWithValue(8, "http://example.com/thumb.jpg");
        mockCellWithValue(9, "http://example.com/site.html");
        mockCellWithValue(10, -45.2);
        mockCellWithValue(11, 168.1);
        mockCellWithValue(12, 100.1);

        Campsite result = parser.parse(mockRow, headerMap);

        assertNotNull(result);
        assertEquals("Mavora Lakes Campsite", result.getName());
        assertEquals("A Campsite somewhere", result.getDescription());
        assertEquals("Southland", result.getRegion());
        assertTrue(result.isBookable());
        assertEquals(2, result.getFacilities().size());
        assertTrue(result.getFacilities().contains("Toilets - non-flush"));
        assertTrue(result.getFacilities().contains("Water from stream"));
        assertEquals("Standard", result.getCategory());
        assertTrue(result.getActivities().contains("Fishing"));
        assertTrue(result.getAccessibleVehicles().contains("4WD"));
        assertTrue(result.getAccessibleVehicles().contains("Vehicle"));
        assertEquals("http://example.com/thumb.jpg", result.getThumbnail().toString());
        assertEquals("http://example.com/site.html", result.getWebpage());
        assertEquals(168.1, result.getLocation().getLatitude(), 0.1);
        assertEquals(-45.2, result.getLocation().getLongitude(), 0.1);
        assertEquals(100.1, result.getLocation().getElevation(), 0.1);
    }
}
