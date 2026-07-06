package com.example.api.core;

import com.jayway.jsonpath.JsonPath;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Central registry of allowed values for "enum" style JSON fields, shared
 * across all feature files. Add or edit entries in
 * src/test/resources/testdata/enum-values.json - one array per enum name -
 * rather than hardcoding values in step definitions.
 */
public final class EnumRegistry {
    private static final String RESOURCE_PATH = "/testdata/enum-values.json";
    private static Map<String, List<String>> cache;

    private EnumRegistry() {
    }

    public static synchronized List<String> allowedValues(String enumName) {
        if (cache == null) {
            cache = load();
        }
        List<String> allowed = cache.get(enumName);
        if (allowed == null) {
            throw new IllegalArgumentException(
                    "No enum values configured for '" + enumName + "' in " + RESOURCE_PATH);
        }
        return allowed;
    }

    private static Map<String, List<String>> load() {
        try (InputStream in = EnumRegistry.class.getResourceAsStream(RESOURCE_PATH)) {
            if (in == null) {
                throw new IllegalStateException("Missing resource: " + RESOURCE_PATH);
            }
            String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            Map<String, Object> raw = JsonPath.read(json, "$");
            Map<String, List<String>> result = new HashMap<>();
            raw.forEach((key, value) -> result.put(key, ((List<?>) value).stream()
                    .map(String::valueOf)
                    .collect(Collectors.toList())));
            return result;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load " + RESOURCE_PATH, e);
        }
    }
}
