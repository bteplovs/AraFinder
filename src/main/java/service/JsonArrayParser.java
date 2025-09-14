package service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Set;


/**
 * Utility class for converting between JSON array strings and {@link Set} of {@link String}.
 */
public class JsonArrayParser {
    /**
     * Converts a JSON array string into a set of strings.
     *
     * @param json the JSON array string to convert
     * @return a set of strings parsed from the JSON array
     */
    public Set<String> toSet(String json) {
        Gson gson = new Gson();

        Type setType = new TypeToken<Set<String>>(){}.getType();

        return gson.fromJson(json, setType);
    }

    /**
     * Converts a list of strings into a JSON array string.
     *
     * @param elements the list of strings to convert
     * @return a JSON string representing the list as a JSON array
     */
    public String toJsonArray(Set<String> elements) {
        Gson gson = new Gson();

        return gson.toJson(elements);
    }
}
