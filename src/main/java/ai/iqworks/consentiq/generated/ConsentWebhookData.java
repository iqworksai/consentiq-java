// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The data of a consent.* webhook. Data-blind: identifiers arrive only as hashes.
 * @param cookieNotice The cookie notice version the person saw.
 * @param privacyNotice The privacy notice version the person saw.
 * @param propertyKey The property's public key.
 * @param subjectId The pseudonymous subject key.
 * @param supersedesRecordId The record this one replaced, on consent.updated and consent.withdrawn.
 * @param additionalProperties Fields the spec does not name, kept as received.
 */
public record ConsentWebhookData(
        String auditLogId,
        String changeSource,
        ConsentWebhookChanges changed,
        String consentMethod,
        String consentPageId,
        String consentRecordId,
        String consentedAt,
        ConsentWebhookNotice cookieNotice,
        ConsentWebhookDecisions decisions,
        String expiresAt,
        String firstConsentedAt,
        String geoCountry,
        ConsentWebhookNotice privacyNotice,
        ConsentWebhookProof proof,
        String propertyId,
        String propertyKey,
        String regulationApplied,
        String subjectEmailHash,
        String subjectId,
        String subjectPhoneHash,
        String subjectType,
        String supersedesRecordId,
        Map<String, Object> additionalProperties) {
    /** The keys this object always has, by their wire names. A required key may still hold null where the field is nullable. */
    public static final List<String> REQUIRED_FIELDS = List.of("audit_log_id", "change_source", "changed", "consent_method", "consent_page_id", "consent_record_id", "consented_at", "cookie_notice", "decisions", "expires_at", "first_consented_at", "geo_country", "privacy_notice", "proof", "property_id", "property_key", "regulation_applied", "subject_email_hash", "subject_id", "subject_phone_hash", "subject_type", "supersedes_record_id");
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of("audit_log_id", "changed", "consent_record_id", "consented_at", "decisions", "proof", "property_id", "property_key", "subject_id");

    /** Reads a decoded JSON object; returns null for null. */
    public static ConsentWebhookData fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new ConsentWebhookData(
                Wire.str(map.get("audit_log_id"), "ConsentWebhookData.audit_log_id"),
                Wire.str(map.get("change_source"), "ConsentWebhookData.change_source"),
                ConsentWebhookChanges.fromMap(Wire.obj(map.get("changed"), "ConsentWebhookData.changed")),
                Wire.str(map.get("consent_method"), "ConsentWebhookData.consent_method"),
                Wire.str(map.get("consent_page_id"), "ConsentWebhookData.consent_page_id"),
                Wire.str(map.get("consent_record_id"), "ConsentWebhookData.consent_record_id"),
                Wire.str(map.get("consented_at"), "ConsentWebhookData.consented_at"),
                ConsentWebhookNotice.fromMap(Wire.obj(map.get("cookie_notice"), "ConsentWebhookData.cookie_notice")),
                ConsentWebhookDecisions.fromMap(Wire.obj(map.get("decisions"), "ConsentWebhookData.decisions")),
                Wire.str(map.get("expires_at"), "ConsentWebhookData.expires_at"),
                Wire.str(map.get("first_consented_at"), "ConsentWebhookData.first_consented_at"),
                Wire.str(map.get("geo_country"), "ConsentWebhookData.geo_country"),
                ConsentWebhookNotice.fromMap(Wire.obj(map.get("privacy_notice"), "ConsentWebhookData.privacy_notice")),
                ConsentWebhookProof.fromMap(Wire.obj(map.get("proof"), "ConsentWebhookData.proof")),
                Wire.str(map.get("property_id"), "ConsentWebhookData.property_id"),
                Wire.str(map.get("property_key"), "ConsentWebhookData.property_key"),
                Wire.str(map.get("regulation_applied"), "ConsentWebhookData.regulation_applied"),
                Wire.str(map.get("subject_email_hash"), "ConsentWebhookData.subject_email_hash"),
                Wire.str(map.get("subject_id"), "ConsentWebhookData.subject_id"),
                Wire.str(map.get("subject_phone_hash"), "ConsentWebhookData.subject_phone_hash"),
                Wire.str(map.get("subject_type"), "ConsentWebhookData.subject_type"),
                Wire.str(map.get("supersedes_record_id"), "ConsentWebhookData.supersedes_record_id"),
                Wire.except(map, java.util.Set.of("audit_log_id", "change_source", "changed", "consent_method", "consent_page_id", "consent_record_id", "consented_at", "cookie_notice", "decisions", "expires_at", "first_consented_at", "geo_country", "privacy_notice", "proof", "property_id", "property_key", "regulation_applied", "subject_email_hash", "subject_id", "subject_phone_hash", "subject_type", "supersedes_record_id")));
    }

    /** The JSON object to send: a required field always, as null when unset; an optional one only when set. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("audit_log_id", auditLogId);
        map.put("change_source", changeSource);
        map.put("changed", changed == null ? null : changed.toMap());
        map.put("consent_method", consentMethod);
        map.put("consent_page_id", consentPageId);
        map.put("consent_record_id", consentRecordId);
        map.put("consented_at", consentedAt);
        map.put("cookie_notice", cookieNotice == null ? null : cookieNotice.toMap());
        map.put("decisions", decisions == null ? null : decisions.toMap());
        map.put("expires_at", expiresAt);
        map.put("first_consented_at", firstConsentedAt);
        map.put("geo_country", geoCountry);
        map.put("privacy_notice", privacyNotice == null ? null : privacyNotice.toMap());
        map.put("proof", proof == null ? null : proof.toMap());
        map.put("property_id", propertyId);
        map.put("property_key", propertyKey);
        map.put("regulation_applied", regulationApplied);
        map.put("subject_email_hash", subjectEmailHash);
        map.put("subject_id", subjectId);
        map.put("subject_phone_hash", subjectPhoneHash);
        map.put("subject_type", subjectType);
        map.put("supersedes_record_id", supersedesRecordId);
        if (additionalProperties != null) additionalProperties.forEach(map::putIfAbsent);
        return map;
    }
}
