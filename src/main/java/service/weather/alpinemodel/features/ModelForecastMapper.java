package service.weather.alpinemodel.features;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import service.weather.WeatherForecast;

/**
 * This class transforms our Alpine Model's output (48 steps of 8 features) to a list of 48 {@link WeatherForecast} objects
 * to then be used as readable weather data in our UI.
 * From the model, we get the following outputs per step:
 * <p>
 * 0 = temp, 1 = wind_u, 2 = wind_v, 3 = wind_speed
 * 4 = rain_probability, 5 = rain_magnitude, 6 = snow_probability, 7 = snow_magnitude
 * <p>
 * This class is also responsible for the following conversions:
 * <p>
 * rain/snow probability: are converted from logits using the sigmoid function to percentages
 * rain/snow magnitude: are converted back to mm using expm1(log1p_mm)
 * wind speed: m/s to km/h
 * wind vector recomposition (from wind_u and wind_v) into degrees
 */
public class ModelForecastMapper {

    private static final int IDX_TEMP = 0;
    private static final int IDX_WIND_U = 1;
    private static final int IDX_WIND_V = 2;
    // we decided using wind vector magnitude was better than pure wind speed so windSpeed is
    // computed using wind_u and wind_v
    private static final int IDX_RAIN_PROB = 4;
    private static final int IDX_RAIN_MAGNITUDE = 5;
    private static final int IDX_SNOW_PROB = 6;
    private static final int IDX_SNOW_MAGNITUDE = 7;

    private static final int STEPS = 48;
    private static final int FEATURES = 8;

    private static final ZoneId ZONE_ID = ZoneOffset.UTC;

    private ModelForecastMapper() {}

    public static List<WeatherForecast> toForecast(
            float[] flat, Instant baseUtc, FeatureStandardizer scaler) {

        if (flat.length != STEPS * FEATURES) {
            throw new IllegalArgumentException("flat.length != STEPS * FEATURES");
        }

        List<WeatherForecast> out = new ArrayList<>();

        double muT = scaler.meanOf("temp"), sdT = scaler.stdOf("temp");
        double muU = scaler.meanOf("wind_u"), sdU = scaler.stdOf("wind_u");
        double muV = scaler.meanOf("wind_v"), sdV = scaler.stdOf("wind_v");

        for (int i = 0; i < STEPS; i++) {

            int j = i * FEATURES;
            ZonedDateTime utc = baseUtc.plus(i, ChronoUnit.HOURS).atZone(ZONE_ID);
            LocalDateTime time = utc.toLocalDateTime();

            double tempC = flat[j + IDX_TEMP] * sdT + muT;
            double u_ms = flat[j + IDX_WIND_U] * sdU + muU;
            double v_ms = flat[j + IDX_WIND_V] * sdV + muV;

            double windKmh = Math.hypot(v_ms, u_ms) * 3.6;
            int windDirDeg = vectorCompsToDegrees(u_ms, v_ms);

            double rainProb = sigmoid(flat[j + IDX_RAIN_PROB]);
            double snowProb = sigmoid(flat[j + IDX_SNOW_PROB]);
            double rainMm = Math.max(0.0, Math.expm1(flat[j + IDX_RAIN_MAGNITUDE]));
            double snowMm = Math.max(0.0, Math.expm1(flat[j + IDX_SNOW_MAGNITUDE]));
            double precipPct = Math.max(rainProb, snowProb) * 100;

            WeatherForecast weatherForecast =
                    new WeatherForecast.Builder()
                            .date(time.toLocalDate())
                            .dateTime(time.atZone(ZONE_ID).toLocalDateTime())
                            .temp(tempC)
                            .tempMin(tempC) // model doesn’t output min/max this is fine over a day
                            // as daily aggregates will create for a daily weather
                            // summary
                            .tempMax(tempC)
                            .feelsLike(tempC) // no separate feels-like from model
                            .humidity(Double.NaN) // not predicted by model
                            .pressure(-1) // not predicted by model
                            .windSpeed(windKmh)
                            .windDirection(windDirDeg)
                            .condition("weather") // doesn't make it to front end
                            .icon("01d") // doesn't make it to front end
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

    /**
     * Computes the logistic sigmoid function, in this context to convert logit outputs of the model for rain and snow prob into
     * real probabilities between zero and one
     * @param x input value
     * @return sigmoid(x) = 1 / (1 + e^-x)
     */
    private static double sigmoid(double x) {
        if (x >= 0) {
            double z = Math.exp(-x);
            return 1.0 / (1.0 + z);
        } else {
            double z = Math.exp(x);
            return 1.0 / (1.0 + z);
        }
    }

    /**
     * Turns the vector components back into degrees, measured clockwise from north
     * @param windU the u component of wind
     * @param windV the v component of wind
     * @return a degree of wind direction
     */
    private static int vectorCompsToDegrees(double windU, double windV) {
        double theta = Math.atan2(-windU, -windV);
        double deg = Math.toDegrees(theta);

        deg = (deg % 360 + 360) % 360;
        return (int) Math.round(deg);
    }
}
