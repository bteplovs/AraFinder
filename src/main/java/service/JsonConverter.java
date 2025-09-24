package service;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.*;
import org.jetbrains.annotations.Nullable;

/**
 * Utility class for converting collection types to and from their JSON String representatives
 */
public final class JsonConverter {

    private static final Gson gson = new Gson();

    private static final Type SET_OF_STRINGS_TYPE = new TypeToken<HashSet<String>>() {}.getType();
    private static final Type MAP_STRING_TO_BOOLEAN_TYPE =
            new TypeToken<HashMap<String, Boolean>>() {}.getType();

    private JsonConverter() {}

    /**
     * Converts a JSON array string into a set of strings.
     *
     * @param jsonArrayString the JSON array string to convert
     * @return a set of strings parsed from the JSON array
     */
    public static Set<String> toSet(String jsonArrayString) {
        if (jsonArrayString == null || jsonArrayString.isBlank()) {
            return Collections.emptySet();
        }
        try {
            Set<String> resultSet = gson.fromJson(jsonArrayString, SET_OF_STRINGS_TYPE);
            return resultSet != null ? resultSet : Collections.emptySet();
        } catch (JsonSyntaxException e) {
            return Collections.emptySet();
        }
    }

    /**
     * Converts a list of strings into a JSON array string.
     *
     * @param strings the list of strings to convert
     * @return a JSON string representing the list as a JSON array
     */
    public static String setToJsonString(@Nullable Set<String> strings) {
        if (strings == null || strings.isEmpty()) {
            return "[]";
        }
        return gson.toJson(strings, SET_OF_STRINGS_TYPE);
    }

    /**
     * Converts a JSON string back into a hashmap
     * @param jsonString The string to convert
     * @return a HashMap<String, Boolean>. Returns an empty map for null string or empty
     */
    public static Map<String, Boolean> toMap(String jsonString) {
        if (jsonString == null || jsonString.isBlank()) {
            return Collections.emptyMap();
        }
        try {
            HashMap<String, Boolean> map = gson.fromJson(jsonString, MAP_STRING_TO_BOOLEAN_TYPE);
            return map != null ? map : Collections.emptyMap();
        } catch (JsonSyntaxException e) {
            return Collections.emptyMap();
        }
    }

    /**
     * Converts a map to its JSON string representation
     * @param map The map to convert
     * @return a JSON string. Returns "{}" for null map
     */
    public static String mapToJsonString(Map<String, Boolean> map) {
        if (map == null) {
            return "{}";
        }

        return gson.toJson(map, MAP_STRING_TO_BOOLEAN_TYPE);
    }
}
