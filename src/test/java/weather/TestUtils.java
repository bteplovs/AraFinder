package weather;

public class TestUtils {

    /**
     * Provides a sample JSON response mimicking the OpenWeatherMap 5-day forecast API.
     * Contains two days of data, with the entry closest to noon selected for parsing on each day.
     *
     * @return A string containing a valid JSON response.
     */
    public static String validJSONResponse() {
        return """
        {
          "cod": "200",
          "message": 0,
          "cnt": 4,
          "list": [
            {
              "dt": 1757755200, "dt_txt": "2025-09-12 12:00:00",
              "main": { "temp": 15.1, "feels_like": 14.5, "humidity": 80 },
              "weather": [ { "description": "light rain", "icon": "10d" } ],
              "wind": { "speed": 3.5 },
              "rain": { "3h": 1.2 },
              "pop": 0.9
            },
            {
              "dt": 1757766000, "dt_txt": "2025-09-12 15:00:00",
              "main": { "temp": 16.0, "feels_like": 15.8, "humidity": 75 },
              "weather": [ { "description": "scattered clouds", "icon": "03d" } ],
              "wind": { "speed": 4.0 },
              "pop": 0.2
            },
            {
              "dt": 1757838000, "dt_txt": "2025-09-13 11:00:00",
              "main": { "temp": 17.5, "feels_like": 16.9, "humidity": 65 },
              "weather": [ { "description": "clear sky", "icon": "01d" } ],
              "wind": { "speed": 2.1 },
              "pop": 0.0
            },
             {
              "dt": 1757841600, "dt_txt": "2025-09-13 12:00:00",
              "main": { "temp": 18.2, "feels_like": 17.8, "humidity": 60 },
              "weather": [ { "description": "sunny", "icon": "01d" } ],
              "wind": { "speed": 2.5 },
              "rain": null,
              "pop": 0.05
            }
          ],
          "city": {
            "name": "Testville"
          }
        }
        """;
    }
}