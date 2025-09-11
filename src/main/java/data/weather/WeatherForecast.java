package data.weather;

import java.time.LocalDate;

public class WeatherForecast {

    private final LocalDate date;
    private final double temp;
    private final double feelsLike;
    private final double pressure;
    private final double humidity;
    private final double windSpeed;
    private final double precipitationChance;
    private final double precipitationAmount;
    private final double visibility;
    private final String condition;
    private final String icon;

    public WeatherForecast(LocalDate date, double temp, double feelsLike, double pressure, double humidity,
                           double windSpeed, double precipitationChance, double precipitationAmount, double visibility,
                           String condition, String icon) {
        this.date = date;
        this.temp = temp;
        this.feelsLike = feelsLike;
        this.pressure = pressure;
        this.humidity = humidity;
        this.windSpeed = windSpeed;
        this.precipitationChance = precipitationChance;
        this.precipitationAmount = precipitationAmount;
        this.visibility = visibility;
        this.condition = condition;
        this.icon = icon;
    }

    public LocalDate getDate() { return date; }
    public double getTemp() { return temp; }
    public double getFeelsLike() { return feelsLike; }
    public double getPressure() { return pressure; }
    public double getHumidity() { return humidity; }
    public double getWindSpeed() { return windSpeed; }
    public double getPrecipitationChance() { return precipitationChance; }
    public double getPrecipitationAmount() { return precipitationAmount; }
    public double getVisibility() { return visibility; }
    public String getCondition() { return condition; }
    public String getIcon() { return icon; }


    @Override
    public String toString() {
        return String.format("Weather [%s: %.1fC, %s, %.0f%% chance of rain]", date, temp, condition, precipitationChance);
    }
}
