package service.weather;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represent a single weather interval
 * <p>
 * This is the lowest level weather unit and contains the unprocessed values directly from the API or the Model
 * <p>
 * Multiple {@link WeatherForecast} instances are aggregated by {@link ForecastAnalyser} into a {@link DailyWeatherSummary}
 */
public final class WeatherForecast {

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

    private WeatherForecast(Builder builder) {
        this.date = builder.date;
        this.dateTime = builder.dateTime;
        this.temp = builder.temp;
        this.tempMin = builder.tempMin;
        this.tempMax = builder.tempMax;
        this.feelsLike = builder.feelsLike;
        this.humidity = builder.humidity;
        this.pressure = builder.pressure;
        this.windSpeed = builder.windSpeed;
        this.windDirection = builder.windDirection;
        this.condition = builder.condition;
        this.icon = builder.icon;
        this.precipitationChance = builder.precipitationChance;
        this.precipitationAmount = builder.precipitationAmount;
        this.snowAmount = builder.snowAmount;
        this.cloudCover = builder.cloudCover;
        this.visibility = builder.visibility;
    }

    public static class Builder {
        private LocalDate date;
        private LocalDateTime dateTime;
        private double temp;
        private double tempMin;
        private double tempMax;
        private double feelsLike;
        private double humidity;
        private int pressure;
        private double windSpeed;
        private int windDirection;
        private String condition;
        private String icon;
        private double precipitationChance;
        private double precipitationAmount;
        private double snowAmount;
        private int cloudCover;
        private int visibility;

        public Builder date(LocalDate date) {
            this.date = date;
            return this;
        }

        public Builder dateTime(LocalDateTime dateTime) {
            this.dateTime = dateTime;
            return this;
        }

        public Builder temp(double temp) {
            this.temp = temp;
            return this;
        }

        public Builder tempMin(double tempMin) {
            this.tempMin = tempMin;
            return this;
        }

        public Builder tempMax(double tempMax) {
            this.tempMax = tempMax;
            return this;
        }

        public Builder feelsLike(double feelsLike) {
            this.feelsLike = feelsLike;
            return this;
        }

        public Builder humidity(double humidity) {
            this.humidity = humidity;
            return this;
        }

        public Builder pressure(int pressure) {
            this.pressure = pressure;
            return this;
        }

        public Builder windSpeed(double windSpeed) {
            this.windSpeed = windSpeed;
            return this;
        }

        public Builder windDirection(int windDirection) {
            this.windDirection = windDirection;
            return this;
        }

        public Builder condition(String condition) {
            this.condition = condition;
            return this;
        }

        public Builder icon(String icon) {
            this.icon = icon;
            return this;
        }

        public Builder precipitationChance(double precipitationChance) {
            this.precipitationChance = precipitationChance;
            return this;
        }

        public Builder precipitationAmount(double precipitationAmount) {
            this.precipitationAmount = precipitationAmount;
            return this;
        }

        public Builder snowAmount(double snowAmount) {
            this.snowAmount = snowAmount;
            return this;
        }

        public Builder cloudCover(int cloudCover) {
            this.cloudCover = cloudCover;
            return this;
        }

        public Builder visibility(int visibility) {
            this.visibility = visibility;
            return this;
        }

        public WeatherForecast build() {
            return new WeatherForecast(this);
        }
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
