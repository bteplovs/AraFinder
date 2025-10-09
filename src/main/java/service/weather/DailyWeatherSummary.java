package service.weather;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Represents an aggregated Weather Summary for a single day
 *
 * This is produced by {@link ForecastAnalyser} or {@link WeatherService} by grouping multiple three-hour {@link WeatherForecast}
 * intervals into a single per-day summary. The purpose of this is for summarising daily weather data for user readability.
 * It provides both statistical aggregates (min/max/average) and categorical summaries (dominant condition.)
 */
public final class DailyWeatherSummary {

    private final LocalDate date;
    private final double minTemp;
    private final double maxTemp;
    private final double totalRain;
    private final double totalSnow;
    private final double averageHumidity;
    private final double averagePressure;
    private final String dominantCondition;
    private final String dominantIcon;
    private final double averageWindSpeed;
    private final int averageWindDirection;
    private final List<WeatherForecast> intervals;
    private final double visibility;
    private final LocalDateTime sunrise;
    private final LocalDateTime sunset;

    private DailyWeatherSummary(Builder builder) {
        this.date = builder.date;
        this.minTemp = builder.minTemp;
        this.maxTemp = builder.maxTemp;
        this.totalRain = builder.totalRain;
        this.totalSnow = builder.totalSnow;
        this.averageHumidity = builder.averageHumidity;
        this.averagePressure = builder.averagePressure;
        this.dominantCondition = builder.dominantCondition;
        this.dominantIcon = builder.dominantIcon;
        this.averageWindSpeed = builder.averageWindSpeed;
        this.averageWindDirection = builder.averageWindDirection;
        this.intervals = builder.intervals;
        this.visibility = builder.visibility;
        this.sunrise = builder.sunrise;
        this.sunset = builder.sunset;
    }

    public static class Builder {
        private LocalDate date;
        private double minTemp;
        private double maxTemp;
        private double totalRain;
        private double totalSnow;
        private double averageHumidity;
        private double averagePressure;
        private String dominantCondition;
        private String dominantIcon;
        private double averageWindSpeed;
        private int averageWindDirection;
        private List<WeatherForecast> intervals;
        private double visibility;
        private LocalDateTime sunrise;
        private LocalDateTime sunset;

        public Builder date(LocalDate date) {
            this.date = date;
            return this;
        }

        public Builder minTemp(double minTemp) {
            this.minTemp = minTemp;
            return this;
        }

        public Builder maxTemp(double maxTemp) {
            this.maxTemp = maxTemp;
            return this;
        }

        public Builder totalRain(double totalRain) {
            this.totalRain = totalRain;
            return this;
        }

        public Builder totalSnow(double totalSnow) {
            this.totalSnow = totalSnow;
            return this;
        }

        public Builder averageHumidity(double averageHumidity) {
            this.averageHumidity = averageHumidity;
            return this;
        }

        public Builder averagePressure(double averagePressure) {
            this.averagePressure = averagePressure;
            return this;
        }

        public Builder dominantCondition(String dominantCondition) {
            this.dominantCondition = dominantCondition;
            return this;
        }

        public Builder dominantIcon(String dominantIcon) {
            this.dominantIcon = dominantIcon;
            return this;
        }

        public Builder averageWindSpeed(double averageWindSpeed) {
            this.averageWindSpeed = averageWindSpeed;
            return this;
        }

        public Builder averageWindDirection(int averageWindDirection) {
            this.averageWindDirection = averageWindDirection;
            return this;
        }

        public Builder intervals(List<WeatherForecast> intervals) {
            this.intervals = intervals;
            return this;
        }

        public Builder visibility(double visibility) {
            this.visibility = visibility;
            return this;
        }

        public Builder sunrise(LocalDateTime sunrise) {
            this.sunrise = sunrise;
            return this;
        }

        public Builder sunset(LocalDateTime sunset) {
            this.sunset = sunset;
            return this;
        }

        public DailyWeatherSummary build() {
            return new DailyWeatherSummary(this);
        }
    }

    public LocalDate getDate() {
        return date;
    }

    public double getMinTemp() {
        return minTemp;
    }

    public double getMaxTemp() {
        return maxTemp;
    }

    public double getTotalRain() {
        return totalRain;
    }

    public double getTotalSnow() {
        return totalSnow;
    }

    public double getAverageHumidity() {
        return averageHumidity;
    }

    public double getAveragePressure() {
        return averagePressure;
    }

    public String getDominantCondition() {
        return dominantCondition;
    }

    public String getDominantIcon() {
        return dominantIcon;
    }

    public double getAverageWindSpeed() {
        return averageWindSpeed;
    }

    public int getAverageWindDirection() {
        return averageWindDirection;
    }

    public List<WeatherForecast> getIntervals() {
        return intervals;
    }

    public double getVisibility() {
        return visibility;
    }

    public LocalDateTime getSunrise() {
        return sunrise;
    }

    public LocalDateTime getSunset() {
        return sunset;
    }

    @Override
    public String toString() {
        return String.format(
                "Summary for %s: Temp(%.1f°C/%.1f°C), Condition: %s, Rain: %.1fmm",
                date, minTemp, maxTemp, dominantCondition, totalRain);
    }
}
