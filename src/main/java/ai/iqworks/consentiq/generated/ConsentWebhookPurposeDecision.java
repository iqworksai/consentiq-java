// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** @param additionalProperties Fields the spec does not name, kept as received. */
public record ConsentWebhookPurposeDecision(
        String consentItemId,
        Boolean isRequired,
        String label,
        String status,
        Map<String, Object> additionalProperties) {
    /** The keys this object always has, by their wire names. A required key may still hold null where the field is nullable. */
    public static final List<String> REQUIRED_FIELDS = List.of("consent_item_id", "is_required", "label", "status");
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of("consent_item_id", "status");

    /** Reads a decoded JSON object; returns null for null. */
    public static ConsentWebhookPurposeDecision fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new ConsentWebhookPurposeDecision(
                Wire.str(map.get("consent_item_id"), "ConsentWebhookPurposeDecision.consent_item_id"),
                Wire.bool(map.get("is_required"), "ConsentWebhookPurposeDecision.is_required"),
                Wire.str(map.get("label"), "ConsentWebhookPurposeDecision.label"),
                Wire.str(map.get("status"), "ConsentWebhookPurposeDecision.status"),
                Wire.except(map, java.util.Set.of("consent_item_id", "is_required", "label", "status")));
    }

    /** The JSON object to send: a required field always, as null when unset; an optional one only when set. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("consent_item_id", consentItemId);
        map.put("is_required", isRequired);
        map.put("label", label);
        map.put("status", status);
        if (additionalProperties != null) additionalProperties.forEach(map::putIfAbsent);
        return map;
    }
}
