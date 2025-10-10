package service.weather;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class ForecastBlender {

    private static final Logger logger = LogManager.getLogger(ForecastBlender.class);

    private static final ZoneId NZ = ZoneId.of("Pacific/Auckland");

    private static Instant toInstantNZ(WeatherForecast weatherForecast) {
        return weatherForecast.getDateTime().atZone(NZ).toInstant();
    }

    /**
     * Adds supplementary data to model output that isn't included by model, does not overwrite or blend data
     * @param owmForecast owm forecast from OpenWeatherMap 3 hr, 5 day API
     * @param modelForecast  model forecast predictions
     * @return a list of {@link WeatherForecast} objects with merged data
     */
    public List<WeatherForecast> merge(
            List<WeatherForecast> owmForecast, List<WeatherForecast> modelForecast) {

        if ((owmForecast == null || owmForecast.isEmpty())
                && (modelForecast == null || modelForecast.isEmpty())) {
            return Collections.emptyList();
        }
        if (owmForecast == null || owmForecast.isEmpty()) {
            return modelForecast;
        }
        if (modelForecast == null || modelForecast.isEmpty()) {
            return owmForecast;
        }

        Map<Instant, WeatherForecast> owmMap =
                owmForecast.stream()
                        .collect(
                                Collectors.toMap(
                                        ForecastBlender::toInstantNZ, f -> f, (a, b) -> a));
        Map<Instant, WeatherForecast> modelMap =
                modelForecast.stream()
                        .collect(
                                Collectors.toMap(
                                        ForecastBlender::toInstantNZ, f -> f, (a, b) -> b));

        Set<Instant> allTimes = new TreeSet<>();
        allTimes.addAll(owmMap.keySet());
        allTimes.addAll(modelMap.keySet());

        List<WeatherForecast> merged = new ArrayList<>(allTimes.size());

        for (Instant time : modelMap.keySet()) {
            WeatherForecast owm =
                    owmMap.entrySet().stream()
                            .filter(
                                    e ->
                                            Math.abs(Duration.between(e.getKey(), time).toHours())
                                                    <= 1)
                            .map(Map.Entry::getValue)
                            .findFirst()
                            .orElse(null);

            WeatherForecast model = modelMap.get(time);

            if (model != null && owm != null) {
                merged.add(mergedFields(model, owm));
            } else {
                merged.add(model != null ? model : owm);
            }
        }
        Instant lastModelT = Collections.max(modelMap.keySet());
        owmMap.entrySet().stream()
                .filter(e -> e.getKey().isAfter(lastModelT))
                .sorted(Map.Entry.comparingByKey())
                .map(Map.Entry::getValue)
                .forEach(merged::add);

        merged.sort(Comparator.comparing(ForecastBlender::toInstantNZ));
        return merged;
    }

    /**
     * Merges the fields using {@link WeatherForecast} builder
     * @param model the model outputs
     * @param owm the api forecasts
     * @return a {@link WeatherForecast} object with merged data
     */
    private WeatherForecast mergedFields(WeatherForecast model, WeatherForecast owm) {

        WeatherForecast.Builder builder = new WeatherForecast.Builder();

        builder.dateTime(model.getDateTime() != null ? model.getDateTime() : owm.getDateTime())
                .date(model.getDate() != null ? model.getDate() : owm.getDate())
                .temp(model.getTemp())
                .tempMin(model.getTempMin())
                .tempMax(model.getTempMax())
                .feelsLike(model.getFeelsLike())
                .windDirection(model.getWindDirection())
                .windSpeed(model.getWindSpeed())
                .precipitationAmount(model.getPrecipitationAmount())
                .snowAmount(model.getSnowAmount())
                .precipitationChance(model.getPrecipitationChance())
                // supplement from OWM
                .condition(owm.getCondition())
                .icon(owm.getIcon())
                .humidity(owm.getHumidity())
                .pressure(owm.getPressure())
                .visibility(owm.getVisibility())
                .cloudCover(owm.getCloudCover())
                .build();

        return builder.build();
    }
}
