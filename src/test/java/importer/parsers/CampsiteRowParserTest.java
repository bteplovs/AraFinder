package importer.parsers;

import data.Campsite;
import importer.RowParseException;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;



@DisplayName("Tests for CampsiteRowParser")
@ExtendWith(MockitoExtension.class)
public class CampsiteRowParserTest {

    @Mock
    private Row mockRow;
    @Mock
    private Cell mockCell;

    private CampsiteRowParser parser;
    private Map<String, Integer> headerMap;

    @BeforeEach
    void setUp() {
        parser = new CampsiteRowParser();
        headerMap = new HashMap<>();
        headerMap.put("name", 0);
        headerMap.put("place", 1);
        headerMap.put("region", 2);
        headerMap.put("bookable", 3);
        headerMap.put("facilities", 4);
        headerMap.put("category", 5);
        headerMap.put("activities", 6);
        headerMap.put("accessby", 7);
        headerMap.put("lat", 8);
        headerMap.put("long", 9);
    }

    private void mockCellWithValue(int index, Object value) {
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
        mockCellWithValue(1, "Fiordland");
        mockCellWithValue(2, "Southland");
        mockCellWithValue(3, "Yes");
        mockCellWithValue(4, "Toilets - non-flush, Water from stream");
        mockCellWithValue(5, "Standard");
        mockCellWithValue(6, "Fishing, Boating");
        mockCellWithValue(7, "4WD, Vehicle");
        mockCellWithValue(8, -45.2);
        mockCellWithValue(9, 168.1);


        Campsite result = parser.parse(mockRow, headerMap);

        assertNotNull(result);
        assertEquals("Mavora Lakes Campsite", result.getName());
        assertEquals("Fiordland", result.getPlace());
        assertEquals("Southland", result.getRegion());
        assertTrue(result.isBookable());
        assertEquals(2, result.getFacilities().size());
        assertEquals("Standard", result.getCategory());
        assertEquals("Fishing, Boating", result.getActivities());
        assertTrue(result.getAccessibleVehicles().contains("4WD"));
        assertEquals(-45.2, result.getLocation().getLatitude(), 0.1);
        assertEquals(168.1, result.getLocation().getLongitude(), 0.1);
    }
}
