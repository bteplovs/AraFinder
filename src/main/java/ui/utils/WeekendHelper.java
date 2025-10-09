package ui.utils;

import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * Calculates the next weekend based on the day passed into the class
 */
public class WeekendHelper {

    public static LocalDate getNextSaturday(LocalDate today) {
        int daysUntilSaturday =
                (DayOfWeek.SATURDAY.getValue() - today.getDayOfWeek().getValue() + 7) % 7;
        return today.plusDays(daysUntilSaturday);
    }

    public static LocalDate getNextSunday(LocalDate today) {
        return getNextSaturday(today).plusDays(1);
    }
}
