// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** @param additionalProperties Fields the spec does not name, kept as received. */
public record DsrWebhookSubject(
        String email,
        String firstName,
        String lastName,
        Map<String, Object> additionalProperties) {
    /** The keys this object always has, by their wire names. A required key may still hold null where the field is nullable. */
    public static final List<String> REQUIRED_FIELDS = List.of("email", "first_name", "last_name");
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of("email", "first_name", "last_name");

    /** Reads a decoded JSON object; returns null for null. */
    public static DsrWebhookSubject fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new DsrWebhookSubject(
                Wire.str(map.get("email"), "DsrWebhookSubject.email"),
                Wire.str(map.get("first_name"), "DsrWebhookSubject.first_name"),
                Wire.str(map.get("last_name"), "DsrWebhookSubject.last_name"),
                Wire.except(map, java.util.Set.of("email", "first_name", "last_name")));
    }

    /** The JSON object to send: a required field always, as null when unset; an optional one only when set. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("email", email);
        map.put("first_name", firstName);
        map.put("last_name", lastName);
        if (additionalProperties != null) additionalProperties.forEach(map::putIfAbsent);
        return map;
    }
}
