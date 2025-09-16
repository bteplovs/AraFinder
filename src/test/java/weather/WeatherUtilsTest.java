package weather;

import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.time.LocalDate;
import java.util.concurrent.CountDownLatch;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static weather.WeatherUtils.formatDayName;
import static weather.WeatherUtils.toDayIcon;

public class WeatherUtilsTest {

    @BeforeAll
    static void initJavaFX() throws InterruptedException {
        final CountDownLatch latch = new CountDownLatch(1);
        Platform.startup(latch::countDown);
        latch.await();
    }

    @Test
    void formatDayNameReturnsToday() {
        assertThat(formatDayName(LocalDate.now())).isEqualTo("Today");
    }

    @Test
    void formatDayName_forAnotherDay_returnsDayName() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        String tomorrowName = tomorrow.getDayOfWeek().getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.ENGLISH);
        assertThat(formatDayName(tomorrow)).isEqualTo(tomorrowName);
    }

    @ParameterizedTest
    @CsvSource({
            "01n, 01d",   // Night to day
            "10d, 10d",   // Day stays day
            "50n, 50d",   // Another night to day
            "0, 0",       // Invalid short string
            ",",          // Null input
            "'' , ''"     // Blank input
    })
    void toDayIconConvertsCorrectly(String input, String expected) {
        assertThat(toDayIcon(input)).isEqualTo(expected);
    }
    @Test
    void loadIconInvalidReturnsNull() {
        assertThat(toDayIcon(null)).isEqualTo(null);
        assertThat(toDayIcon("")).isEqualTo(null);
    }
}
