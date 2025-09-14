package service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

public class JsonArrayConverterTest {

    private static final Logger log = LogManager.getLogger(JsonArrayConverterTest.class);
    JsonArrayConverter jsonArrayParser;

    @BeforeEach
    public void setUp() {
        jsonArrayParser = new JsonArrayConverter();
    }

    @Test
    public void testJsonToList() {
        String json = "[\"value1\",\"value2\",\"value3\"]";

        Set<String> set = assertDoesNotThrow(() -> jsonArrayParser.convert(json));

        assertEquals(3, set.size());
        assertTrue(set.contains("value1"));
        assertTrue(set.contains("value2"));
        assertTrue(set.contains("value3"));
    }

    @Test
    public void testListToJson() {

        Set<String> stringSet = Set.of("value1", "value2","value3");

        String json = (String) assertDoesNotThrow(() -> jsonArrayParser.toDatabaseParam(stringSet));

        // Parse back into a Set to ignore ordering
        Set<String> result = new Gson().fromJson(json, new TypeToken<Set<String>>(){}.getType());

        assertEquals(stringSet, result);
    }
}
