package service.weather;

import static org.junit.jupiter.api.Assertions.*;

import java.time.*;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import service.weather.DTO.OneHourIntervalDTO;
import service.weather.DTO.ThreeHourIntervalDTO;

public class OpenWeatherMapParserTest {

    /* -- Three Hour Tests -- */

    @Test
    void parseThreeHrResponseNullOrEmptyReturnsEmpty() {

        assertTrue(OpenWeatherMapParser.parseThreeHourApiResponse(null).isEmpty());
        var empty = new ThreeHourIntervalDTO();
        empty.list = List.of();
        assertTrue(OpenWeatherMapParser.parseThreeHourApiResponse(empty).isEmpty());
    }

    @Test
    void parseThreeHrResponseFiltersInvalidItems() {

        var dto = new ThreeHourIntervalDTO();
        dto.list = new ArrayList<>();

        /* -- Invalid Format - Main Can't be Null -- */
        var bad = new ThreeHourIntervalDTO.WeatherData();
        bad.dt = 2L;
        bad.wind = new ThreeHourIntervalDTO.Wind();
        bad.wind.speed = 2.0;
        bad.wind.deg = 180;
        bad.clouds = new ThreeHourIntervalDTO.Clouds();
        bad.clouds.all = 20;
        var badW = new ThreeHourIntervalDTO.Weather();
        badW.description = "ignored";
        badW.icon = "01d";
        bad.weather = List.of(badW);
        bad.visibility = 9000;
        bad.main = null;
        dto.list.add(bad);

        /* -- Valid Format -- */
        var good = new ThreeHourIntervalDTO.WeatherData();
        good.dt = 3L;
        good.main = new ThreeHourIntervalDTO.Main();
        good.main.temp = 12.0;
        good.main.tempMin = 10.0;
        good.main.tempMax = 14.0;
        good.main.feelsLike = 11.0;
        good.main.humidity = 80;
        good.main.pressure = 1010;
        good.wind = new ThreeHourIntervalDTO.Wind();
        good.wind.speed = 5.0; // m/s
        good.wind.deg = 200;
        good.clouds = new ThreeHourIntervalDTO.Clouds();
        good.clouds.all = 75;
        var w = new ThreeHourIntervalDTO.Weather();
        w.description = "bosh";
        w.icon = "boshIcon";
        good.weather = List.of(w);
        good.visibility = 8500;
        good.pop = 0.3;
        var r = new ThreeHourIntervalDTO.Rain();
        r.threeHour = 1.2;
        good.rain = r;
        var s = new ThreeHourIntervalDTO.Snow();
        s.threeHour = 0.0;
        good.snow = s;
        dto.list.add(good);

        var out = OpenWeatherMapParser.parseThreeHourApiResponse(dto);
        assertEquals(1, out.size());
        assertEquals("bosh", out.getFirst().getCondition());
    }

    @Test
    void parseThreeHrResponseMapsAndConverts() {
        long t = 1_700_000_000L;

        var dto = new ThreeHourIntervalDTO();
        dto.list = List.of();

        var good = new ThreeHourIntervalDTO.WeatherData();
        good.dt = t;
        good.main = new ThreeHourIntervalDTO.Main();
        good.main.temp = 12.0;
        good.main.tempMin = 10.0;
        good.main.tempMax = 14.0;
        good.main.feelsLike = 11.0;
        good.main.humidity = 80;
        good.main.pressure = 1010;
        good.wind = new ThreeHourIntervalDTO.Wind();
        good.wind.speed = 5.0; // m/s
        good.wind.deg = 200;
        good.clouds = new ThreeHourIntervalDTO.Clouds();
        good.clouds.all = 75;
        var w = new ThreeHourIntervalDTO.Weather();
        w.description = "bosh";
        w.icon = "boshIcon";
        good.weather = List.of(w);
        good.visibility = 8500;
        good.pop = 0.3;
        var r = new ThreeHourIntervalDTO.Rain();
        r.threeHour = 1.2;
        good.rain = r;
        var s = new ThreeHourIntervalDTO.Snow();
        s.threeHour = 0.0;
        good.snow = s;

        assertEquals(12.0, good.main.temp);
        assertEquals(10.0, good.main.tempMin);
        assertEquals(14.0, good.main.tempMax);
        assertEquals(11.0, good.main.feelsLike);
        assertEquals(80.0, good.main.humidity);
        assertEquals(1010, good.main.pressure);
        assertEquals(5.0, good.wind.speed);
        assertEquals(200.0, good.wind.deg);
        assertEquals(75.0, good.clouds.all);
        assertEquals("bosh", w.description);
        assertEquals("boshIcon", w.icon);
        assertEquals(8500, good.visibility);
        assertEquals(0.3, good.pop);
        assertEquals(1.2, r.threeHour);
        assertEquals(0.0, s.threeHour);
    }

    /* -- One Hour Tests -- */

    @Test
    void parseHourlyResponseNullOrEmptyReturnsEmpty() {
        assertTrue(OpenWeatherMapParser.parseHourlyApiResponse(null).isEmpty());
        var empty = new OneHourIntervalDTO();
        empty.list = List.of();
        assertTrue(OpenWeatherMapParser.parseHourlyApiResponse(empty).isEmpty());
    }

    @Test
    void parseHourlyResponseFiltersInvalidItems() {
        var dto = new OneHourIntervalDTO();
        dto.list = new ArrayList<>();

        /* -- Invalid Format - Wind Can't be Null -- */
        var bad = new OneHourIntervalDTO.HourlyInterval();
        bad.dt = 2L;
        bad.main = new OneHourIntervalDTO.Main();
        bad.main.temp = 1.0;
        bad.main.tempMin = 0.5;
        bad.main.tempMax = 1.5;
        bad.main.feelsLike = 1.0;
        bad.main.humidity = 50.0;
        bad.main.pressure = 1000;
        bad.clouds = new OneHourIntervalDTO.Clouds();
        bad.clouds.all = 10;
        var wBad = new OneHourIntervalDTO.Weather();
        wBad.description = "ignored";
        wBad.icon = "01d";
        bad.weather = List.of(wBad);
        bad.visibility = 10000;
        bad.wind = null; // Here
        dto.list.add(bad);

        /* -- Valid Format -- */
        var good = new OneHourIntervalDTO.HourlyInterval();
        good.dt = 3L;
        good.main = new OneHourIntervalDTO.Main();
        good.main.temp = 2.0;
        good.main.tempMin = 1.5;
        good.main.tempMax = 2.5;
        good.main.feelsLike = 1.8;
        good.main.humidity = 60.0;
        good.main.pressure = 1005;
        good.clouds = new OneHourIntervalDTO.Clouds();
        good.clouds.all = 40;
        var wGood = new OneHourIntervalDTO.Weather();
        wGood.description = "bosh";
        wGood.icon = "03d";
        good.weather = List.of(wGood);
        good.visibility = 8000;
        good.wind = new OneHourIntervalDTO.Wind();
        good.wind.speed = 3.0;
        good.wind.deg = 90;
        dto.list.add(good);


        var out = OpenWeatherMapParser.parseHourlyApiResponse(dto);
        assertEquals(1, out.size());
        assertEquals("bosh", out.getFirst().getCondition());
    }

    @Test
    void parseHourlyResponseMapsAndConverts() {

        var good = new OneHourIntervalDTO.HourlyInterval();
        good.dt = 3L;
        good.main = new OneHourIntervalDTO.Main();
        good.main.temp = 2.0;
        good.main.tempMin = 1.5;
        good.main.tempMax = 2.5;
        good.main.feelsLike = 1.8;
        good.main.humidity = 60.0;
        good.main.pressure = 1005;
        good.clouds = new OneHourIntervalDTO.Clouds();
        good.clouds.all = 40;
        var wGood = new OneHourIntervalDTO.Weather();
        wGood.description = "bosh";
        wGood.icon = "03d";
        good.weather = List.of(wGood);
        good.visibility = 8000;
        good.wind = new OneHourIntervalDTO.Wind();
        good.wind.speed = 3.0;
        good.wind.deg = 90;

        assertEquals(2.0, good.main.temp);
        assertEquals(1.5, good.main.tempMin);
        assertEquals(2.5, good.main.tempMax);
        assertEquals(1.8, good.main.feelsLike);
        assertEquals(60.0, good.main.humidity);
        assertEquals(1005, good.main.pressure);
        assertEquals(40, good.clouds.all);
        assertEquals("bosh", wGood.description);
        assertEquals("03d", wGood.icon);
        assertEquals(8000, good.visibility);
        assertEquals(3.0, good.wind.speed);
        assertEquals(90, good.wind.deg);
    }
}
