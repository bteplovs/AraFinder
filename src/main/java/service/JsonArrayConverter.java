package service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Set;


/**
 * Utility class for converting between JSON array strings and {@link Set} of {@link String}.
 */
public class JsonArrayConverter {

    /**
     * Converts a JSON array string into a set of strings.
     *
     * @param jsonArrayString the JSON array string to convert
     * @return a set of strings parsed from the JSON array
     */
    public Set<String> toSet(String jsonArrayString) {
        JsonArray jsonArray = JsonParser.parseString(jsonArrayString).getAsJsonArray();

        Set<String> set = new HashSet<>();
        jsonArray.forEach(jsonElement -> {set.add(jsonElement.getAsString());});

        return set;
    }


    /**
     * Converts a list of strings into a JSON array string.
     *
     * @param strings the list of strings to convert
     * @return a JSON string representing the list as a JSON array
     */
    public String  toJsonString(Set<String> strings) {
        JsonArray jsonArray = new JsonArray();
        strings.forEach(jsonArray::add);
        return jsonArray.toString();

    }
}
