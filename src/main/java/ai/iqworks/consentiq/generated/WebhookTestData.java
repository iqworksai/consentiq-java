// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** @param additionalProperties Fields the spec does not name, kept as received. */
public record WebhookTestData(
        String consentMethod,
        String consentRecordId,
        String geoCountry,
        String message,
        String regulationApplied,
        String subjectEmailHash,
        String subjectId,
        Boolean test,
        Map<String, Object> additionalProperties) {
    /** The keys this object always has, by their wire names. A required key may still hold null where the field is nullable. */
    public static final List<String> REQUIRED_FIELDS = List.of("message", "test");
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of("message", "test");

    /** Reads a decoded JSON object; returns null for null. */
    public static WebhookTestData fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new WebhookTestData(
                Wire.str(map.get("consent_method"), "WebhookTestData.consent_method"),
                Wire.str(map.get("consent_record_id"), "WebhookTestData.consent_record_id"),
                Wire.str(map.get("geo_country"), "WebhookTestData.geo_country"),
                Wire.str(map.get("message"), "WebhookTestData.message"),
                Wire.str(map.get("regulation_applied"), "WebhookTestData.regulation_applied"),
                Wire.str(map.get("subject_email_hash"), "WebhookTestData.subject_email_hash"),
                Wire.str(map.get("subject_id"), "WebhookTestData.subject_id"),
                Wire.bool(map.get("test"), "WebhookTestData.test"),
                Wire.except(map, java.util.Set.of("consent_method", "consent_record_id", "geo_country", "message", "regulation_applied", "subject_email_hash", "subject_id", "test")));
    }

    /** The JSON object to send: a required field always, as null when unset; an optional one only when set. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        Wire.put(map, "consent_method", consentMethod);
        Wire.put(map, "consent_record_id", consentRecordId);
        Wire.put(map, "geo_country", geoCountry);
        map.put("message", message);
        Wire.put(map, "regulation_applied", regulationApplied);
        Wire.put(map, "subject_email_hash", subjectEmailHash);
        Wire.put(map, "subject_id", subjectId);
        map.put("test", test);
        if (additionalProperties != null) additionalProperties.forEach(map::putIfAbsent);
        return map;
    }
}
