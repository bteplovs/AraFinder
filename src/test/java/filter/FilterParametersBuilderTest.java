package filter;

import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;


public class FilterParametersBuilderTest {

    @Test
    void build_withCollection_normalzisesAndDedupes() {
        FilterParameters p = new FilterParametersBuilder()
                .regionsAnyOf(List.of("   West    Coast", " WEST coast", "Canterbury", "canterbury", "   "))
                .build();

        Set<String> expected = Set.of("west coast", "canterbury");
        assertEquals(expected, p.getRegionsAnyOf());
    }

    @Test
    void build_withCollection_emptyOrNullBecomesNull() {
        FilterParameters p = new FilterParametersBuilder()
                .difficultiesAnyOf(Collections.emptyList())
                .build();

        assertNull(p.getRegionsAnyOf());
    }

    @Test
    void setsAreUnmodifiable() {
        FilterParameters p = new FilterParametersBuilder()
                .accessByAnyOf("car", "foot")
                .build();

        Set<String> s = p.getAccessByAnyOf();
        assertNotNull(s);
        assertThrows(UnsupportedOperationException.class, () -> s.add("4wd road"));
    }

}
