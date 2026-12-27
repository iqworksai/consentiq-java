// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Converts between decoded JSON (maps, lists, strings, numbers, booleans) and the generated records. */
final class Wire {
    private Wire() {}

    // null stays null; a value of the wrong type throws, so a bad answer is never read as a missing field.
    private static WireFormatException wrong(String at, String expected, Object v) {
        return new WireFormatException(at + " should be " + expected + ", not " + v.getClass().getSimpleName());
    }

    static String str(Object v, String at) {
        if (v == null || v instanceof String) return (String) v;
        throw wrong(at, "a string", v);
    }

    static Boolean bool(Object v, String at) {
        if (v == null || v instanceof Boolean) return (Boolean) v;
        throw wrong(at, "a boolean", v);
    }

    static Long integer(Object v, String at) {
        if (v == null) return null;
        if (v instanceof Byte || v instanceof Short || v instanceof Integer || v instanceof Long) return ((Number) v).longValue();
        if (v instanceof Number n && n.doubleValue() == Math.rint(n.doubleValue()) && !Double.isInfinite(n.doubleValue())) return n.longValue();
        throw wrong(at, "a whole number", v);
    }

    static Double number(Object v, String at) {
        if (v == null) return null;
        if (v instanceof Number n) return n.doubleValue();
        throw wrong(at, "a number", v);
    }

    static Map<String, Object> obj(Object v, String at) {
        if (v == null) return null;
        if (!(v instanceof Map<?, ?> m)) throw wrong(at, "an object", v);
        Map<String, Object> out = new LinkedHashMap<>();
        m.forEach((k, value) -> out.put(String.valueOf(k), value));
        return out;
    }

    static <T> List<T> list(Object v, String at, Function<Object, T> item) {
        if (v == null) return null;
        if (!(v instanceof List<?> l)) throw wrong(at, "a list", v);
        List<T> out = new ArrayList<>(l.size());
        for (Object o : l) out.add(item.apply(o));
        return Collections.unmodifiableList(out);
    }

    static <T> Map<String, T> map(Object v, String at, Function<Object, T> value) {
        Map<String, Object> m = obj(v, at);
        if (m == null) return null;
        Map<String, T> out = new LinkedHashMap<>();
        m.forEach((k, item) -> out.put(k, value.apply(item)));
        return Collections.unmodifiableMap(out);
    }

    static <T> List<Object> encodeList(List<T> v, Function<T, Object> item) {
        if (v == null) return null;
        List<Object> out = new ArrayList<>(v.size());
        for (T o : v) out.add(item.apply(o));
        return out;
    }

    static <T> Map<String, Object> encodeMap(Map<String, T> v, Function<T, Object> value) {
        if (v == null) return null;
        Map<String, Object> out = new LinkedHashMap<>();
        v.forEach((k, item) -> out.put(k, value.apply(item)));
        return out;
    }

    static Map<String, Object> except(Map<String, ?> map, java.util.Set<String> known) {
        Map<String, Object> out = new LinkedHashMap<>();
        map.forEach((k, v) -> {
            if (!known.contains(k)) out.put(k, v);
        });
        return Collections.unmodifiableMap(out);
    }

    static void put(Map<String, Object> map, String key, Object value) {
        if (value != null) map.put(key, value);
    }
}
