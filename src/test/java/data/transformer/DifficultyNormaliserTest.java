package data.transformer;

import data.Difficulty;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import service.DifficultyNormaliser;

import static data.Difficulty.*;

import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DifficultyNormaliserTest {

    @Test
    @DisplayName("Null and Blank -> {UNKNOWN")
    void nullAndBlank() {
        assertEquals(EnumSet.noneOf(Difficulty.class), DifficultyNormaliser.normalise(null));
        assertEquals(EnumSet.noneOf(Difficulty.class), DifficultyNormaliser.normalise(""));
        assertEquals(EnumSet.noneOf(Difficulty.class), DifficultyNormaliser.normalise(" "));
    }

    @Test
    @DisplayName("Single tokens map directly")
    void singleTokens() {
        assertEquals(EnumSet.of(EASY), DifficultyNormaliser.normalise("Easy"));
        assertEquals(EnumSet.of(EASIEST), DifficultyNormaliser.normalise("Easiest"));
        assertEquals(EnumSet.of(INTERMEDIATE), DifficultyNormaliser.normalise("Intermediate"));
        assertEquals(EnumSet.of(ADVANCED), DifficultyNormaliser.normalise("Advanced"));
        assertEquals(EnumSet.of(EXPERT), DifficultyNormaliser.normalise("Expert"));
    }

    @Test
    @DisplayName("Multi = all included")
    void multiTokens() {
        assertEquals(EnumSet.of(INTERMEDIATE, ADVANCED), DifficultyNormaliser.normalise("Intermediate, Advanced"));
        assertEquals(EnumSet.of(EASY, ADVANCED, EXPERT), DifficultyNormaliser.normalise("Easy, Advanced, Expert"));
    }

    @Test
    @DisplayName("Unknown tokens are ignored")
    void unknownTokens() {
        assertEquals(EnumSet.noneOf(Difficulty.class), DifficultyNormaliser.normalise("Bosh, Cool"));
    }
}