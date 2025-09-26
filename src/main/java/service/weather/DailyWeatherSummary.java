package service.weather;

import java.time.LocalDate;
import java.util.List;

public class DailyWeatherSummary {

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

    public DailyWeatherSummary(
            LocalDate date,
            double minTemp,
            double maxTemp,
            double totalRain,
            double totalSnow,
            double averageHumidity,
            double averagePressure,
            String dominantCondition,
            String dominantIcon,
            double averageWindSpeed,
            int averageWindDirection,
            List<WeatherForecast> intervals) {
        this.date = date;
        this.minTemp = minTemp;
        this.maxTemp = maxTemp;
        this.totalRain = totalRain;
        this.totalSnow = totalSnow;
        this.averageHumidity = averageHumidity;
        this.averagePressure = averagePressure;
        this.dominantCondition = dominantCondition;
        this.dominantIcon = dominantIcon;
        this.averageWindSpeed = averageWindSpeed;
        this.averageWindDirection = averageWindDirection;
        this.intervals = intervals;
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
    } // TODO: intended for use in dev 3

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

    @Override
    public String toString() {
        return String.format(
                "Summary for %s: Temp(%.1f°C/%.1f°C), Condition: %s, Rain: %.1fmm",
                date, minTemp, maxTemp, dominantCondition, totalRain);
    }
}
