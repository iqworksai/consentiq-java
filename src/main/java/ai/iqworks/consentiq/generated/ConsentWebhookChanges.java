// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @param categories Category codes whose decision changed.
 * @param channels Channel codes whose decision changed.
 * @param additionalProperties Fields the spec does not name, kept as received.
 */
public record ConsentWebhookChanges(
        List<String> categories,
        List<String> channels,
        Map<String, Object> additionalProperties) {
    /** The keys this object always has, by their wire names. A required key may still hold null where the field is nullable. */
    public static final List<String> REQUIRED_FIELDS = List.of("categories", "channels");
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of("categories", "channels");

    /** Reads a decoded JSON object; returns null for null. */
    public static ConsentWebhookChanges fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new ConsentWebhookChanges(
                Wire.list(map.get("categories"), "ConsentWebhookChanges.categories", v0 -> Wire.str(v0, "ConsentWebhookChanges.categories[]")),
                Wire.list(map.get("channels"), "ConsentWebhookChanges.channels", v0 -> Wire.str(v0, "ConsentWebhookChanges.channels[]")),
                Wire.except(map, java.util.Set.of("categories", "channels")));
    }

    /** The JSON object to send: a required field always, as null when unset; an optional one only when set. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("categories", categories);
        map.put("channels", channels);
        if (additionalProperties != null) additionalProperties.forEach(map::putIfAbsent);
        return map;
    }
}
