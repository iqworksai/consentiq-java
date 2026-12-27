// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record ConsentPointContentDpo(
        String email,
        String name,
        String phone) {
    /** The keys this object always has, by their wire names. A required key may still hold null where the field is nullable. */
    public static final List<String> REQUIRED_FIELDS = List.of();
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of();

    /** Reads a decoded JSON object; returns null for null. */
    public static ConsentPointContentDpo fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new ConsentPointContentDpo(
                Wire.str(map.get("email"), "ConsentPointContentDpo.email"),
                Wire.str(map.get("name"), "ConsentPointContentDpo.name"),
                Wire.str(map.get("phone"), "ConsentPointContentDpo.phone"));
    }

    /** The JSON object to send: a required field always, as null when unset; an optional one only when set. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        Wire.put(map, "email", email);
        Wire.put(map, "name", name);
        Wire.put(map, "phone", phone);
        return map;
    }
}
