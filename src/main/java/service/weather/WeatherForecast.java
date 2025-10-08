package service.weather;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represent a single three-hour interval forecast returned by the OpenWeatherMap API.
 * <p>
 * This is the lowest level weather unit and contains the unprocessed values directly from the API
 * <p>
 * Multiple {@link WeatherForecast} instances are aggregated by {@link ForecastAnalyser} into a {@link DailyWeatherSummary}
 */
public class WeatherForecast {

    private final LocalDate date;
    private final LocalDateTime dateTime;
    private final double temp;
    private final double tempMin;
    private final double tempMax;
    private final double feelsLike;
    private final double humidity;
    private final int pressure;
    private final double windSpeed;
    private final int windDirection;
    private final String condition;
    private final String icon;
    private final double precipitationChance;
    private final double precipitationAmount;
    private final double snowAmount;
    private final int cloudCover;
    private final int visibility;

    public WeatherForecast(
            LocalDate date,
            LocalDateTime dateTime,
            double temp,
            double tempMin,
            double tempMax,
            double feelsLike,
            double humidity,
            int pressure,
            double windSpeed,
            int windDirection,
            String condition,
            String icon,
            double precipitationChance,
            double precipitationAmount,
            double snowAmount,
            int cloudCover,
            int visibility) {

        this.date = date;
        this.dateTime = dateTime;
        this.temp = temp;
        this.tempMin = tempMin;
        this.tempMax = tempMax;
        this.feelsLike = feelsLike;
        this.humidity = humidity;
        this.pressure = pressure;
        this.windSpeed = windSpeed;
        this.windDirection = windDirection;
        this.condition = condition;
        this.icon = icon;
        this.precipitationChance = precipitationChance;
        this.precipitationAmount = precipitationAmount;
        this.snowAmount = snowAmount;
        this.cloudCover = cloudCover;
        this.visibility = visibility;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public double getTemp() {
        return temp;
    }

    public double getTempMin() {
        return tempMin;
    }

    public double getTempMax() {
        return tempMax;
    }

    public double getFeelsLike() {
        return feelsLike;
    }

    public double getHumidity() {
        return humidity;
    }

    public int getPressure() {
        return pressure;
    }

    public double getWindSpeed() {
        return windSpeed;
    }

    public int getWindDirection() {
        return windDirection;
    }

    public String getCondition() {
        return condition;
    }

    public String getIcon() {
        return icon;
    }

    public double getPrecipitationChance() {
        return precipitationChance;
    }

    public double getPrecipitationAmount() {
        return precipitationAmount;
    }

    public double getSnowAmount() {
        return snowAmount;
    }

    public int getCloudCover() {
        return cloudCover;
    }

    public int getVisibility() {
        return visibility;
    }

    @Override
    public String toString() {
        return String.format(
                "Weather [%s: %.1fC, %s, %.0f%% chance of rain]",
                dateTime, temp, condition, precipitationChance);
    }
}
