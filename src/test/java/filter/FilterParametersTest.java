package filter;

import data.Difficulty;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class FilterParametersTest {

    @Test
    void constructor_assignsAllFields() {
        String textQuery = "Cool";

        Set<String> regions = new LinkedHashSet<>(List.of("west coast", "canterbury"));
        Double minLength = 3.0;
        Double maxLength = 5.0;
        Set<Difficulty> difficulties = new LinkedHashSet<>(List.of(Difficulty.EASY, Difficulty.INTERMEDIATE));
        Set<String> facilities = new LinkedHashSet<>(List.of("toilet", "water"));
        Set<String> activities = new LinkedHashSet<>(List.of("walking", "tramping"));
        Set<String> accessByAnyOf = new LinkedHashSet<>(List.of("road", "walking"));
        Set<String> landscapes = new LinkedHashSet<>(List.of("coastal"));

        FilterParameters p = new FilterParameters(
                textQuery, minLength, maxLength, regions, difficulties, facilities, activities, accessByAnyOf, landscapes
        );

        assertEquals(textQuery, p.getTextQuery());
        assertEquals(List.of("west coast", "canterbury"), new ArrayList<>(p.getRegionsAnyOf()));
        assertEquals(List.of(Difficulty.EASY, Difficulty.INTERMEDIATE), new ArrayList<>(p.getDifficultiesAnyOf()));
        assertEquals(List.of("toilet", "water"), new ArrayList<>(p.getFacilitiesAnyOf()));
        assertEquals(List.of("walking", "tramping"), new ArrayList<>(p.getActivitiesAnyOf()));
        assertEquals(List.of("road", "walking"), new ArrayList<>(p.getAccessByAnyOf()));
        assertEquals(List.of("coastal"), new ArrayList<>(p.getLandscapesAnyOf()));
        assertEquals(3.0, p.getMinLength());
        assertEquals(5.0, p.getMaxLength());
    }
}
