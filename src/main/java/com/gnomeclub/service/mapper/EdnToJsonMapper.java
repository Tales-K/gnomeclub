package com.gnomeclub.service.mapper;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import us.bpsm.edn.Keyword;

import java.util.*;

/**
 * Utility class for converting EDN data structures to JSON-compatible Java objects.
 * Handles EDN Keywords, null values, and nested structures.
 */
@Component
@Slf4j
public class EdnToJsonMapper {

    /**
     * Convert EDN Map to JSON-compatible Map, filtering out null keys.
     */
    public Map<String, Object> convertToMap(Map<?, ?> input) {
        if (input == null) {
            return null;
        }

        Map<String, Object> result = new HashMap<>();
        for (Map.Entry<?, ?> entry : input.entrySet()) {
            // Skip null keys - they're not allowed in JSON
            if (entry.getKey() == null) {
                log.warn("Skipping null key in map conversion");
                continue;
            }

            String key = keywordToString(entry.getKey());

            // Skip if key conversion resulted in null or "null"
            if (key == null || "null".equals(key)) {
                log.warn("Skipping null or 'null' string key in map conversion");
                continue;
            }

            Object value = entry.getValue();

            if (value instanceof Map) {
                result.put(key, convertToMap((Map<?, ?>) value));
            } else if (value instanceof List) {
                result.put(key, convertList((List<?>) value));
            } else {
                result.put(key, convertValue(value));
            }
        }
        return result;
    }

    /**
     * Convert EDN List to JSON-compatible List.
     */
    public List<Object> convertList(List<?> input) {
        if (input == null) {
            return null;
        }

        List<Object> result = new ArrayList<>();
        for (Object item : input) {
            if (item instanceof Map) {
                result.add(convertToMap((Map<?, ?>) item));
            } else if (item instanceof List) {
                result.add(convertList((List<?>) item));
            } else {
                result.add(convertValue(item));
            }
        }
        return result;
    }

    /**
     * Convert any value to a JSON-serializable type.
     * Handles EDN keywords, numbers, booleans, strings, and null.
     */
    public Object convertValue(Object value) {
        if (value == null) {
            return null;
        }
        // If it's a Map, convert it recursively
        if (value instanceof Map) {
            return convertToMap((Map<?, ?>) value);
        }
        // If it's a List, convert it recursively
        if (value instanceof List) {
            return convertList((List<?>) value);
        }
        // If it's already a standard type, keep it
        if (value instanceof String || value instanceof Number || value instanceof Boolean) {
            return value;
        }
        // Otherwise convert to string (handles EDN keywords and other types)
        return keywordToString(value);
    }

    /**
     * Convert EDN Keyword or any object to String.
     */
    public String keywordToString(Object obj) {
        if (obj == null) {
            return null;
        }
        String str = obj.toString();
        // Remove leading colon from keywords
        return str.startsWith(":") ? str.substring(1) : str;
    }

    /**
     * Create an EDN keyword from a String.
     */
    public Object keyword(String str) {
        if (str == null) {
            return null;
        }

        // Remove the leading colon if present
        String withoutColon = str.startsWith(":") ? str.substring(1) : str;

        // Check if it's a namespaced keyword (contains /)
        if (withoutColon.contains("/")) {
            String[] parts = withoutColon.split("/", 2);
            // Create a namespaced keyword: Keyword.newKeyword(namespace, name)
            return Keyword.newKeyword(parts[0], parts[1]);
        } else {
            // Simple keyword without namespace
            return Keyword.newKeyword(withoutColon);
        }
    }

    /**
     * Extract string value from EDN map by key.
     */
    public String extractString(Map<?, ?> map, String key) {
        // Try with keyword object first (most common in EDN)
        Object value = map.get(keyword(key));

        // If not found, try the string key directly
        if (value == null) {
            value = map.get(key);
        }

        // Log if we still can't find it (for debugging)
        if (value == null) {
            log.trace("Could not find key '{}' in map. Available keys: {}", key, map.keySet());
        }

        return value != null ? value.toString() : null;
    }

    /**
     * Extract integer value from EDN map by key.
     */
    public Integer extractInteger(Map<?, ?> map, String key) {
        // Try with keyword object first
        Object value = map.get(keyword(key));

        // If not found, try the string key directly
        if (value == null) {
            value = map.get(key);
        }

        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return null;
    }

    /**
     * Extract double value from EDN map by key.
     */
    public Double extractDouble(Map<?, ?> map, String key) {
        // Try with keyword object first
        Object value = map.get(keyword(key));

        // If not found, try the string key directly
        if (value == null) {
            value = map.get(key);
        }

        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return null;
    }

    /**
     * Extract boolean value from EDN map by key.
     */
    public Boolean extractBoolean(Map<?, ?> map, String key) {
        // Try with keyword object first
        Object value = map.get(keyword(key));

        // If not found, try the string key directly
        if (value == null) {
            value = map.get(key);
        }

        return value instanceof Boolean ? (Boolean) value : null;
    }

    /**
     * Extract string list from EDN map by key.
     */
    public List<String> extractStringList(Map<?, ?> map, String key) {
        Object value = map.get(keyword(key));
        if (value instanceof List) {
            List<?> list = (List<?>) value;
            List<String> result = new ArrayList<>();
            for (Object item : list) {
                if (item != null) {
                    result.add(keywordToString(item));
                }
            }
            return result;
        }
        return null;
    }

    /**
     * Extract list of maps from EDN map by key.
     */
    public List<Map<String, Object>> extractList(Map<?, ?> map, String key) {
        Object value = map.get(keyword(key));
        if (value instanceof List) {
            List<?> list = (List<?>) value;
            List<Map<String, Object>> result = new ArrayList<>();
            for (Object item : list) {
                if (item instanceof Map) {
                    result.add(convertToMap((Map<?, ?>) item));
                }
            }
            return result;
        }
        return null;
    }

    /**
     * Extract map from EDN map by key.
     */
    public Map<String, Object> extractMap(Map<?, ?> map, String key) {
        Object value = map.get(keyword(key));
        if (value instanceof Map) {
            return convertToMap((Map<?, ?>) value);
        }
        return null;
    }

    /**
     * Extract ability bonuses map from EDN data.
     */
    public Map<String, Integer> extractAbilityBonuses(Map<?, ?> map) {
        Object value = map.get(keyword(":ability-bonuses"));
        if (value instanceof Map) {
            Map<?, ?> bonuses = (Map<?, ?>) value;
            Map<String, Integer> result = new HashMap<>();
            for (Map.Entry<?, ?> entry : bonuses.entrySet()) {
                if (entry.getKey() == null) continue;

                String ability = keywordToString(entry.getKey());
                if (ability != null && !"null".equals(ability) && entry.getValue() instanceof Number) {
                    result.put(ability, ((Number) entry.getValue()).intValue());
                }
            }
            return result;
        }
        return null;
    }

    /**
     * Extract level features map from EDN data.
     */
    public Map<Integer, List<Map<String, Object>>> extractLevelFeatures(Map<?, ?> map) {
        Object value = map.get(keyword(":level-features"));
        if (value instanceof Map) {
            Map<?, ?> features = (Map<?, ?>) value;
            Map<Integer, List<Map<String, Object>>> result = new HashMap<>();
            for (Map.Entry<?, ?> entry : features.entrySet()) {
                Integer level = null;
                if (entry.getKey() instanceof Number) {
                    level = ((Number) entry.getKey()).intValue();
                }
                if (level != null && entry.getValue() instanceof List) {
                    List<?> featureList = (List<?>) entry.getValue();
                    List<Map<String, Object>> convertedList = new ArrayList<>();
                    for (Object item : featureList) {
                        if (item instanceof Map) {
                            convertedList.add(convertToMap((Map<?, ?>) item));
                        }
                    }
                    result.put(level, convertedList);
                }
            }
            return result;
        }
        return null;
    }
}

