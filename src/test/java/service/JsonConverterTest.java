package service;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;


class JsonConverterTest {

    @Nested

    class SetConversionTests {

        @Test
        void toSet_withValidJsonArray_returnsCorrectSet() {
            String json = "[\"value1\",\"value2\",\"value3\"]";
            Set<String> result = JsonConverter.toSet(json);

            assertNotNull(result);
            assertEquals(3, result.size());
            assertTrue(result.containsAll(Set.of("value1", "value2", "value3")));
        }

        @ParameterizedTest(name = "Input: \"{0}\"")
        @ValueSource(strings = {"", "   ", "[]"})
        void toSet_withEmptyOrBlankJson_returnsEmptySet(String json) {
            Set<String> result = JsonConverter.toSet(json);
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }

        @Test
        void toSet_withNullJson_returnsEmptySet() {
            Set<String> result = JsonConverter.toSet(null);
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }

        @ParameterizedTest(name = "Input: \"{0}\"")
        @ValueSource(strings = {"[\"a\", \"b\"", "{\"key\":\"value\"}", "just text"})
        void toSet_withMalformedJson_returnsEmptySet(String malformedJson) {
            Set<String> result = JsonConverter.toSet(malformedJson);
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }

        @Test
        void toJson_withValidSet_returnsCorrectJsonString() {
            Set<String> stringSet = Set.of("value1", "value2", "value3");
            String json = JsonConverter.setToJsonString(stringSet);

            // Verify by converting back and checking content
            Set<String> resultSet = JsonConverter.toSet(json);
            assertEquals(stringSet, resultSet);
        }

        @Test
        void toJson_withSetContainingSpecialChars_returnsCorrectlyEscapedJson() {
            Set<String> stringSet = Set.of("value with \"quotes\"", "path\\to\\file");
            String json = JsonConverter.setToJsonString(stringSet);

            assertTrue(json.contains("value with \\\"quotes\\\""));
            assertTrue(json.contains("path\\\\to\\\\file"));
        }

        @Test
        void toJson_withNullSet_returnsEmptyJsonArrayString() {
            String json = JsonConverter.setToJsonString((Set<String>) null);
            assertEquals("[]", json);
        }
    }

    @Nested
    class MapConversionTests {

        @Test
        void toMap_withValidJsonObject_returnsCorrectMap() {
            String json = "{\"lightsOn\":true, \"doorClosed\":false, \"systemReady\":true}";
            Map<String, Boolean> result = JsonConverter.toMap(json);
            assertNotNull(result);
            assertEquals(3, result.size());
            assertEquals(true, result.get("lightsOn"));
            assertEquals(false, result.get("doorClosed"));
        }

        @ParameterizedTest(name = "Input: \"{0}\"")
        @ValueSource(strings = {"", "   ", "{}"})
        void toMap_withEmptyOrBlankJson_returnsEmptyMap(String json) {
            Map<String, Boolean> result = JsonConverter.toMap(json);
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }

        @Test
        void toMap_withNullJson_returnsEmptyMap() {
            Map<String, Boolean> result = JsonConverter.toMap(null);
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }

        @ParameterizedTest(name = "Input: \"{0}\"")
        @ValueSource(strings = {"{\"key\":true,", "[\"a\"]", "just text"})
        void toMap_withMalformedJson_returnsEmptyMap(String malformedJson) {
            Map<String, Boolean> result = JsonConverter.toMap(malformedJson);
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }

        @Test
        void toJson_withValidMap_returnsCorrectJsonString() {
            Map<String, Boolean> map = Map.of("lightsOn", true, "doorClosed", false);
            String json = JsonConverter.mapToJsonString(map);

            // Verify by converting back and checking content
            Map<String, Boolean> resultMap = JsonConverter.toMap(json);
            assertEquals(map, resultMap);
        }

        @Test
        void toJson_withNullMap_returnsEmptyJsonObjectString() {
            String json = JsonConverter.mapToJsonString((Map<String, Boolean>) null);
            assertEquals("{}", json);
        }
    }
}