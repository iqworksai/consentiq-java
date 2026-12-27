// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @param channel Where the person agreed. Shown on the record. Requires an API key.
 * @param consentItemConsents Consent item ID to granted (true) or declined (false). Required unless refusal is true.
 * @param email Required when the consent page identifies people by email.
 * @param evidenceRef Call ID, recording reference or conversation ID that proves the person agreed. Requires an API key.
 * @param identityToken A v2 identity token for this person and consent page, signed with the property's identity secret: v2.&lt;expiry unix seconds&gt;.&lt;hex HMAC-SHA512 of "&lt;identifier&gt;:&lt;consent point token&gt;:&lt;expiry&gt;"&gt;, expiring 1 to 3600 seconds from now. The record then shows the identity as verified by your organization. Required when the property requires a verified identity; a token that does not verify is refused, never ignored.
 * @param lang Language code the notice was presented in.
 * @param mode Server calls use api.
 * @param phone Caller number in E.164 form, for example +919876543210. Send phone or email, whichever the consent page identifies people by.
 * @param phoneCountry Two-letter country code, for example IN, for a phone number sent without its country code. Without it, your organization's country is used.
 * @param refusal Record an all-declined decision.
 * @param token The consent point token of the consent page.
 */
public record CollectRequest(
        String channel,
        Map<String, Boolean> consentItemConsents,
        String email,
        String evidenceRef,
        String identityToken,
        String lang,
        String mode,
        String phone,
        String phoneCountry,
        Boolean refusal,
        String token) {
    /** The keys this object always has, by their wire names. A required key may still hold null where the field is nullable. */
    public static final List<String> REQUIRED_FIELDS = List.of("mode", "token");
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of("mode", "token");

    /** Reads a decoded JSON object; returns null for null. */
    public static CollectRequest fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new CollectRequest(
                Wire.str(map.get("channel"), "CollectRequest.channel"),
                Wire.map(map.get("consentItemConsents"), "CollectRequest.consentItemConsents", v0 -> Wire.bool(v0, "CollectRequest.consentItemConsents{}")),
                Wire.str(map.get("email"), "CollectRequest.email"),
                Wire.str(map.get("evidenceRef"), "CollectRequest.evidenceRef"),
                Wire.str(map.get("identityToken"), "CollectRequest.identityToken"),
                Wire.str(map.get("lang"), "CollectRequest.lang"),
                Wire.str(map.get("mode"), "CollectRequest.mode"),
                Wire.str(map.get("phone"), "CollectRequest.phone"),
                Wire.str(map.get("phoneCountry"), "CollectRequest.phoneCountry"),
                Wire.bool(map.get("refusal"), "CollectRequest.refusal"),
                Wire.str(map.get("token"), "CollectRequest.token"));
    }

    /** The JSON object to send: a required field always, as null when unset; an optional one only when set. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        Wire.put(map, "channel", channel);
        Wire.put(map, "consentItemConsents", consentItemConsents);
        Wire.put(map, "email", email);
        Wire.put(map, "evidenceRef", evidenceRef);
        Wire.put(map, "identityToken", identityToken);
        Wire.put(map, "lang", lang);
        map.put("mode", mode);
        Wire.put(map, "phone", phone);
        Wire.put(map, "phoneCountry", phoneCountry);
        Wire.put(map, "refusal", refusal);
        map.put("token", token);
        return map;
    }
}
