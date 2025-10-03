package service.weather;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * Data Transfer Object (DTO) for deserializing the JSON response from the OpenWeatherMap Historical API
 * <p>
 * This class and its nested static classes map to the structure of the JSON
 * @see <a> https://openweathermap.org/history </a>
 */
public class OneHourIntervalWeatherDTO {

    public String cod;
    public int message;

    public List<HourlyDatum> list;

    public static class HourlyDatum {
        public long dt;
        public Main main;
        public List<Weather> weather;
        public Wind wind;
        public Clouds clouds;
        public Rain rain;
        public Snow snow;
        public int visibility;
    }

    public static class Main {
        public double temp;
        public double feels_like;
        public double pressure;
        public double humidity;
        public double temp_min;
        public double temp_max;
    }

    public static class Wind {
        public double speed;
        public int deg;
    }

    public static class Clouds {
        public int all;
    }

    public static class Weather {
        public int id;
        public String main;
        public String description;
        public String icon;
    }

    public static class Rain {
        @SerializedName("1h")
        public Double oneHour;
        @SerializedName("3h")
        public Double threeHour;
    }

    public static class Snow {
        @SerializedName("1h")
        public Double oneHour;
        @SerializedName("3h")
        public Double threeHour;
    }

    public static class Coord {
        public double lat;
        public double lon;
    }
}
