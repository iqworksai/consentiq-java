package ai.iqworks.consentiq;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Finds a required field a decoded answer leaves out or holds as null where it may not, at any depth, from each
 * generated model's {@code REQUIRED_FIELDS} and {@code NON_NULL_FIELDS}.
 * Value types are checked by the generated readers themselves.
 */
final class ResponseShape {
    private record Model(List<String> required, List<String> nonNull, Map<String, Type> byKey) {}

    private static final Map<Class<?>, Model> MODELS = new ConcurrentHashMap<>();

    private ResponseShape() {}

    /** What the first such field is, as "no a.b" or "a null a.b", or null when every required field is in place. */
    static String problem(Class<? extends Record> type, Map<String, Object> body) {
        if (type == null) return null;
        return check(body, type, "");
    }

    private static String check(Object value, Type type, String path) {
        if (value == null) return null;
        Class<?> raw = rawClass(type);
        if (raw.isRecord() && value instanceof Map<?, ?> map) {
            Model model = MODELS.computeIfAbsent(raw, ResponseShape::model);
            for (String key : model.required()) {
                if (!map.containsKey(key)) return "no " + join(path, key);
            }
            for (String key : model.nonNull()) {
                if (map.get(key) == null) return "a null " + join(path, key);
            }
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                String key = String.valueOf(entry.getKey());
                Type field = model.byKey().get(normalize(key));
                if (field == null) continue;
                String missing = check(entry.getValue(), field, join(path, key));
                if (missing != null) return missing;
            }
        } else if (raw == List.class && value instanceof List<?> list) {
            Type item = argument(type, 0);
            for (int i = 0; i < list.size(); i++) {
                String missing = check(list.get(i), item, path + "[" + i + "]");
                if (missing != null) return missing;
            }
        } else if (raw == Map.class && value instanceof Map<?, ?> map) {
            Type item = argument(type, 1);
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                String missing = check(entry.getValue(), item, join(path, String.valueOf(entry.getKey())));
                if (missing != null) return missing;
            }
        }
        return null;
    }

    // Generated components are the camelCase form of their wire names, so the two agree once case and underscores go.
    private static Model model(Class<?> type) {
        Map<String, Type> byKey = new HashMap<>();
        for (RecordComponent component : type.getRecordComponents()) {
            if (!component.getName().equals("additionalProperties")) {
                byKey.put(normalize(component.getName()), component.getGenericType());
            }
        }
        return new Model(fields(type, "REQUIRED_FIELDS"), fields(type, "NON_NULL_FIELDS"), Map.copyOf(byKey));
    }

    @SuppressWarnings("unchecked")
    private static List<String> fields(Class<?> type, String name) {
        try {
            Field field = type.getField(name);
            if (!Modifier.isStatic(field.getModifiers())) return List.of();
            return (List<String>) field.get(null);
        } catch (NoSuchFieldException e) {
            return List.of();
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot read " + name + " of " + type.getName(), e);
        }
    }

    private static Class<?> rawClass(Type type) {
        if (type instanceof Class<?> c) return c;
        if (type instanceof ParameterizedType p) return (Class<?>) p.getRawType();
        return Object.class;
    }

    private static Type argument(Type type, int index) {
        return type instanceof ParameterizedType p ? p.getActualTypeArguments()[index] : Object.class;
    }

    private static String normalize(String name) {
        return name.replace("_", "").toLowerCase(Locale.ROOT);
    }

    private static String join(String path, String key) {
        return path.isEmpty() ? key : path + "." + key;
    }
}
