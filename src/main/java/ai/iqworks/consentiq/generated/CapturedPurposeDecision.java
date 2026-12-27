// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record CapturedPurposeDecision(
        String consentItemId,
        Boolean isRequired,
        String label,
        String status) {
    /** The keys this object always has, by their wire names. A required key may still hold null where the field is nullable. */
    public static final List<String> REQUIRED_FIELDS = List.of("consentItemId", "isRequired", "label", "status");
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of("consentItemId", "isRequired", "status");

    /** Reads a decoded JSON object; returns null for null. */
    public static CapturedPurposeDecision fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new CapturedPurposeDecision(
                Wire.str(map.get("consentItemId"), "CapturedPurposeDecision.consentItemId"),
                Wire.bool(map.get("isRequired"), "CapturedPurposeDecision.isRequired"),
                Wire.str(map.get("label"), "CapturedPurposeDecision.label"),
                Wire.str(map.get("status"), "CapturedPurposeDecision.status"));
    }

    /** The JSON object to send: a required field always, as null when unset; an optional one only when set. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("consentItemId", consentItemId);
        map.put("isRequired", isRequired);
        map.put("label", label);
        map.put("status", status);
        return map;
    }
}
