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
              "dt": 1757755200, "dt_txt": "2025-09-12 12:00:00",
              "main": {
                "temp": 15.1,
                "feels_like": 14.5,
                "temp_min": 14.8,
                "temp_max": 15.4,
                "pressure": 1012,
                "humidity": 80
              },
              "weather": [
                {
                  "id": 500,
                  "main": "Rain",
                  "description": "light rain",
                  "icon": "10d"
                }
              ],
              "clouds": { "all": 75 },
              "wind": {
                "speed": 3.5,
                "deg": 210,
                "gust": 5.8
              },
              "visibility": 8000,
              "pop": 0.9,
              "rain": { "3h": 1.2 },
              "snow": null,
              "sys": { "pod": "d" }
            },
            {
              "dt": 1757841600, "dt_txt": "2025-09-13 12:00:00",
              "main": {
                "temp": 4.2,
                "feels_like": 1.1,
                "temp_min": 3.9,
                "temp_max": 5.0,
                "pressure": 1020,
                "humidity": 93
              },
              "weather": [
                {
                  "id": 600,
                  "main": "Snow",
                  "description": "light snow",
                  "icon": "13d"
                }
              ],
              "clouds": { "all": 100 },
              "wind": {
                "speed": 2.5,
                "deg": 330,
                "gust": 4.1
              },
              "visibility": 3000,
              "pop": 0.95,
              "rain": null,
              "snow": { "3h": 0.5 },
              "sys": { "pod": "d" }
            }
          ]
        }
        """;
    }
}