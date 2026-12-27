// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** @param additionalProperties Fields the spec does not name, kept as received. */
public record ConsentWebhookCodeDecision(
        String code,
        String status,
        Map<String, Object> additionalProperties) {
    /** The keys this object always has, by their wire names. A required key may still hold null where the field is nullable. */
    public static final List<String> REQUIRED_FIELDS = List.of("code", "status");
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of("code", "status");

    /** Reads a decoded JSON object; returns null for null. */
    public static ConsentWebhookCodeDecision fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new ConsentWebhookCodeDecision(
                Wire.str(map.get("code"), "ConsentWebhookCodeDecision.code"),
                Wire.str(map.get("status"), "ConsentWebhookCodeDecision.status"),
                Wire.except(map, java.util.Set.of("code", "status")));
    }

    /** The JSON object to send: a required field always, as null when unset; an optional one only when set. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("code", code);
        map.put("status", status);
        if (additionalProperties != null) additionalProperties.forEach(map::putIfAbsent);
        return map;
    }
}
