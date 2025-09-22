package data.model;

import java.util.Locale;

/**
 * An enum representing the difficulty of a walking route
 */
public enum Difficulty {
    EASIEST, EASY, INTERMEDIATE, ADVANCED, EXPERT;

    public String displayName() {
        return this.name().charAt(0) + this.name().substring(1).toLowerCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        return displayName();
    }
}
