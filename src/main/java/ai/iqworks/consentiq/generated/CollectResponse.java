// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** @param redirectUrl Sent only for the hosted redirect and popup modes, so never in answer to mode api. */
public record CollectResponse(
        CapturedConsent consent,
        String consentId,
        String proofHash,
        String redirectUrl,
        Boolean success) {
    /** The keys this object always has, by their wire names. A required key may still hold null where the field is nullable. */
    public static final List<String> REQUIRED_FIELDS = List.of("consentId", "proofHash", "success");
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of("consentId", "proofHash", "success");

    /** Reads a decoded JSON object; returns null for null. */
    public static CollectResponse fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new CollectResponse(
                CapturedConsent.fromMap(Wire.obj(map.get("consent"), "CollectResponse.consent")),
                Wire.str(map.get("consentId"), "CollectResponse.consentId"),
                Wire.str(map.get("proofHash"), "CollectResponse.proofHash"),
                Wire.str(map.get("redirectUrl"), "CollectResponse.redirectUrl"),
                Wire.bool(map.get("success"), "CollectResponse.success"));
    }

    /** The JSON object to send: a required field always, as null when unset; an optional one only when set. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        Wire.put(map, "consent", consent == null ? null : consent.toMap());
        map.put("consentId", consentId);
        map.put("proofHash", proofHash);
        Wire.put(map, "redirectUrl", redirectUrl);
        map.put("success", success);
        return map;
    }
}
