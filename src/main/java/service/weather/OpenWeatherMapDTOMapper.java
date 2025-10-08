package service.weather;

import ai.onnxruntime.OrtException;
import data.model.Point;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import service.weather.DTO.OneHourIntervalDTO;
import service.weather.DTO.ThreeHourIntervalDTO;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public final class OpenWeatherMapDTOMapper {

    private static final Logger logger = LogManager.getLogger(OpenWeatherMapDTOMapper.class);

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
     *
     * @param response the raw {@link OneHourIntervalDTO object deserialized from the APIs JSON response
     * @return A sorted list of {@link WeatherForecast} objects for the 168 steps
     */
    public static List<WeatherForecast> parseHourlyApiResponse(OneHourIntervalDTO response) {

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
                .sorted(Comparator.comparingLong(d -> d.dt))
                .map(
                        data -> {
                            OneHourIntervalDTO.Weather weatherData = data.weather.getFirst();
                            double rainAmount = (data.rain != null) ? data.rain.oneHour : 0.0;
                            double snowAmount = (data.snow != null) ? data.snow.oneHour : 0.0;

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
                                    .precipitationChance(0)
                                    .precipitationAmount(rainAmount)
                                    .snowAmount(snowAmount)
                                    .cloudCover(data.clouds.all)
                                    .visibility(data.visibility)
                                    .build();
                        })
                .collect(Collectors.toList());
    }
}
