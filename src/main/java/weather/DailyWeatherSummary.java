package weather;

import java.time.LocalDate;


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


    public DailyWeatherSummary(LocalDate date, double minTemp, double maxTemp, double totalRain, double totalSnow,
                               double averageHumidity, double averagePressure, String dominantCondition, String dominantIcon, double averageWindSpeed) {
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
    }

    public LocalDate getDate() { return date; }
    public double getMinTemp() { return minTemp; }
    public double getMaxTemp() { return maxTemp; }
    public double getTotalRain() { return totalRain; }
    public double getTotalSnow() { return totalSnow; }
    public double getAverageHumidity() { return averageHumidity; }
    public double getAveragePressure() { return averagePressure; }
    public String getDominantCondition() { return dominantCondition; }
    public String getDominantIcon() { return dominantIcon; }
    public double getAverageWindSpeed() { return averageWindSpeed; }

    @Override
    public String toString() {
        return String.format(
                "Summary for %s: Temp(%.1f°C/%.1f°C), Condition: %s, Rain: %.1fmm",
                date, minTemp, maxTemp, dominantCondition, totalRain
        );
    }
}
