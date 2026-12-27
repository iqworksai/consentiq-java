// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** @param additionalProperties Fields the spec does not name, kept as received. */
public record ConsentWebhookDecisions(
        List<ConsentWebhookCodeDecision> categories,
        List<ConsentWebhookCodeDecision> channels,
        List<ConsentWebhookPurposeDecision> purposes,
        Map<String, Object> additionalProperties) {
    /** The keys this object always has, by their wire names. A required key may still hold null where the field is nullable. */
    public static final List<String> REQUIRED_FIELDS = List.of("categories", "channels", "purposes");
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of("categories", "channels", "purposes");

    /** Reads a decoded JSON object; returns null for null. */
    public static ConsentWebhookDecisions fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new ConsentWebhookDecisions(
                Wire.list(map.get("categories"), "ConsentWebhookDecisions.categories", v0 -> ConsentWebhookCodeDecision.fromMap(Wire.obj(v0, "ConsentWebhookDecisions.categories[]"))),
                Wire.list(map.get("channels"), "ConsentWebhookDecisions.channels", v0 -> ConsentWebhookCodeDecision.fromMap(Wire.obj(v0, "ConsentWebhookDecisions.channels[]"))),
                Wire.list(map.get("purposes"), "ConsentWebhookDecisions.purposes", v0 -> ConsentWebhookPurposeDecision.fromMap(Wire.obj(v0, "ConsentWebhookDecisions.purposes[]"))),
                Wire.except(map, java.util.Set.of("categories", "channels", "purposes")));
    }

    /** The JSON object to send: a required field always, as null when unset; an optional one only when set. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("categories", Wire.encodeList(categories, v0 -> v0 == null ? null : v0.toMap()));
        map.put("channels", Wire.encodeList(channels, v0 -> v0 == null ? null : v0.toMap()));
        map.put("purposes", Wire.encodeList(purposes, v0 -> v0 == null ? null : v0.toMap()));
        if (additionalProperties != null) additionalProperties.forEach(map::putIfAbsent);
        return map;
    }
}
