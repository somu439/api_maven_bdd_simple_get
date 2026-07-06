package com.example.api.core;

import com.jayway.jsonpath.JsonPath;
import com.jayway.jsonpath.PathNotFoundException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Reusable JSON body assertion helper, independent of any HTTP client.
 * Drop this class into any project's core/util package alongside the step
 * definitions that call it.
 */
public final class JsonUtils {

    private JsonUtils() {
    }

    public static Object readPath(String json, String jsonPath) {
        return JsonPath.read(json, jsonPath);
    }

    public static String readPathAsString(String json, String jsonPath) {
        Object value = readPath(json, jsonPath);
        return value == null ? null : String.valueOf(value);
    }

    /**
     * True if {@code fieldName} exists anywhere in the document, at any nesting
     * depth (uses JsonPath recursive descent, e.g. "barcode" -&gt; "$..barcode").
     */
    public static boolean fieldExists(String json, String fieldName) {
        return !readAllRecursive(json, fieldName).isEmpty();
    }

    /**
     * Reads {@code dotPath} (e.g. "meta.barcode") from every matching location
     * in the document, flattening through any intermediate arrays. Useful for
     * "each element ..." style assertions against a list response.
     */
    public static List<Object> readAllRecursive(String json, String dotPath) {
        List<Object> flat = new ArrayList<>();
        try {
            flatten(JsonPath.read(json, "$.." + dotPath), flat);
        } catch (PathNotFoundException e) {
            return flat;
        }
        return flat;
    }

    private static void flatten(Object value, List<Object> out) {
        if (value instanceof Collection<?>) {
            for (Object item : (Collection<?>) value) {
                flatten(item, out);
            }
        } else {
            out.add(value);
        }
    }
}
