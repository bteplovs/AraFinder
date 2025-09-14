package service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;


/**
 * Utility class for converting between JSON array strings and {@link List} of {@link String}.
 */
public class JsonArrayParser {
    /**
     * Converts a JSON array string into a list of strings.
     *
     * @param json the JSON array string to convert
     * @return a list of strings parsed from the JSON array
     */
    public List<String> toList(String json) {
        Gson gson = new Gson();

        Type listType = new TypeToken<List<String>>(){}.getType();

        return gson.fromJson(json, listType);
    }

    /**
     * Converts a list of strings into a JSON array string.
     *
     * @param elements the list of strings to convert
     * @return a JSON string representing the list as a JSON array
     */
    public String toJsonArray(List<String> elements) {
        Gson gson = new Gson();

        return gson.toJson(elements);
    }
}
