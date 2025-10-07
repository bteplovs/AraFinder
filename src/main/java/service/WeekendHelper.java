package service;

import java.time.DayOfWeek;
import java.time.LocalDate;

public class WeekendHelper {

    public static LocalDate getNextSaturday(LocalDate today) {
        int daysUntilSaturday = (DayOfWeek.SATURDAY.getValue() - today.getDayOfWeek().getValue() + 7) % 7;
        return today.plusDays(daysUntilSaturday);
    }

    public static LocalDate getNextSunday(LocalDate today) {
        return getNextSaturday(today).plusDays(1);
    }
}
