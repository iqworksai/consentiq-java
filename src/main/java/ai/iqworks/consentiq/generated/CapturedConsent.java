// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** What was recorded. Sent with a new save; an answer replayed for an Idempotency-Key leaves it out. */
public record CapturedConsent(
        String consentMethod,
        String consentPageId,
        String consentedAt,
        CapturedConsentDecisions decisions,
        String geoCountry,
        CapturedConsentPrivacyNotice privacyNotice,
        String propertyKey,
        String regulationApplied) {
    /** The keys this object always has, by their wire names. A required key may still hold null where the field is nullable. */
    public static final List<String> REQUIRED_FIELDS = List.of("consentMethod", "consentPageId", "consentedAt", "decisions", "geoCountry", "privacyNotice", "propertyKey", "regulationApplied");
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of("consentMethod", "consentPageId", "consentedAt", "decisions", "privacyNotice", "propertyKey", "regulationApplied");

    /** Reads a decoded JSON object; returns null for null. */
    public static CapturedConsent fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new CapturedConsent(
                Wire.str(map.get("consentMethod"), "CapturedConsent.consentMethod"),
                Wire.str(map.get("consentPageId"), "CapturedConsent.consentPageId"),
                Wire.str(map.get("consentedAt"), "CapturedConsent.consentedAt"),
                CapturedConsentDecisions.fromMap(Wire.obj(map.get("decisions"), "CapturedConsent.decisions")),
                Wire.str(map.get("geoCountry"), "CapturedConsent.geoCountry"),
                CapturedConsentPrivacyNotice.fromMap(Wire.obj(map.get("privacyNotice"), "CapturedConsent.privacyNotice")),
                Wire.str(map.get("propertyKey"), "CapturedConsent.propertyKey"),
                Wire.str(map.get("regulationApplied"), "CapturedConsent.regulationApplied"));
    }

    /** The JSON object to send: a required field always, as null when unset; an optional one only when set. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("consentMethod", consentMethod);
        map.put("consentPageId", consentPageId);
        map.put("consentedAt", consentedAt);
        map.put("decisions", decisions == null ? null : decisions.toMap());
        map.put("geoCountry", geoCountry);
        map.put("privacyNotice", privacyNotice == null ? null : privacyNotice.toMap());
        map.put("propertyKey", propertyKey);
        map.put("regulationApplied", regulationApplied);
        return map;
    }
}
