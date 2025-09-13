package weather;

public class TestUtils {

    /**
     * Provides a complete, sample JSON response mimicking the OpenWeatherMap API.
     * Includes all the new fields needed for comprehensive testing.
     *
     * @return A string containing a valid JSON response.
     */
    public static String validJSONResponse() {
        return """
                {
                  "cod": "200",
                  "list": [
                    {
                      "dt": 1757721600,
                      "dt_txt": "2025-09-13 12:00:00",
                      "main": { "temp": 4.2, "feels_like": 1.1, "temp_min": 3.9, "temp_max": 5.0, "pressure": 1020, "humidity": 93 },
                      "weather": [{ "description": "light snow", "icon": "13d" }],
                      "clouds": { "all": 100 },
                      "wind": { "speed": 2.5, "deg": 330, "gust": 4.1 },
                      "visibility": 3000,
                      "pop": 0.95,
                      "rain": null,
                      "snow": { "3h": 0.5 }
                    },
                    {
                      "dt": 1757808000,
                      "dt_txt": "2025-09-14 12:00:00",
                      "main": { "temp": 8.5, "feels_like": 7.2, "temp_min": 7.0, "temp_max": 9.0, "pressure": 1018, "humidity": 85 },
                      "weather": [{ "description": "scattered clouds", "icon": "03d" }],
                      "clouds": { "all": 40 },
                      "wind": { "speed": 3.1, "deg": 280, "gust": 5.0 },
                      "visibility": 10000,
                      "pop": 0.1,
                      "rain": null,
                      "snow": null
                    },
                    {
                      "dt": 1757894400,
                      "dt_txt": "2025-09-15 12:00:00",
                      "main": { "temp": 12.0, "feels_like": 11.5, "temp_min": 10.0, "temp_max": 13.0, "pressure": 1015, "humidity": 70 },
                      "weather": [{ "description": "clear sky", "icon": "01d" }],
                      "clouds": { "all": 0 },
                      "wind": { "speed": 1.5, "deg": 190, "gust": 2.5 },
                      "visibility": 10000,
                      "pop": 0.0,
                      "rain": null,
                      "snow": null
                    },
                    {
                      "dt": 1757980800,
                      "dt_txt": "2025-09-16 12:00:00",
                      "main": { "temp": 10.1, "feels_like": 9.0, "temp_min": 9.5, "temp_max": 11.0, "pressure": 1016, "humidity": 75 },
                      "weather": [{ "description": "broken clouds", "icon": "04d" }],
                      "clouds": { "all": 75 },
                      "wind": { "speed": 4.0, "deg": 210, "gust": 6.0 },
                      "visibility": 9000,
                      "pop": 0.2,
                      "rain": null,
                      "snow": null
                    },
                    {
                      "dt": 1758067200,
                      "dt_txt": "2025-09-17 12:00:00",
                      "main": { "temp": 7.8, "feels_like": 6.0, "temp_min": 7.0, "temp_max": 8.5, "pressure": 1019, "humidity": 80 },
                      "weather": [{ "description": "light rain", "icon": "10d" }],
                      "clouds": { "all": 90 },
                      "wind": { "speed": 3.2, "deg": 160, "gust": 5.5 },
                      "visibility": 8000,
                      "pop": 0.6,
                      "rain": { "3h": 0.8 },
                      "snow": null
                    }
                  ]
                }
                
        """;
    }
}