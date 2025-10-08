package service.weather;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import service.weather.DTO.OneHourIntervalDTO;
import service.weather.DTO.ThreeHourIntervalDTO;

public final class OpenWeatherMapParser {

    private static final Logger logger = LogManager.getLogger(OpenWeatherMapParser.class);

    /**
     * Parses the raw {@link ThreeHourIntervalDTO} from the API and transforms into list of {@link WeatherForecast} objects
     *
     * @param response the raw {@link ThreeHourIntervalDTO} object deserialized from the APIs JSON response
     * @return A sorted list of {@link WeatherForecast} objects for the next five days
     */
    public static List<WeatherForecast> parseThreeHourApiResponse(ThreeHourIntervalDTO response) {

        if (response == null || response.list == null || response.list.isEmpty()) {
            logger.warn("Empty or invalid API response received");
            return Collections.emptyList();
        }

        return response.list.stream()
                .filter(
                        data ->
                                data.main != null
                                        && data.wind != null
                                        && data.clouds != null
                                        && data.weather != null
                                        && !data.weather.isEmpty())
                .map(
                        data -> {
                            ThreeHourIntervalDTO.Weather weatherData = data.weather.getFirst();
                            double rainAmount = (data.rain != null) ? data.rain.threeHour : 0.0;
                            double snowAmount = (data.snow != null) ? data.snow.threeHour : 0.0;

                            ZoneId nzZone = ZoneId.of("Pacific/Auckland");
                            LocalDateTime time =
                                    Instant.ofEpochSecond(data.dt).atZone(nzZone).toLocalDateTime();

                            return new WeatherForecast.Builder()
                                    .date(time.toLocalDate())
                                    .dateTime(time)
                                    .temp(data.main.temp)
                                    .tempMin(data.main.tempMin)
                                    .tempMax(data.main.tempMax)
                                    .feelsLike(data.main.feelsLike)
                                    .humidity(data.main.humidity)
                                    .pressure(data.main.pressure)
                                    .windSpeed(data.wind.speed * 3.6)
                                    .windDirection(data.wind.deg)
                                    .condition(weatherData.description)
                                    .icon(weatherData.icon)
                                    .precipitationChance(data.pop * 100)
                                    .precipitationAmount(rainAmount)
                                    .snowAmount(snowAmount)
                                    .cloudCover(data.clouds.all)
                                    .visibility(data.visibility)
                                    .build();
                        })
                .collect(Collectors.toList());
    }

    /**
     * Parses the raw {@link OneHourIntervalDTO} from the API and transforms into list of {@link WeatherForecast} objects
     * Because of its use in parsing input data to {@code alpine_weather.onnx} and there is the potential for certain values
     * to be null, some values are cached so if the value is null for a specific hourly step, then the last valid value is used
     * in its place to prevent null/0 values from having significant effect on model inference.
     *
     * @param response the raw {@link OneHourIntervalDTO object deserialized from the APIs JSON response
     * @return A sorted list of {@link WeatherForecast} objects for the 168 steps
     */
    public static List<WeatherForecast> parseHourlyApiResponse(OneHourIntervalDTO response) {

        if (response == null || response.list == null || response.list.isEmpty()) {
            logger.warn("Empty or invalid API response received");
            return Collections.emptyList();
        }

        // Last Observation Fields Initialised with Reasonable Values
        Double lastWindSpeed = 0.0;
        Integer lastVis = 10000;
        Integer lastWindDeg = 0;
        Integer lastCloudCover = 0;

        ZoneId nzZone = ZoneId.of("Pacific/Auckland");

        return response.list.stream()
                .filter(
                        data ->
                                data.main != null
                                        && data.wind != null
                                        && data.clouds != null
                                        && data.weather != null
                                        && !data.weather.isEmpty())
                .sorted(Comparator.comparingLong(d -> d.dt))
                .map(
                        data -> {
                            OneHourIntervalDTO.Weather weatherData = data.weather.getFirst();
                            double rainAmount = (data.rain != null) ? data.rain.oneHour : 0.0;
                            double snowAmount = (data.snow != null) ? data.snow.oneHour : 0.0;

                            LocalDateTime time =
                                    Instant.ofEpochSecond(data.dt).atZone(nzZone).toLocalDateTime();

                            int vis = (data.visibility != null) ? data.visibility : 10_000;

                            return new WeatherForecast.Builder()
                                    .date(time.toLocalDate())
                                    .dateTime(time)
                                    .temp(data.main.temp)
                                    .tempMin(data.main.tempMin)
                                    .tempMax(data.main.tempMax)
                                    .feelsLike(data.main.feelsLike)
                                    .humidity(data.main.humidity)
                                    .pressure(data.main.pressure)
                                    .windSpeed(data.wind.speed * 3.6)
                                    .windDirection(data.wind.deg)
                                    .condition(weatherData.description)
                                    .icon(weatherData.icon)
                                    .precipitationChance(0)
                                    .precipitationAmount(rainAmount)
                                    .snowAmount(snowAmount)
                                    .cloudCover(data.clouds.all)
                                    .visibility(vis)
                                    .build();
                        })
                .collect(Collectors.toList());
    }
}
