package service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.HashMap;

public class JsonObjectConverter {

    private final Gson gson = new Gson();

    /**
     * Converts a map to its JSON string representation
     * @param map The map to convert
     * @return a JSON string. Returns "{}" for null map
     */
    public String toJsonString(HashMap<String, Boolean> map) {
        if (map == null) {
            return "{}";
        }

        return gson.toJson(map);
    }

    /**
     * Converts a JSON string back into a hashmap
     * @param jsonString The string to convert
     * @return a HashMap<String, Boolean>. Returns an empty map for null string or empty
     */
    public HashMap<String, Boolean> toMap(String jsonString) {
        if (jsonString == null || jsonString.isBlank()) {
            return new HashMap<>();
        }

        Type type = new TypeToken<HashMap<String, Boolean>>() {}.getType();
        HashMap<String, Boolean> map = gson.fromJson(jsonString, type);

        return map != null ? map : new HashMap<>();
    }
}
