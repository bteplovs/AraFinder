package service.weather;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * Data Transfer Object (DTO) for deserializing the JSON response from the OpenWeatherMap Api
 * <p>
 * This class and its nested static classes map to the structure of the JSON
 * @see <a href="https://openweathermap.org/forecast5">OpenWeatherMap 5-Day Forecast API Documentation</a>
 */

public class WeatherDTO {

    public List<WeatherData> list;
    public City city;

    public static class WeatherData {
        @SerializedName("dt")
        public long dt;
        @SerializedName("dt_txt")
        public String dt_txt;
        public Main main;
        public List<Weather> weather;
        public Clouds clouds;
        public int visibility;
        public double pop;
        public Wind wind;
        public Rain rain;
        public Snow snow;
        public Sys sys;
    }

    public static class Main {
        public double temp;
        @SerializedName("feels_like")
        public double feelsLike;
        @SerializedName("temp_min")
        public double tempMin;
        @SerializedName("temp_max")
        public double tempMax;
        public int pressure;
        public int humidity;

    }
    public static class Weather {
        public int id;
        public String description;
        public String icon;
    }

    public static class Clouds {
        public int all;
    }

    public static class Wind {
        public double speed;
        public int deg;
        public double gust;     //TODO: implement gusting data
    }

    public static class Rain {
        @SerializedName("3h")
        public double threeHour;
    }

    public static class Snow {
        @SerializedName("3h")
        public double threeHour;
    }

    public static class Sys {
        public String pod;      //TODO: implement part of day
    }

    public static class City {
        public long sunrise;
        public long sunset;
    }
}
