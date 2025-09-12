package weather;

import com.google.gson.annotations.SerializedName;
import java.util.List;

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
        public Wind wind;
        public Rain rain;
        public double pop;
    }

    public static class Main {
        public double temp;
        @SerializedName("feels_like")
        public double feelsLike;
        public int humidity;
    }
    public static class Weather {
        public String description;
        public String icon;
    }

    public static class Clouds {
        public int all;
    }

    public static class Wind {
        public double speed;
    }

    public static class Rain {
        @SerializedName("3h")
        public double threeHour;
    }

    public static class City {
        public String name;

    }
}
