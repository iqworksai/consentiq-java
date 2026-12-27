// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Fields not named here are also sent; a client must ignore what it does not know.
 * @param consentItems The same as content.consentItems.
 * @param defaultCountry The caller's country, when it could be worked out.
 * @param identifierType Which identifier collect needs for this page.
 * @param lang The language this answer is in.
 * @param purposes Older name for consentItems, with purpose_id for consent_item_id. Use consentItems.
 * @param recordRefusals Whether collect accepts refusal: true.
 * @param skipIfGranted Whether consent-status answers a caller without an identity token.
 * @param additionalProperties Fields the spec does not name, kept as received.
 */
public record ConsentPoint(
        ConsentPointBranding branding,
        Map<String, String> childrenStatementByLang,
        List<ConsentPointItem> consentItems,
        String consentVariant,
        ConsentPointContent content,
        String defaultCountry,
        String defaultLanguage,
        String dir,
        Map<String, String> disabledStatementByLang,
        String fiduciaryLabel,
        Boolean guardianVerificationStrict,
        String identifierType,
        Boolean identityVerificationEnabled,
        Boolean isRtl,
        Boolean kiosk,
        String lang,
        List<ConsentPointLanguage> languages,
        String minKioskVersion,
        String mode,
        Map<String, String> noticeByLang,
        String noticeUrl,
        String preferenceCenterUrl,
        @Deprecated List<Map<String, Object>> purposes,
        Boolean readAloud,
        Boolean recordRefusals,
        String regulationLabel,
        Boolean requireCaptcha,
        Boolean skipIfGranted,
        Map<String, String> statementByLang,
        Boolean success,
        String token,
        String turnstileSiteKey,
        Map<String, Object> additionalProperties) {
    /** The keys this object always has, by their wire names. A required key may still hold null where the field is nullable. */
    public static final List<String> REQUIRED_FIELDS = List.of("branding", "consentItems", "consentVariant", "content", "defaultLanguage", "dir", "identifierType", "isRtl", "lang", "languages", "mode", "recordRefusals", "requireCaptcha", "skipIfGranted", "success", "token");
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of("branding", "consentItems", "consentVariant", "content", "defaultLanguage", "dir", "identifierType", "isRtl", "lang", "languages", "mode", "recordRefusals", "requireCaptcha", "skipIfGranted", "success", "token");

    /** Reads a decoded JSON object; returns null for null. */
    public static ConsentPoint fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new ConsentPoint(
                ConsentPointBranding.fromMap(Wire.obj(map.get("branding"), "ConsentPoint.branding")),
                Wire.map(map.get("childrenStatementByLang"), "ConsentPoint.childrenStatementByLang", v0 -> Wire.str(v0, "ConsentPoint.childrenStatementByLang{}")),
                Wire.list(map.get("consentItems"), "ConsentPoint.consentItems", v0 -> ConsentPointItem.fromMap(Wire.obj(v0, "ConsentPoint.consentItems[]"))),
                Wire.str(map.get("consentVariant"), "ConsentPoint.consentVariant"),
                ConsentPointContent.fromMap(Wire.obj(map.get("content"), "ConsentPoint.content")),
                Wire.str(map.get("defaultCountry"), "ConsentPoint.defaultCountry"),
                Wire.str(map.get("defaultLanguage"), "ConsentPoint.defaultLanguage"),
                Wire.str(map.get("dir"), "ConsentPoint.dir"),
                Wire.map(map.get("disabledStatementByLang"), "ConsentPoint.disabledStatementByLang", v0 -> Wire.str(v0, "ConsentPoint.disabledStatementByLang{}")),
                Wire.str(map.get("fiduciaryLabel"), "ConsentPoint.fiduciaryLabel"),
                Wire.bool(map.get("guardianVerificationStrict"), "ConsentPoint.guardianVerificationStrict"),
                Wire.str(map.get("identifierType"), "ConsentPoint.identifierType"),
                Wire.bool(map.get("identityVerificationEnabled"), "ConsentPoint.identityVerificationEnabled"),
                Wire.bool(map.get("isRtl"), "ConsentPoint.isRtl"),
                Wire.bool(map.get("kiosk"), "ConsentPoint.kiosk"),
                Wire.str(map.get("lang"), "ConsentPoint.lang"),
                Wire.list(map.get("languages"), "ConsentPoint.languages", v0 -> ConsentPointLanguage.fromMap(Wire.obj(v0, "ConsentPoint.languages[]"))),
                Wire.str(map.get("minKioskVersion"), "ConsentPoint.minKioskVersion"),
                Wire.str(map.get("mode"), "ConsentPoint.mode"),
                Wire.map(map.get("noticeByLang"), "ConsentPoint.noticeByLang", v0 -> Wire.str(v0, "ConsentPoint.noticeByLang{}")),
                Wire.str(map.get("noticeUrl"), "ConsentPoint.noticeUrl"),
                Wire.str(map.get("preferenceCenterUrl"), "ConsentPoint.preferenceCenterUrl"),
                Wire.list(map.get("purposes"), "ConsentPoint.purposes", v0 -> Wire.map(v0, "ConsentPoint.purposes[]", v1 -> v1)),
                Wire.bool(map.get("readAloud"), "ConsentPoint.readAloud"),
                Wire.bool(map.get("recordRefusals"), "ConsentPoint.recordRefusals"),
                Wire.str(map.get("regulationLabel"), "ConsentPoint.regulationLabel"),
                Wire.bool(map.get("requireCaptcha"), "ConsentPoint.requireCaptcha"),
                Wire.bool(map.get("skipIfGranted"), "ConsentPoint.skipIfGranted"),
                Wire.map(map.get("statementByLang"), "ConsentPoint.statementByLang", v0 -> Wire.str(v0, "ConsentPoint.statementByLang{}")),
                Wire.bool(map.get("success"), "ConsentPoint.success"),
                Wire.str(map.get("token"), "ConsentPoint.token"),
                Wire.str(map.get("turnstileSiteKey"), "ConsentPoint.turnstileSiteKey"),
                Wire.except(map, java.util.Set.of("branding", "childrenStatementByLang", "consentItems", "consentVariant", "content", "defaultCountry", "defaultLanguage", "dir", "disabledStatementByLang", "fiduciaryLabel", "guardianVerificationStrict", "identifierType", "identityVerificationEnabled", "isRtl", "kiosk", "lang", "languages", "minKioskVersion", "mode", "noticeByLang", "noticeUrl", "preferenceCenterUrl", "purposes", "readAloud", "recordRefusals", "regulationLabel", "requireCaptcha", "skipIfGranted", "statementByLang", "success", "token", "turnstileSiteKey")));
    }

    /** The JSON object to send: a required field always, as null when unset; an optional one only when set. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("branding", branding == null ? null : branding.toMap());
        Wire.put(map, "childrenStatementByLang", childrenStatementByLang);
        map.put("consentItems", Wire.encodeList(consentItems, v0 -> v0 == null ? null : v0.toMap()));
        map.put("consentVariant", consentVariant);
        map.put("content", content == null ? null : content.toMap());
        Wire.put(map, "defaultCountry", defaultCountry);
        map.put("defaultLanguage", defaultLanguage);
        map.put("dir", dir);
        Wire.put(map, "disabledStatementByLang", disabledStatementByLang);
        Wire.put(map, "fiduciaryLabel", fiduciaryLabel);
        Wire.put(map, "guardianVerificationStrict", guardianVerificationStrict);
        map.put("identifierType", identifierType);
        Wire.put(map, "identityVerificationEnabled", identityVerificationEnabled);
        map.put("isRtl", isRtl);
        Wire.put(map, "kiosk", kiosk);
        map.put("lang", lang);
        map.put("languages", Wire.encodeList(languages, v0 -> v0 == null ? null : v0.toMap()));
        Wire.put(map, "minKioskVersion", minKioskVersion);
        map.put("mode", mode);
        Wire.put(map, "noticeByLang", noticeByLang);
        Wire.put(map, "noticeUrl", noticeUrl);
        Wire.put(map, "preferenceCenterUrl", preferenceCenterUrl);
        Wire.put(map, "purposes", purposes);
        Wire.put(map, "readAloud", readAloud);
        map.put("recordRefusals", recordRefusals);
        Wire.put(map, "regulationLabel", regulationLabel);
        map.put("requireCaptcha", requireCaptcha);
        map.put("skipIfGranted", skipIfGranted);
        Wire.put(map, "statementByLang", statementByLang);
        map.put("success", success);
        map.put("token", token);
        Wire.put(map, "turnstileSiteKey", turnstileSiteKey);
        if (additionalProperties != null) additionalProperties.forEach(map::putIfAbsent);
        return map;
    }
}
