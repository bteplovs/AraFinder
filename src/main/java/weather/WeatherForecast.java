package weather;

import java.time.LocalDate;

public class WeatherForecast {

    private final LocalDate date;
    private final double temp;
    private final double feelsLike;
    private final double humidity;
    private final double windSpeed;
    private final String condition;
    private final String icon;
    private final double precipitationChance;
    private final double precipitationAmount;

    public WeatherForecast(LocalDate date, double temp, double feelsLike, double humidity,
                           double windSpeed, String condition, String icon, double precipitationChance, double precipitationAmount) {
        this.date = date;
        this.temp = temp;
        this.feelsLike = feelsLike;
        this.humidity = humidity;
        this.windSpeed = windSpeed;
        this.condition = condition;
        this.icon = icon;
        this.precipitationChance = precipitationChance;
        this.precipitationAmount = precipitationAmount;
      ;
    }

    public LocalDate getDate() { return date; }
    public double getTemp() { return temp; }
    public double getFeelsLike() { return feelsLike; }
    public double getHumidity() { return humidity; }
    public double getWindSpeed() { return windSpeed; }
    public double getPrecipitationChance() { return precipitationChance; }
    public double getPrecipitationAmount() { return precipitationAmount; }
    public String getCondition() { return condition; }
    public String getIcon() { return icon; }


    @Override
    public String toString() {
        return String.format("Weather [%s: %.1fC, %s, %.0f%% chance of rain]", date, temp, condition, precipitationChance);
    }
}
