package service.weather.features;


public final class FeatureBuilder {

    private final FeatureStandardizer scaler;
    private final latDeg, LonDeg, elevationM;

    public FeatureBuilder(FeatureStandardizer scaler, double latDeg, double lonDeg, double elevationM) {
        this.scaler = scaler;
        this.latDeg = latDeg;
        this.lonDeg = lonDeg;
        this.elevationM = elevationM;
    }

    public float[][] build(List<TimePoint>, seq168) {
        final int T = 168, F = FeatureOrder.size();
    }
}
