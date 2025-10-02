package service.weather;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Analyses lists of three hour intervals to produce a daily weather summary - usable on the front end (for users)
 */
public class ForecastAnalyser {

    /**
     * Processes a list of three hour intervals and summarises into key features
     *
     * @param forecasts The list of three hour intervals of {@link WeatherForecast} objects to be summarised
     * @return a list of {@link DailyWeatherSummary} objects, sorted by date.
     */
    public List<DailyWeatherSummary> summaryDaily(List<WeatherForecast> forecasts) {


        // Group to date
        Map<LocalDate, List<WeatherForecast>> forecastsByDate =
                forecasts.stream().collect(Collectors.groupingBy(WeatherForecast::getDate));
        // Process each day;s list of forecasts and map to a DailyWeatherSummary
        return forecastsByDate.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(
                        entry -> {
                            LocalDate date = entry.getKey();
                            List<WeatherForecast> dailyIntervals = entry.getValue();

                            // Useful insights for user experience
                            double minTemp =
                                    dailyIntervals.stream()
                                            .mapToDouble(WeatherForecast::getTempMin)
                                            .min()
                                            .orElse(0);
                            double maxTemp =
                                    dailyIntervals.stream()
                                            .mapToDouble(WeatherForecast::getTempMax)
                                            .max()
                                            .orElse(0);
                            double totalRain =
                                    dailyIntervals.stream()
                                            .mapToDouble(WeatherForecast::getPrecipitationAmount)
                                            .sum();
                            double totalSnow =
                                    dailyIntervals.stream()
                                            .mapToDouble(WeatherForecast::getSnowAmount)
                                            .sum();
                            double avgHumidity =
                                    dailyIntervals.stream()
                                            .mapToDouble(WeatherForecast::getHumidity)
                                            .average()
                                            .orElse(0);
                            double avgPressure =
                                    (int)
                                            dailyIntervals.stream()
                                                    .mapToDouble(WeatherForecast::getPressure)
                                                    .average()
                                                    .orElse(0);
                            double avgWindSpeed =
                                    dailyIntervals.stream()
                                            .mapToDouble(WeatherForecast::getWindSpeed)
                                            .average()
                                            .orElse(0);

                            double avgVisibility =
                                    dailyIntervals.stream()
                                            .mapToInt(WeatherForecast::getVisibility)
                                            .average()
                                            .orElse(0);

                            // Find the primary "condition" for the day - at the moment based off of
                            // frequency
                            Map.Entry<String, Long> dominantCondition =
                                    findMostFrequent(dailyIntervals, WeatherForecast::getCondition);
                            Map.Entry<String, Long> dominantIcon =
                                    findMostFrequent(dailyIntervals, WeatherForecast::getIcon);
                            Map.Entry<Integer, Long> dominantWindDir =
                                    findMostFrequent(
                                            dailyIntervals, WeatherForecast::getWindDirection);
                            // Create summary object for a day
                            return new DailyWeatherSummary.Builder()
                                    .date(date)
                                    .minTemp(minTemp)
                                    .maxTemp(maxTemp)
                                    .totalRain(totalRain)
                                    .totalSnow(totalSnow)
                                    .averageHumidity(avgHumidity)
                                    .averagePressure(avgPressure)
                                    .dominantCondition(dominantCondition.getKey())
                                    .dominantIcon(dominantIcon.getKey())
                                    .averageWindSpeed(avgWindSpeed)
                                    .averageWindDirection(dominantWindDir.getKey())
                                    .intervals(dailyIntervals)
                                    .visibility(avgVisibility)
                                    .build();
                        })
                .collect(Collectors.toList());
    }

    /**
     * A helper for finding the most frequent element in a list
     * <p>
     *     Used to get most common condition and icon for user
     * </p>
     * @param list              The list of {@link WeatherForecast} objects
     * @param getter            A function reference to get the property to count (e.g. WeatherForecast::getCondition)
     * @param <T>               Type of property being counted
     * @return                  A map where the key if the most frequent item and value is count
     */
    private <T> Map.Entry<T, Long> findMostFrequent(
            List<WeatherForecast> list, Function<WeatherForecast, T> getter) {
        return list.stream()
                .collect(Collectors.groupingBy(getter, Collectors.counting()))
                .entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);
    }
}
