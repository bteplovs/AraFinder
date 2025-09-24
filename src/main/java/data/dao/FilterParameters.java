package data.dao;

import data.model.MapPoint;
import java.util.Set;

public class FilterParameters<T extends MapPoint> {

    private final String textQuery;
    private final Set<String> regionsAnyOf;

    public FilterParameters(String textQuery, Set<String> regionsAnyOf) {
        this.textQuery = textQuery;
        this.regionsAnyOf = regionsAnyOf;
    }

    public String getTextQuery() {
        return textQuery;
    }

    public Set<String> getRegionsAnyOf() {
        return regionsAnyOf;
    }

    @Override
    public String toString() {
        // spotless:off
        return "FilterParameters{" +
                "textQuery='" + textQuery + '\'' +
                ", regionsAnyOf=" + regionsAnyOf +
                '}';
        // spotless:on
    }
}
