package weather;

import java.util.List;

/**
 * Data Transfer Object
 */

public class WeatherDTO {

    public String cod;
    public int message;
    public int cnt;
    public List<WeatherData> list;
    public WeatherData.City city;

    public static class WeatherData {
        public long date;
        public Main main;
        public List<Weather> weather;
        public Clouds clouds;
        public Wind wind;
        public String dateText;

        public static class Main {
            public double temp;
            public double feelsLike;
            public double temp_min;
            public double temp_max;
            public int pressure;
            public int humidity;
        }

        public static class Weather {
            public int id;
            public String main;
            public String description;
            public String icon;
        }

        public static class Clouds {
            public int all;
        }

        public static class Wind {
            public double speed;
            public double deg;
        }

        public static class City {
            public double lat;
            public double lon;
        }
    }
}
