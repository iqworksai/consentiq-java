// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record CapturedConsentDecisions(
        List<CapturedPurposeDecision> purposes) {
    /** The keys this object always has, by their wire names. A required key may still hold null where the field is nullable. */
    public static final List<String> REQUIRED_FIELDS = List.of("purposes");
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of("purposes");

    /** Reads a decoded JSON object; returns null for null. */
    public static CapturedConsentDecisions fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new CapturedConsentDecisions(
                Wire.list(map.get("purposes"), "CapturedConsentDecisions.purposes", v0 -> CapturedPurposeDecision.fromMap(Wire.obj(v0, "CapturedConsentDecisions.purposes[]"))));
    }

    /** The JSON object to send: a required field always, as null when unset; an optional one only when set. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("purposes", Wire.encodeList(purposes, v0 -> v0 == null ? null : v0.toMap()));
        return map;
    }
}
