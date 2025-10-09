package service.weather;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import service.weather.DTO.OneHourIntervalDTO;
import service.weather.DTO.ThreeHourIntervalDTO;

public class TestUtils {

    static List<WeatherForecast> hourly(LocalDateTime start, int n) {
        var z = ZoneId.of("Pacific/Auckland");
        var out = new ArrayList<WeatherForecast>(n);
        for (int i = 0; i < n; i++) {
            var t = start.plusHours(i);
            out.add(
                    new WeatherForecast.Builder()
                            .date(t.toLocalDate())
                            .dateTime(t)
                            .temp(5 + i * 0.01)
                            .tempMin(5)
                            .tempMax(7)
                            .feelsLike(5)
                            .humidity(80)
                            .pressure(1000)
                            .windSpeed(10)
                            .windDirection(90)
                            .condition("clear")
                            .icon("01d")
                            .precipitationChance(0)
                            .precipitationAmount(0)
                            .snowAmount(0)
                            .cloudCover(0)
                            .visibility(10000)
                            .build());
        }
        return out;
    }

    static OneHourIntervalDTO toHistoryDto(List<WeatherForecast> hourly) {
        var dto = new OneHourIntervalDTO();
        dto.cod = "200";
        dto.message = "ok";
        dto.cityId = 0L;
        dto.calcTime = 0.0;
        dto.count = hourly.size();
        dto.list = new ArrayList<>();

        for (var wf : hourly) {
            var h = new OneHourIntervalDTO.HourlyInterval();
            h.dt = wf.getDateTime().atZone(ZoneId.of("Pacific/Auckland")).toEpochSecond();

            h.main = new OneHourIntervalDTO.Main();
            h.main.temp = wf.getTemp();
            h.main.tempMin = wf.getTempMin();
            h.main.tempMax = wf.getTempMax();
            h.main.feelsLike = wf.getFeelsLike();
            h.main.humidity = wf.getHumidity(); // double
            h.main.pressure = wf.getPressure(); // int
            h.main.seaLevel = null;
            h.main.groundLevel = null;

            h.wind = new OneHourIntervalDTO.Wind();
            h.wind.speed = wf.getWindSpeed() / 3.6; // km/h -> m/s
            h.wind.deg = wf.getWindDirection();

            h.clouds = new OneHourIntervalDTO.Clouds();
            h.clouds.all = wf.getCloudCover();

            h.visibility = wf.getVisibility(); // Integer allowed

            var w = new OneHourIntervalDTO.Weather();
            w.id = 0;
            w.main = "n/a";
            w.description = wf.getCondition();
            w.icon = wf.getIcon();
            h.weather = List.of(w);

            h.rain = new OneHourIntervalDTO.Rain();
            h.rain.oneHour = wf.getPrecipitationAmount();
            h.rain.threeHour = null;

            h.snow = new OneHourIntervalDTO.Snow();
            h.snow.oneHour = wf.getSnowAmount();
            h.snow.threeHour = null;

            dto.list.add(h);
        }
        return dto;
    }

    static List<WeatherForecast> every3h(LocalDateTime start, int k) {
        var out = new ArrayList<WeatherForecast>(k);
        for (int i = 0; i < k; i++) {
            var t = start.plusHours(3L * i);
            out.add(
                    new WeatherForecast.Builder()
                            .date(t.toLocalDate())
                            .dateTime(t)
                            .temp(10)
                            .tempMin(9)
                            .tempMax(11)
                            .feelsLike(10)
                            .humidity(70)
                            .pressure(1005)
                            .windSpeed(8)
                            .windDirection(180)
                            .condition("clear")
                            .icon("01d")
                            .precipitationChance(10)
                            .precipitationAmount(0.1)
                            .snowAmount(0)
                            .cloudCover(5)
                            .visibility(10000)
                            .build());
        }
        return out;
    }

    static ThreeHourIntervalDTO toForecastDto(List<WeatherForecast> tri) {
        var dto = new ThreeHourIntervalDTO();
        dto.list = new ArrayList<>();

        for (var wf : tri) {
            var it = new ThreeHourIntervalDTO.WeatherData();
            it.dt = wf.getDateTime().atZone(ZoneId.of("Pacific/Auckland")).toEpochSecond();
            it.dt_txt = wf.getDateTime().toString();

            it.main = new ThreeHourIntervalDTO.Main();
            it.main.temp = wf.getTemp();
            it.main.tempMin = wf.getTempMin();
            it.main.tempMax = wf.getTempMax();
            it.main.feelsLike = wf.getFeelsLike();
            it.main.humidity = (int) Math.round(wf.getHumidity()); // DTO wants int
            it.main.pressure = wf.getPressure();

            it.wind = new ThreeHourIntervalDTO.Wind();
            it.wind.speed = wf.getWindSpeed() / 3.6; // km/h -> m/s
            it.wind.deg = wf.getWindDirection();

            it.clouds = new ThreeHourIntervalDTO.Clouds();
            it.clouds.all = wf.getCloudCover();

            it.visibility = wf.getVisibility(); // primitive int

            var w = new ThreeHourIntervalDTO.Weather();
            w.id = 0;
            w.description = wf.getCondition();
            w.icon = wf.getIcon();
            it.weather = List.of(w);

            it.pop = wf.getPrecipitationChance() / 100.0; // 0..1

            it.rain = new ThreeHourIntervalDTO.Rain();
            it.rain.threeHour = wf.getPrecipitationAmount();

            it.snow = new ThreeHourIntervalDTO.Snow();
            it.snow.threeHour = wf.getSnowAmount();

            it.sys = new ThreeHourIntervalDTO.Sys();
            it.sys.pod = "d";

            dto.list.add(it);
        }

        dto.city = new ThreeHourIntervalDTO.City();
        var first = tri.get(0).getDateTime().atZone(ZoneId.of("Pacific/Auckland"));
        dto.city.sunrise = first.minusHours(3).toEpochSecond();
        dto.city.sunset = first.plusHours(10).toEpochSecond();

        return dto;
    }
}
