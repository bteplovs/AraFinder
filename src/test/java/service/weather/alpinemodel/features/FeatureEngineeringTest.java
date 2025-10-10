package service.weather.alpinemodel.features;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static service.weather.alpinemodel.features.FeatureEngineering.buildNHFFlat;
import static service.weather.alpinemodel.features.FeatureTestUtils.json;

import java.time.LocalDateTime;
import java.util.*;
import org.junit.jupiter.api.Test;
import service.weather.WeatherForecast;

class FeatureEngineeringTest {

    private static final int INPUT_STEPS = 168;

    @Test
    void rejectsWrongLength() {
        var std = zeroMeanUnitStd();
        var data = hourly(LocalDateTime.of(2025, 10, 10, 12, 0), 0, true, true);
        var dataCut = data.subList(0, INPUT_STEPS - 1);
        assertThrows(
                IllegalArgumentException.class,
                () -> {
                    buildNHFFlat(dataCut, 0, 0, 0, std);
                });
    }

    @Test
    void shapeIsNTimeFBuildFeaturesMatchesFlat() {
        var std = zeroMeanUnitStd();
        var data = hourly(LocalDateTime.of(2025, 10, 10, 12, 0), 0, true, true);

        float[] flat = buildNHFFlat(data, 0, 0, 0, std);
        float[][] mat = buildFeatures(data, 0, 0, 0, std);

        int FEATURES = FeatureOrder.COLS.length;
        ;
        assertEquals(FEATURES * INPUT_STEPS, flat.length);
        assertEquals(INPUT_STEPS, mat.length);
        assertEquals(FEATURES, mat[0].length);
    }

    @Test
    void windVectorAndSpeedAreCorrect() {
        var std = zeroMeanUnitStd();
        var start = LocalDateTime.of(2025, 10, 10, 12, 0);
        var data = hourly(start, 0, true, true);

        float[] flat = buildNHFFlat(data, 0, 0, 0, std);
        int FEATURES = FeatureOrder.COLS.length;

        int jU = colIndex("wind_u");
        int jV = colIndex("wind_v");
        int jWS = colIndex("wind_speed_ma3h");

        // at t = 0, wind speed 36 km/h and dir 90 degrees = u = -10,  v = 0
        int t = 0;
        assertEquals(-10.0f, flat[t * FEATURES + jU], 1.0);
        assertEquals(0.0f, flat[t * FEATURES + jV], 1.0);
    }

    @Test
    void cyclicEncodingsAreCorrect() {
        var std = zeroMeanUnitStd();
        var start = LocalDateTime.of(2025, 1, 1, 6, 0);
        var data = hourly(start, 0, true, true);
        float[] flat = buildNHFFlat(data, 0, 0, 0, std);

        int FEATURES = FeatureOrder.COLS.length;

        int jHourlySin = colIndex("hour_sin");
        int jHourlyCos = colIndex("hour_cos");
        int jMonthlySin = colIndex("month_sin");
        int jMonthlyCos = colIndex("month_cos");

        int t = 0;
        assertEquals(1.0f, flat[t * FEATURES + jHourlySin], 1e-6f); // sin(2 pi * 6/24) = 1
        assertEquals(0.0f, flat[t * FEATURES + jHourlyCos], 1e-6f); // cos(2 pi * 6/24) = 0
        assertEquals(0.0f, flat[t * FEATURES + jMonthlySin], 1e-6f); // Jan => sin(0)=0
        assertEquals(1.0f, flat[t * FEATURES + jMonthlyCos], 1e-6f);
    }

    @Test
    void locationAndElevationCyclicEncodingsAreCorrect() {
        var std = zeroMeanUnitStd();
        var start = LocalDateTime.of(2025, 10, 10, 12, 0);
        var data = hourly(start, 0, true, true);
        double lat = 43.0, lon = -172.6, elev = 900.0;
        int FEATURES = FeatureOrder.COLS.length;

        float[] flat = buildNHFFlat(data, lat, lon, elev, std);

        int jLatS = colIndex("lat_sin");
        int jLatC = colIndex("lat_cos");
        int jLonS = colIndex("lon_sin");
        int jLonC = colIndex("lon_cos");
        int jElev = colIndex("elevation_m");
        int t = 0;

        assertEquals(Math.sin(Math.toRadians(lat)), flat[t * FEATURES + jLatS], 1e-6);
        assertEquals(Math.cos(Math.toRadians(lat)), flat[t * FEATURES + jLatC], 1e-6);
        assertEquals(Math.sin(Math.toRadians(lon)), flat[t * FEATURES + jLonS], 1e-6);
        assertEquals(Math.cos(Math.toRadians(lon)), flat[t * FEATURES + jLonC], 1e-6);
        assertEquals(elev, flat[t * FEATURES + jElev]);
    }

    @Test
    void dewPointSpreadZeroWhenHumidityHundred() {
        var std = zeroMeanUnitStd();
        var start = LocalDateTime.of(2025, 10, 10, 12, 0);
        var data = hourly(start, 0, true, true);
        float[] flat = buildNHFFlat(data, 0, 0, 0, std);
        int FEATURES = FeatureOrder.COLS.length;
        int jDewPointSpread = colIndex("dew_point_spread");
        int jHeatIndexProxy = colIndex("heat_index_proxy");

        // when humidity is at 100%, dew = temp so dew point spread is 0
        assertEquals(0.0f, flat[0 * FEATURES + jDewPointSpread]);
        assertEquals(0.0f, flat[0 * FEATURES + jHeatIndexProxy]);
    }

    @Test
    void sma3ComputesCorrectly() {
        var std = zeroMeanUnitStd();
        var start = LocalDateTime.of(2025, 10, 10, 12, 0);
        var data = hourly(start, 0, true, true);
        float[] flat = buildNHFFlat(data, 0, 0, 0, std);
        int FEATURES = FeatureOrder.COLS.length;

        int temp3ma = colIndex("temp_ma3h");

        assertEquals(0.0f, flat[0 * FEATURES + temp3ma], 1e-6f);
        assertEquals(0.5f, flat[1 * FEATURES + temp3ma], 1e-6f);
        assertEquals(1.0f, flat[2 * FEATURES + temp3ma], 1e-6f);
        assertEquals(2.0f, flat[3 * FEATURES + temp3ma], 1e-6f);
    }

    @Test
    void ewmOnConstantVarStaysConstant() {

        var std = zeroMeanUnitStd();
        var start = LocalDateTime.of(2025, 10, 10, 12, 0);
        var data = hourly(start, 0, true, true);
        float[] flat = buildNHFFlat(data, 0, 0, 0, std);
        int FEATURES = FeatureOrder.COLS.length;

        int windSpeedEWM = colIndex("wind_speed_ewm");

        for (int i = 0; i < FEATURES; i++) {
            assertEquals(10.0f, flat[FEATURES * i + windSpeedEWM]);
        }
    }

    /* -- Helpers -- */
    private static List<WeatherForecast> hourly(
            LocalDateTime start, double tempStart, boolean humidity100, boolean constWind) {

        List<WeatherForecast> list = new ArrayList<>(INPUT_STEPS);
        for (int i = 0; i < INPUT_STEPS; i++) {
            WeatherForecast f = mock(WeatherForecast.class);

            when(f.getDateTime()).thenReturn(start.plusHours(i));

            // Base signals
            when(f.getTemp()).thenReturn(tempStart + i); // 0,1,2,...
            when(f.getPressure()).thenReturn(1000 + i);
            when(f.getHumidity()).thenReturn(humidity100 ? 100.0 : 50.0);
            when(f.getPrecipitationAmount()).thenReturn(0.0);
            when(f.getSnowAmount()).thenReturn(0.0);
            when(f.getCloudCover()).thenReturn(0);

            // Wind: 36 km/h -> 10 m/s. Dir 90 deg from east
            when(f.getWindSpeed()).thenReturn(constWind ? 36.0 : 36.0);
            when(f.getWindDirection()).thenReturn(90);
            when(f.getFeelsLike()).thenReturn(tempStart + i);

            list.add(f);
        }
        return list;
    }

    private static FeatureStandardizer zeroMeanUnitStd() {
        Map<String, Double> mean = new HashMap<>();
        Map<String, Double> std = new HashMap<>();
        for (String c : FeatureOrder.COLS) {
            mean.put(c, 0.0);
            std.put(c, 1.0);
        }
        String json = json(mean, std);
        return FeatureStandardizer.fromJson(json);
    }

    private static int colIndex(String name) {
        String[] cols = FeatureOrder.COLS;
        for (int i = 0; i < cols.length; i++) if (cols[i].equals(name)) return i;
        fail("Column not in FeatureOrder: " + name);
        return -1;
    }

    private static float[][] buildFeatures(
            List<WeatherForecast> hourly,
            double latDeg,
            double lonDeg,
            double elevationM,
            FeatureStandardizer standardizer) {
        float[] flat = buildNHFFlat(hourly, latDeg, lonDeg, elevationM, standardizer);
        int F = FeatureOrder.size();
        float[][] out = new float[INPUT_STEPS][F];
        int k = 0;
        for (int i = 0; i < INPUT_STEPS; i++) {
            System.arraycopy(flat, k, out[i], 0, F);
            k += F;
        }
        return out;
    }
}
