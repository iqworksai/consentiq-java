// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * An RFC 9457 problem details body. Its HTTP status always matches errorCode.
 * @param detail What went wrong, in a sentence.
 * @param error The same text as detail, kept for clients that read it, or an ErrorReason.
 * @param errorCode A stable code to branch on.
 * @param field The request field at fault, when there is one.
 * @param status The HTTP status code.
 * @param title The HTTP status phrase, for example Not Found.
 */
public record Problem(
        String code,
        String detail,
        String error,
        String errorCode,
        String field,
        Long status,
        Boolean success,
        String title,
        String type) {
    /** The keys this object always has, by their wire names. A required key may still hold null where the field is nullable. */
    public static final List<String> REQUIRED_FIELDS = List.of("detail", "error", "errorCode", "status", "success", "title", "type");
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of("detail", "error", "errorCode", "status", "success", "title", "type");

    /** Reads a decoded JSON object; returns null for null. */
    public static Problem fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new Problem(
                Wire.str(map.get("code"), "Problem.code"),
                Wire.str(map.get("detail"), "Problem.detail"),
                Wire.str(map.get("error"), "Problem.error"),
                Wire.str(map.get("errorCode"), "Problem.errorCode"),
                Wire.str(map.get("field"), "Problem.field"),
                Wire.integer(map.get("status"), "Problem.status"),
                Wire.bool(map.get("success"), "Problem.success"),
                Wire.str(map.get("title"), "Problem.title"),
                Wire.str(map.get("type"), "Problem.type"));
    }

    /** The JSON object to send: a required field always, as null when unset; an optional one only when set. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        Wire.put(map, "code", code);
        map.put("detail", detail);
        map.put("error", error);
        map.put("errorCode", errorCode);
        Wire.put(map, "field", field);
        map.put("status", status);
        map.put("success", success);
        map.put("title", title);
        map.put("type", type);
        return map;
    }
}
