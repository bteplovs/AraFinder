package service.weather.alpinemodel.features;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import service.weather.WeatherForecast;

/**
 * Maps our Alpine Model's output ([48 * 8]) to a list of 48 {@link WeatherForecast} objects:
 * Outputs per step:
 * <p>
 * 0 = temp, 1 = wind_u, 2 = wind_v, 3 = wind_speed
 * 4 = rain_probability, 5 = rain_magnitude, 6 = snow_probability, 7 = snow_magnitude
 * <p>
 * Responsible for the following conversions:
 * <p>
 * rain/snow probability: sigmoid(logit) * 100 (0 - 100%)
 * rain/snow magnitude: expm1(log1p_mm), (clamped to >= 0)
 * wind speed: m/s to km/h
 * wind vector recomposition (from wind_u and wind_v)
 */
public class ModelForecastMapper {

    private static final int IDX_TEMP = 0;
    private static final int IDX_WIND_U = 1;
    private static final int IDX_WIND_V = 2;
    private static final int IDX_WIND_SPEED = 3;
    private static final int IDX_RAIN_PROB = 4;
    private static final int IDX_RAIN_MAGNITUDE = 5;
    private static final int IDX_SNOW_PROB = 6;
    private static final int IDX_SNOW_MAGNITUDE = 7;

    private static final int STEPS = 48;
    private static final int FEATURES = 8;

    private static final ZoneId NZ = ZoneId.of("Pacific/Auckland");

    private ModelForecastMapper() {}

    public static List<WeatherForecast> toForecast(
            float[] flat, Clock clock, FeatureStandardizer scaler) {

        if (flat.length != STEPS * FEATURES) {
            throw new IllegalArgumentException("flat.length != STEPS * FEATURES");
        }

        List<WeatherForecast> out = new ArrayList<>();

        double muT = scaler.meanOf("temp"), sdT = scaler.stdOf("temp");
        double muU = scaler.meanOf("wind_u"), sdU = scaler.stdOf("wind_u");
        double muV = scaler.meanOf("wind_v"), sdV = scaler.stdOf("wind_v");

        LocalDateTime start = LocalDateTime.now(clock).truncatedTo(ChronoUnit.HOURS);

        for (int i = 0; i < STEPS; i++) {

            int j = i * FEATURES;
            LocalDateTime time = start.plusHours(i);

            double tempC = flat[j + 0] * sdT + muT;
            double u_ms = flat[j + 1] * sdU + muU;
            double v_ms = flat[j + 2] * sdV + muV;

            double windKmh = Math.hypot(v_ms, u_ms) * 3.6;
            int windDirDeg = vectorCompsToDegrees(u_ms, v_ms);

            double rainProb = sigmoid(flat[j + IDX_RAIN_PROB]);
            double snowProb = sigmoid(flat[j + IDX_SNOW_PROB]);
            double rainMm = Math.max(0.0, Math.expm1(flat[j + IDX_RAIN_MAGNITUDE]));
            double snowMm = Math.max(0.0, Math.expm1(flat[j + IDX_SNOW_MAGNITUDE]));
            double precipPct = Math.max(rainProb, snowProb) * 100;

            /* -- Lightweight condition logic -- */
            String icon;
            String condition;

            if (snowProb > 0.5 && snowProb >= rainProb) {
                icon = "13d";
                condition = "snow";
            } else if (rainProb > 0.5) {
                icon = "10d";
                condition = "rain";
            } else {
                icon = "01d";
                condition = "clear";
            }

            WeatherForecast weatherForecast =
                    new WeatherForecast.Builder()
                            .date(time.toLocalDate())
                            .dateTime(time.atZone(NZ).toLocalDateTime())
                            .temp(tempC)
                            .tempMin(tempC) // model doesn’t output min/max
                            .tempMax(tempC)
                            .feelsLike(tempC) // no separate feels-like from model
                            .humidity(Double.NaN) // not predicted by model
                            .pressure(-1) // not predicted by model
                            .windSpeed(windKmh)
                            .windDirection(windDirDeg)
                            .condition("model:" + condition)
                            .icon(icon)
                            .precipitationChance(precipPct)
                            .precipitationAmount(rainMm)
                            .snowAmount(snowMm)
                            .cloudCover(0)
                            .visibility(10000) // these fields won't make it to front end
                            .build();

            out.add(weatherForecast);
        }
        return out;
    }

    private static double sigmoid(double x) {
        if (x >= 0) {
            double z = Math.exp(-x);
            return 1.0 / (1.0 + z);
        } else {
            double z = Math.exp(x);
            return 1.0 / (1.0 + z);
        }
    }

    private static int vectorCompsToDegrees(double windU, double windV) {
        double theta = Math.atan2(-windU, -windV);
        double deg = Math.toDegrees(theta);

        deg = (deg % 360 + 360) % 360;
        return (int) Math.round(deg);
    }
}
