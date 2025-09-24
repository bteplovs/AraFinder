package data;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ConcatListTest {
    @Test
    public void testSizeMatches() {
        List<String> l1 = List.of("a", "b", "c");
        List<String> l2 = List.of("a", "b");
        List<String> l3 = new ConcatList<>(l1, l2);
        assertEquals(5, l3.size());
    }

    @Test
    public void testEmptySizeMatches() {
        assertEquals(0, new ConcatList<>(List.of(), List.of()).size());
    }

    @Test
    public void testElementsMatch() {
        List<String> l1 = List.of("a", "b", "c");
        List<String> l2 = List.of("x", "z");
        List<String> target = List.of("a", "b", "c", "x", "z");

        List<String> concat = new ConcatList<>(l1, l2);

        for (int i = 0; i < 5; i++) {
            assertEquals(target.get(i), concat.get(i));
        }
    }

    @Test
    public void testFirstListEmpty() {
        List<String> l1 = List.of();
        List<String> l2 = List.of("a", "b", "c");

        List<String> target = List.of("a", "b", "c");

        List<String> concat = new ConcatList<>(l1, l2);

        assertEquals(3, concat.size());
        for (int i = 0; i < 3; i++) {
            assertEquals(target.get(i), concat.get(i));
        }
    }

    @Test
    public void testSecondListEmpty() {
        List<String> l1 = List.of("a", "b", "c");
        List<String> l2 = List.of();

        List<String> target = List.of("a", "b", "c");

        List<String> concat = new ConcatList<>(l1, l2);

        assertEquals(2, concat.size());
        for (int i = 0; i < 3; i++) {
            assertEquals(target.get(i), concat.get(i));
        }
    }

    @Test
    public void testNested() {
        List<String> l1 = List.of("b", "c");
        List<String> l2 = List.of("z");
        List<String> l3 = List.of("1", "2", "3");

        List<String> concat = new ConcatList<>(l1, new ConcatList<>(l2, l3));

        List<String> target = List.of("b", "c", "z", "1", "2", "3");

        assertEquals(6, concat.size());
        for (int i = 0; i < 6; i++) {
            assertEquals(target.get(i), concat.get(i));
        }
    }

    @Test
    public void testOutOfBounds() {
        List<String> l1 = List.of("a", "b", "c");
        List<String> l2 = List.of("x", "z");

        List<String> concat = new ConcatList<>(l1, l2);

        assertThrows(IndexOutOfBoundsException.class, () -> concat.get(5));
    }
}
