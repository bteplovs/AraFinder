package importer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class ParserUtilsTest {

    @Test
    @DisplayName("CSC Parser should handle standard input")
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
