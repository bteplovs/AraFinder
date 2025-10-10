package ui;

/**
 * An enum representing each type of screen in the app.
 * @see ScreenController#getScreenId()
 * <br>
 * Each screen is defined with a flag indicating whether it's a "base page".
 * Base pages are always globally accessible to the user (e.g., via bottom navigation).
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

    Screen(boolean basePage) {
        this.basePage = basePage;
    }

    public boolean isBasePage() {
        return basePage;
    }
}
