package service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class JsonArrayParserTest {

    JsonArrayParser jsonArrayParser;

    @BeforeEach
    public void setUp() {
        jsonArrayParser = new JsonArrayParser();
    }

    @Test
    public void testJsonToList() {
        String json = "[\"value1\",\"value2\",\"value3\"]";

        List<String> list = jsonArrayParser.toList(json);

        assertEquals(3, list.size());
        assertEquals("value1", list.get(0));
        assertEquals("value2", list.get(1));
        assertEquals("value3", list.get(2));
    }

    @Test
    public void testListToJson() {

        List<String> stringList = List.of("value1", "value2","value3");

        String json = jsonArrayParser.toJsonArray(stringList);

        assertEquals("[\"value1\",\"value2\",\"value3\"]", json);
    }
}
