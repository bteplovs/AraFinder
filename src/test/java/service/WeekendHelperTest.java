package service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ui.utils.WeekendHelper;

public class WeekendHelperTest {

    WeekendHelper helper = new WeekendHelper();

    @Test
    @DisplayName("Next weekend for Monday")
    void testWeekendHelperMonday() {
        LocalDate monday = LocalDate.of(2025, 10, 6);
        assertEquals(LocalDate.of(2025, 10, 11), WeekendHelper.getNextSaturday(monday));
        assertEquals(LocalDate.of(2025, 10, 12), WeekendHelper.getNextSunday(monday));
    }

    @Test
    @DisplayName("Next weekend for Friday")
    void testWeekendHelperFriday() {
        LocalDate friday = LocalDate.of(2025, 10, 10);
        assertEquals(LocalDate.of(2025, 10, 11), WeekendHelper.getNextSaturday(friday));
        assertEquals(LocalDate.of(2025, 10, 12), WeekendHelper.getNextSunday(friday));
    }

    @Test
    @DisplayName("Next weekend for Saturday")
    void testWeekendHelperSaturday() {
        LocalDate saturday = LocalDate.of(2025, 10, 11);
        assertEquals(LocalDate.of(2025, 10, 11), WeekendHelper.getNextSaturday(saturday));
        assertEquals(LocalDate.of(2025, 10, 12), WeekendHelper.getNextSunday(saturday));
    }

    @Test
    @DisplayName("Next weekend for Sunday")
    void testWeekendHelperSunday() {
        LocalDate sunday = LocalDate.of(2025, 10, 12);
        assertEquals(LocalDate.of(2025, 10, 18), WeekendHelper.getNextSaturday(sunday));
        assertEquals(LocalDate.of(2025, 10, 19), WeekendHelper.getNextSunday(sunday));
    }
}
