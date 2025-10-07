package service.weather.DTO;

import com.google.gson.annotations.SerializedName;
import org.apache.commons.math3.geometry.euclidean.oned.Interval;

import java.util.List;

/**
 * Data Transfer Object (DTO) for deserializing the JSON response from the OpenWeatherMap Historical API
 * <p>
 * This class and its nested static classes map to the structure of the JSON
 * @see <a> https://openweathermap.org/history </a>
 */
public class OneHourIntervalDTO {

    public String cod;
    public String message;
    @SerializedName("city_id")
    public long cityId;
    @SerializedName("calctime")
    public double calcTime;
    @SerializedName("cnt")
    public Integer count;

    public List<HourlyInterval> list;

    public static class HourlyInterval {
        public long dt;
        public Main main;
        public List<Weather> weather;
        public Wind wind;
        public Clouds clouds;
        public Rain rain;
        public Snow snow;
        public Integer visibility;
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
        public double humidity;

        @SerializedName("sea_level")
        public Double seaLevel;

        @SerializedName("grnd_level")
        public Double groundLevel;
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
}
