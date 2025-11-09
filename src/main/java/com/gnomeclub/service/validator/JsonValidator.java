package com.gnomeclub.service.validator;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Service for validating that data structures can be serialized to JSON.
 * Used to catch serialization issues before attempting to save to JSONB columns.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class JsonValidator {

    private final ObjectMapper objectMapper;

    /**
     * Validates a Map can be stored as JSONB.
     */
    public Map<String, Object> validateMapForJsonb(Map<String, Object> map, String fieldName, String entityName) {
        if (map == null) {
            return null;
        }

        try {
            String json = objectMapper.writeValueAsString(map);
            log.trace("Validated map for {}.{}: {} bytes", entityName, fieldName, json.length());
            return map;
        } catch (JsonProcessingException e) {
            log.error("Invalid JSON in {}.{}: {}", entityName, fieldName, e.getMessage());
            log.error("Problematic map keys: {}", map.keySet());

            // Try to identify which key has the problem
            for (Map.Entry<String, Object> entry : map.entrySet()) {
                try {
                    objectMapper.writeValueAsString(entry.getValue());
                } catch (JsonProcessingException ex) {
                    log.error("Problem found in key '{}' with value type: {}",
                        entry.getKey(),
                        entry.getValue() != null ? entry.getValue().getClass().getName() : "null");
                    log.error("Problematic value: {}", entry.getValue());
                }
            }

            throw new IllegalArgumentException(
                String.format("Invalid JSON data in %s.%s: %s", entityName, fieldName, e.getMessage()), e);
        }
    }

    /**
     * Validates a List can be stored as JSONB.
     */
    public <T> List<T> validateListForJsonb(List<T> list, String fieldName, String entityName) {
        if (list == null) {
            return null;
        }

        try {
            String json = objectMapper.writeValueAsString(list);
            log.trace("Validated list for {}.{}: {} items, {} bytes",
                entityName, fieldName, list.size(), json.length());
            return list;
        } catch (JsonProcessingException e) {
            log.error("Invalid JSON in {}.{}: {}", entityName, fieldName, e.getMessage());
            log.error("List size: {}", list.size());

            // Try to identify which item has the problem
            for (int i = 0; i < list.size(); i++) {
                try {
                    objectMapper.writeValueAsString(list.get(i));
                } catch (JsonProcessingException ex) {
                    Object item = list.get(i);
                    log.error("Problem found at index {} with value type: {}",
                        i,
                        item != null ? item.getClass().getName() : "null");
                    log.error("Problematic value: {}", item);
                }
            }

            throw new IllegalArgumentException(
                String.format("Invalid JSON data in %s.%s: %s", entityName, fieldName, e.getMessage()), e);
        }
    }

    /**
     * Validates that an object can be serialized to JSON.
     * Logs detailed error information if validation fails.
     */
    public <T> T validateAndCleanJson(T object, String context) {
        try {
            // Try to serialize to JSON
            String json = objectMapper.writeValueAsString(object);
            log.debug("Successfully validated JSON for context: {}", context);

            // Deserialize back to verify round-trip
            @SuppressWarnings("unchecked")
            T result = (T) objectMapper.readValue(json, object.getClass());
            return result;
        } catch (JsonProcessingException e) {
            log.error("JSON validation failed for context: {}. Error: {}", context, e.getMessage());
            log.error("Problematic object type: {}", object != null ? object.getClass().getName() : "null");

            // Try to identify the problematic field
            if (e.getMessage() != null) {
                log.error("Detailed error message: {}", e.getMessage());
            }

            // Log the object structure (carefully, as it might be very large)
            try {
                String objectStr = String.valueOf(object);
                if (objectStr.length() > 1000) {
                    log.error("Object preview (first 1000 chars): {}", objectStr.substring(0, 1000));
                } else {
                    log.error("Object content: {}", objectStr);
                }
            } catch (Exception ex) {
                log.error("Could not log object content: {}", ex.getMessage());
            }

            throw new IllegalArgumentException(
                "Failed to validate JSON data for " + context + ": " + e.getMessage(), e);
        }
    }
}

