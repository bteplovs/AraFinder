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
        void toSetWithValidJsonArrayReturnsCorrectSet() {
            String json = """
                [
                    "value1",
                    "value2",
                    "value3"
                ]
                """;
            Set<String> result = JsonConverter.toSet(json);

            assertNotNull(result);
            assertEquals(3, result.size());
            assertTrue(result.containsAll(Set.of("value1", "value2", "value3")));
        }

        @ParameterizedTest(name = "Input: \"{0}\"")
        @ValueSource(strings = {"", "   ", "[]"})
        void toSetWithEmptyOrBlankJsonReturnsEmptySet(String json) {
            Set<String> result = JsonConverter.toSet(json);
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }

        @Test
        void toSetWithNullJsonReturnsEmptySet() {
            Set<String> result = JsonConverter.toSet(null);
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }

        @ParameterizedTest(name = "Input: \"{0}\"")
        @ValueSource(strings = {"[\"a\", \"b\"", "{\"key\":\"value\"}", "just text"})
        void toSetWithMalformedJsonReturnsEmptySet(String malformedJson) {
            Set<String> result = JsonConverter.toSet(malformedJson);
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }

        @Test
        void toJsonWithValidSetReturnsCorrectJsonString() {
            Set<String> stringSet = Set.of("value1", "value2", "value3");
            String json = JsonConverter.setToJsonString(stringSet);

            // Verify by converting back and checking content
            Set<String> resultSet = JsonConverter.toSet(json);
            assertEquals(stringSet, resultSet);
        }

        @Test
        void toJsonWithSetContainingSpecialCharsReturnsCorrectlyEscapedJson() {
            Set<String> stringSet = Set.of("value with \"quotes\"", "path\\to\\file");
            String json = JsonConverter.setToJsonString(stringSet);

            assertTrue(json.contains("value with \\\"quotes\\\""));
            assertTrue(json.contains("path\\\\to\\\\file"));
        }

        @Test
        void toJsonWithNullSetReturnsEmptyJsonArrayString() {
            String json = JsonConverter.setToJsonString((Set<String>) null);
            assertEquals("[]", json);
        }
    }

    @Nested
    class MapConversionTests {

        @Test
        void toMapWithValidJsonObjectReturnsCorrectMap() {
            String json = """
                {
                    "lightsOn": true,
                    "doorClosed": false,
                    "systemReady": true
                }
                """;
            Map<String, Boolean> result = JsonConverter.toMap(json);
            assertNotNull(result);
            assertEquals(3, result.size());
            assertEquals(true, result.get("lightsOn"));
            assertEquals(false, result.get("doorClosed"));
        }

        @ParameterizedTest(name = "Input: \"{0}\"")
        @ValueSource(strings = {
                "",
                "   ",
                "{}"
        })
        void toMapWithEmptyOrBlankJsonReturnsEmptyMap(String json) {
            Map<String, Boolean> result = JsonConverter.toMap(json);
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }

        @Test
        void toMapWithNullJsonReturnsEmptyMap() {
            Map<String, Boolean> result = JsonConverter.toMap(null);
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }

        @ParameterizedTest(name = "Input: \"{0}\"")
        @ValueSource(strings = {
                "{\"key\":true,",
                "[\"a\"]",
                "just text"
        })
        void toMapWithMalformedJsonReturnsEmptyMap(String malformedJson) {
            Map<String, Boolean> result = JsonConverter.toMap(malformedJson);
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }

        @Test
        void toJsonWithValidMapReturnsCorrectJsonString() {
            Map<String, Boolean> map = Map.of("lightsOn", true, "doorClosed", false);
            String json = JsonConverter.mapToJsonString(map);

            // Verify by converting back and checking content
            Map<String, Boolean> resultMap = JsonConverter.toMap(json);
            assertEquals(map, resultMap);
        }

        @Test
        void toJsonWithNullMapReturnsEmptyJsonObjectString() {
            String json = JsonConverter.mapToJsonString((Map<String, Boolean>) null);
            assertEquals("{}", json);
        }
    }
}