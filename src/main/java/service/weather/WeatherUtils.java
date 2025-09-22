package service.weather;

import javafx.scene.image.Image;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * Weather helper functions, primarily relating to formatting / data manipulation
 */
public final class WeatherUtils {

    /**
     * Detects if a day is current day and changes title to Today instead of the day name
     * @param date the current day
     * @return string "Today"
     */
    public static String formatDayName(LocalDate date) {
        if (date.isEqual(LocalDate.now())) {
            return "Today";
        }
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        return dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH);
    }

    /**
     * calculates wind direction based on degree
     * @param degrees the degree of wind direction
     * @return Compass based direction
     */
    public static String formatWindDir(int degrees) {
        String[] directions = {"N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW"};
        int index = (int) Math.round(((double) degrees % 360) / 22.5);
        return directions[index % 16];
    }

    /**
     * Loads icon images and stores them in dedicated folder
     * @param id The id of the icon
     * @return Image the day version of the image
     */
    public static Image loadIcon(String id) {
        String dayId = toDayIcon(id);
        if (dayId == null || dayId.isBlank()) return null;
        String path = "/assets/weather/" + dayId + "@2x.png";
        return new Image(path, true);
    }

    /**
     * Converts any Icon to the day version
     * @param id The id of the icon
     * @return String id of the icon
     *<p>
     * Icon format:
     * 01d / 01n
     * 01 is weather condition, d is daytime - so there are various weather conditions with assoicated icons and a day/night version
     * We want to always have day version represented
     */
    public static String toDayIcon(String id) {
        if (id == null || id.length() < 3) return id;

        char last = id.charAt(id.length() - 1);
        if (last == 'n') return id.substring(0, id.length() - 1) + 'd';
        return id;
    }
}
