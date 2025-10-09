package service.weather.alpinemodel.features;

import static java.lang.Math.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import service.weather.WeatherForecast;

/**
 * The purpose of this class is to take the Historical Weather API call from {@link service.weather.OpenWeatherMapClient}
 * and build the feature set that {@code alpine_weather.onnx} was trained on to then be passed in for inference.
 */
public class FeatureEngineering {

    private FeatureEngineering() {}

    private static final double EWM_ALPHA = 0.3;
    private static final int MA3 = 3, MA6 = 6, MA24 = 24, N = 168;

    public static float[][] buildFeatures(
            List<WeatherForecast> hourly,
            double latDeg,
            double lonDeg,
            double elevationM,
            FeatureStandardizer standardizer) {
        float[] flat = buildNHFFlat(hourly, latDeg, lonDeg, elevationM, standardizer);
        int F = FeatureOrder.size();
        float[][] out = new float[N][F];
        int k = 0;
        for (int i = 0; i < N; i++) {
            System.arraycopy(flat, k, out[i], 0, F);
            k += F;
        }
        return out;
    }

    public static float[] buildNHFFlat(
            List<WeatherForecast> hourly,
            double latDeg,
            double lonDeg,
            double elevationM,
            FeatureStandardizer standardizer) {

        if (hourly.size() != N) {
            throw new IllegalArgumentException("Invalid number of hourly forecasts, must be 168");
        }

        /* -- Base Features Array Initialisation -- */

        double[] temp = new double[N],
                dew = new double[N],
                pres = new double[N],
                rh = new double[N];
        double[] clouds = new double[N], rain = new double[N], snow = new double[N];
        double[] windU = new double[N], windV = new double[N], windSpd = new double[N];
        double[] heatIdx = new double[N];
        double[] hourSin = new double[N],
                hourCos = new double[N],
                monthSin = new double[N],
                monthCos = new double[N];
        double[] latSin = new double[N],
                latCos = new double[N],
                lonSin = new double[N],
                lonCos = new double[N];
        double[] dewSpread = new double[N];
        double[] elev = new double[N];

        /* -- Cyclically Encoded Features Location-Based Features -- */
        final double latR = toRadians(latDeg), lonR = toRadians(lonDeg);
        final double TWO_PI = PI * 2;

        Arrays.fill(latSin, sin(latR));
        Arrays.fill(latCos, cos(latR));
        Arrays.fill(lonSin, sin(lonR));
        Arrays.fill(lonCos, cos(lonR));
        Arrays.fill(elev, elevationM);

        for (int i = 0; i < N; i++) {

            WeatherForecast forecast = hourly.get(i);
            LocalDateTime time = forecast.getDateTime();

            temp[i] = forecast.getTemp();
            pres[i] = forecast.getPressure();
            rh[i] = clamp100(forecast.getHumidity());
            rain[i] = forecast.getPrecipitationAmount();
            snow[i] = forecast.getSnowAmount();
            clouds[i] = forecast.getCloudCover();

            /* -- Wind Vectorisation -- */
            double kmh = Math.max(0.0, forecast.getWindSpeed());
            double ms = kmh / 3.6;
            windSpd[i] = ms;

            int dir = ((forecast.getWindDirection() % 360) + 360) % 360;
            double th = toRadians(dir);
            windU[i] = -ms * sin(th);
            windV[i] = -ms * cos(th);

            /* -- Derived Features -- */
            dew[i] = dewPointCelsius(temp[i], rh[i]);
            dewSpread[i] = temp[i] - dew[i];


            /* -- Cyclic Encoding for Time-Based Parameters -- */
            int h = time.getHour(), m = time.getMonthValue();
            hourSin[i] = sin(TWO_PI * h / 24.0);
            hourCos[i] = cos(TWO_PI * h / 24.0);
            monthSin[i] = sin(TWO_PI * (m - 1) / 12.0);
            monthCos[i] = cos(TWO_PI * (m - 1) / 12.0);
        }

        double heatIdxNeutral = standardizer.meanOf("heat_index_proxy");
        Arrays.fill(heatIdx, heatIdxNeutral);

        /* -- Rolling Moving Averages & Exponentially Weight Means -- */
        double[] temp_ma3 = sma(temp, MA3),
                temp_ma6 = sma(temp, MA6),
                temp_ma24 = sma(temp, MA24),
                temp_ewm = ewm(temp, EWM_ALPHA);
        double[] dew_ma3 = sma(dew, MA3),
                dew_ma6 = sma(dew, MA6),
                dew_ma24 = sma(dew, MA24),
                dew_ewm = ewm(dew, EWM_ALPHA);
        double[] pr_ma3 = sma(pres, MA3),
                pr_ma6 = sma(pres, MA6),
                pr_ma24 = sma(pres, MA24),
                pr_ewm = ewm(pres, EWM_ALPHA);
        double[] rh_ma3 = sma(rh, MA3),
                rh_ma6 = sma(rh, MA6),
                rh_ma24 = sma(rh, MA24),
                rh_ewm = ewm(rh, EWM_ALPHA);
        double[] ws_ma3 = sma(windSpd, MA3),
                ws_ma6 = sma(windSpd, MA6),
                ws_ma24 = sma(windSpd, MA24),
                ws_ewm = ewm(windSpd, EWM_ALPHA);
        double[] r_ma3 = sma(rain, MA3),
                r_ma6 = sma(rain, MA6),
                r_ma24 = sma(rain, MA24),
                r_ewm = ewm(rain, EWM_ALPHA);
        double[] s_ma3 = sma(snow, MA3),
                s_ma6 = sma(snow, MA6),
                s_ma24 = sma(snow, MA24),
                s_ewm = ewm(snow, EWM_ALPHA);

        /* -- Map Binder -- */
        Map<String, double[]> bind =
                Map.ofEntries(
                        Map.entry("temp", temp),
                        Map.entry("dew_point", dew),
                        Map.entry("pressure", pres),
                        Map.entry("humidity", rh),
                        Map.entry("clouds_all", clouds),
                        Map.entry("rain_1h", rain),
                        Map.entry("snow_1h", snow),
                        Map.entry("elevation_m", elev),
                        Map.entry("wind_u", windU),
                        Map.entry("wind_v", windV),
                        Map.entry("heat_index_proxy", heatIdx),
                        Map.entry("temp_ma3h", temp_ma3),
                        Map.entry("temp_ma6h", temp_ma6),
                        Map.entry("temp_ma24h", temp_ma24),
                        Map.entry("temp_ewm", temp_ewm),
                        Map.entry("dew_point_ma3h", dew_ma3),
                        Map.entry("dew_point_ma6h", dew_ma6),
                        Map.entry("dew_point_ma24h", dew_ma24),
                        Map.entry("dew_point_ewm", dew_ewm),
                        Map.entry("pressure_ma3h", pr_ma3),
                        Map.entry("pressure_ma6h", pr_ma6),
                        Map.entry("pressure_ma24h", pr_ma24),
                        Map.entry("pressure_ewm", pr_ewm),
                        Map.entry("humidity_ma3h", rh_ma3),
                        Map.entry("humidity_ma6h", rh_ma6),
                        Map.entry("humidity_ma24h", rh_ma24),
                        Map.entry("humidity_ewm", rh_ewm),
                        Map.entry("wind_speed_ma3h", ws_ma3),
                        Map.entry("wind_speed_ma6h", ws_ma6),
                        Map.entry("wind_speed_ma24h", ws_ma24),
                        Map.entry("wind_speed_ewm", ws_ewm),
                        Map.entry("rain_1h_ma3h", r_ma3),
                        Map.entry("rain_1h_ma6h", r_ma6),
                        Map.entry("rain_1h_ma24h", r_ma24),
                        Map.entry("rain_1h_ewm", r_ewm),
                        Map.entry("snow_1h_ma3h", s_ma3),
                        Map.entry("snow_1h_ma6h", s_ma6),
                        Map.entry("snow_1h_ma24h", s_ma24),
                        Map.entry("snow_1h_ewm", s_ewm),
                        Map.entry("hour_sin", hourSin),
                        Map.entry("hour_cos", hourCos),
                        Map.entry("month_sin", monthSin),
                        Map.entry("month_cos", monthCos),
                        Map.entry("lat_sin", latSin),
                        Map.entry("lat_cos", latCos),
                        Map.entry("lon_sin", lonSin),
                        Map.entry("lon_cos", lonCos),
                        Map.entry("dew_point_spread", dewSpread));

        /* -- Uses the bind function to bind a column to a column in feature order -- */
        String[] cols = FeatureOrder.COLS;
        int F = cols.length;
        double[][] col = new double[F][];
        for (int j = 0; j < F; j++) {
            double[] a = bind.get(cols[j]);
            if (a == null) {
                throw new IllegalStateException("Bind returned null for column " + cols[j]);
            }
            col[j] = a;
        }

        double[] mu = new double[F], sd = new double[F];
        boolean[] noScale = new boolean[F];
        for (int j = 0; j < F; j++) {
            noScale[j] = FeatureOrder.NO_SCALE.contains(cols[j]);
            if (noScale[j]) {
                mu[j] = 0.0;
                sd[j] = 1.0;
            } else {
                mu[j] = standardizer.meanOf(cols[j]);
                double s = standardizer.stdOf(cols[j]);
                sd[j] = (s == 0.0 ? 1.0 : s);
            }
        }

        // --- write flat NHF ---
        float[] out = new float[N * F];
        int k = 0;
        for (int t = 0; t < N; t++) {
            for (int j = 0; j < F; j++) {
                double v = col[j][t];
                out[k++] = (float) ((v - mu[j]) / sd[j]);
            }
        }
        return out;
    }

    /**
     * Because Java is so awesome and doesn't have library similar to NumPy we require an sma function for creating the
     * derived simple moving average values
     *
     * @param x the column converted to SWM
     * @param w the number of periods the SMA covers
     * @return column converted to SMA of w periods
     */
    private static double[] sma(double[] x, int w) {
        int n = x.length;
        double[] y = new double[n];
        double sum = 0;
        for (int i = 0; i < n; i++) {
            sum += x[i];
            if (i >= w) sum -= x[i - w];
            y[i] = sum / Math.min(i + 1, w);
        }
        return y;
    }

    /**
     * Because again, Java is so awesome! and doesn't have library similar to NumPy we require an ewm function for creating the
     * derived Exponentially Weighted Mean values
     *
     * @param x the column converted to EWM
     * @param alpha the alpha value
     * @return column converted to EWM
     */
    private static double[] ewm(double[] x, double alpha) {
        int n = x.length;
        double[] y = new double[n];
        if (n == 0) return y;
        y[0] = x[0];
        for (int i = 1; i < n; i++) y[i] = alpha * x[i] + (1 - alpha) * y[i - 1];
        return y;
    }

    /**
     * Converts a dew point value to celsius
     * @param T the temperature
     * @param RHpct relative humidity percentage
     * @return a value converted to dew point
     */
    private static double dewPointCelsius(double T, double RHpct) {
        double RH = max(1e-6, min(100.0, RHpct)) / 100.0;
        double a = 17.625, b = 243.04;
        double gamma = (a * T) / (b + T) + log(RH);
        return (b * gamma) / (a - gamma);
    }

    /**
     * Used for clamping % based values within 100 - A validation function
     * @param v the variable to validate
     */
    private static double clamp100(double v) {
        return v < 0 ? 0 : (v > 100 ? 100 : v);
    }
}
