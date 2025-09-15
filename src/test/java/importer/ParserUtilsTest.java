package importer;

import data.Difficulty;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;


import java.time.Duration;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class ParserUtilsTest {



    @Nested
    class CsvTests {
        @Test
        @DisplayName("CSV Parser should handle standard input")
        void parseCsvToSet() {
            String csv = "Cool, nice, wow, bosh, hyphen-hyphen";
            Set<String> result = ParserUtils.parseCsvToSet(csv);
            assertEquals(5, result.size());
            assertTrue(result.containsAll(Set.of("nice", "hyphen-hyphen", "Cool", "wow", "bosh")));
        }

        @ParameterizedTest
        @NullAndEmptySource
        @DisplayName("CSV parser should return an empty set for null or empty input")
        void parseCsvToSet_null(String csv) {
            assertTrue(ParserUtils.parseCsvToSet(csv).isEmpty());
        }
    }

    @Nested
    @ExtendWith(MockitoExtension.class)
    class InteractionTests {

        @Mock
        private Row mockRow;
        @Mock
        private Cell mockCell;

        private Map<String, Integer> headerMap;

        @BeforeEach
        void setUp() {
            headerMap = new HashMap<>();
            headerMap.put("name", 0);
            headerMap.put("isCool", 1);
            headerMap.put("height", 2);
            headerMap.put("weight", 3);
        }

        private void mockCellWithValue(int index, String value) {
            when(mockRow.getCell(index)).thenReturn(mockCell);
            when(mockCell.getCellType()).thenReturn(CellType.STRING);
            when(mockCell.getStringCellValue()).thenReturn(value);

        }

        private void mockCellWithValue(int index, double value) {
            when(mockRow.getCell(index)).thenReturn(mockCell);
            when(mockCell.getCellType()).thenReturn(CellType.NUMERIC);
            when(mockCell.getNumericCellValue()).thenReturn(value);
        }

        @Test
        void getBooleanValueReturnsTrue() {
            mockCellWithValue(1, "Yes");
            assertTrue(ParserUtils.getBooleanValue(mockRow, headerMap, "isCool"));
        }
    }
}
