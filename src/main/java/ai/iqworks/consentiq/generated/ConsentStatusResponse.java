// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @param consentId Only when skip is true and the identity token verified.
 * @param redirectUrl Only when skip is true and the identity token verified.
 * @param skip True when the person already holds a current consent with every required item granted.
 */
public record ConsentStatusResponse(
        String consentId,
        String redirectUrl,
        Boolean skip,
        Boolean success) {
    /** The keys this object always has, by their wire names. A required key may still hold null where the field is nullable. */
    public static final List<String> REQUIRED_FIELDS = List.of("skip", "success");
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of("skip", "success");

    /** Reads a decoded JSON object; returns null for null. */
    public static ConsentStatusResponse fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new ConsentStatusResponse(
                Wire.str(map.get("consentId"), "ConsentStatusResponse.consentId"),
                Wire.str(map.get("redirectUrl"), "ConsentStatusResponse.redirectUrl"),
                Wire.bool(map.get("skip"), "ConsentStatusResponse.skip"),
                Wire.bool(map.get("success"), "ConsentStatusResponse.success"));
    }

    /** The JSON object to send: a required field always, as null when unset; an optional one only when set. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        Wire.put(map, "consentId", consentId);
        Wire.put(map, "redirectUrl", redirectUrl);
        map.put("skip", skip);
        map.put("success", success);
        return map;
    }
}
