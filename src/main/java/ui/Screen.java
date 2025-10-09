package ui;

/**
 * An enum representing each type of screen in the app.
 * @see ScreenController#getScreenId()
 */
public enum Screen {
    WELCOME(true),
    EXPLORE(false),
    TRIPS(true),
    TRIP(false),
    DETAILED(false),
    MAP(true),
    UPLOAD(false),
    LICENSES(false),
    WEATHER_CHART(false);

    public final boolean basePage;

    private Screen(boolean basePage) {
        this.basePage = basePage;
    }

    public boolean isBasePage() {
        return basePage;
    }
}
