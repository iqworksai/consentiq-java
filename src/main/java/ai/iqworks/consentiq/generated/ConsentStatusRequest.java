// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @param captchaToken Browser callers without an identityToken, after a 428.
 * @param email Accepted in place of identifier on an email page.
 * @param identifier The person's email or phone number, whichever the consent page identifies people by. A server sends a phone number in E.164 form.
 * @param identityToken A v2 identity token for this identifier and consent point. Required from a server.
 * @param phone Accepted in place of identifier on a phone page.
 * @param phoneCountry Two-letter country code for a phone number sent without its country code.
 * @param redirect Which of the consent page's redirects to return as redirectUrl. Used only when the identity token verifies.
 * @param token The consent point token of the consent page.
 */
public record ConsentStatusRequest(
        String captchaToken,
        String email,
        String identifier,
        String identityToken,
        String phone,
        String phoneCountry,
        String redirect,
        String token) {
    /** The keys this object always has, by their wire names. A required key may still hold null where the field is nullable. */
    public static final List<String> REQUIRED_FIELDS = List.of("token");
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of("token");

    /** Reads a decoded JSON object; returns null for null. */
    public static ConsentStatusRequest fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new ConsentStatusRequest(
                Wire.str(map.get("captchaToken"), "ConsentStatusRequest.captchaToken"),
                Wire.str(map.get("email"), "ConsentStatusRequest.email"),
                Wire.str(map.get("identifier"), "ConsentStatusRequest.identifier"),
                Wire.str(map.get("identityToken"), "ConsentStatusRequest.identityToken"),
                Wire.str(map.get("phone"), "ConsentStatusRequest.phone"),
                Wire.str(map.get("phoneCountry"), "ConsentStatusRequest.phoneCountry"),
                Wire.str(map.get("redirect"), "ConsentStatusRequest.redirect"),
                Wire.str(map.get("token"), "ConsentStatusRequest.token"));
    }

    /** The JSON object to send: a required field always, as null when unset; an optional one only when set. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        Wire.put(map, "captchaToken", captchaToken);
        Wire.put(map, "email", email);
        Wire.put(map, "identifier", identifier);
        Wire.put(map, "identityToken", identityToken);
        Wire.put(map, "phone", phone);
        Wire.put(map, "phoneCountry", phoneCountry);
        Wire.put(map, "redirect", redirect);
        map.put("token", token);
        return map;
    }
}
