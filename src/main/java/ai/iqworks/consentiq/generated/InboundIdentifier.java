// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record InboundIdentifier(
        String type,
        String value) {
    /** The keys this object always has, by their wire names. A required key may still hold null where the field is nullable. */
    public static final List<String> REQUIRED_FIELDS = List.of("type", "value");
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of("type", "value");

    /** Reads a decoded JSON object; returns null for null. */
    public static InboundIdentifier fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new InboundIdentifier(
                Wire.str(map.get("type"), "InboundIdentifier.type"),
                Wire.str(map.get("value"), "InboundIdentifier.value"));
    }

    /** The JSON object to send: a required field always, as null when unset; an optional one only when set. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("type", type);
        map.put("value", value);
        return map;
    }
}
