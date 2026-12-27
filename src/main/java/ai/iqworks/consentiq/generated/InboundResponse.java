// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** @param eventId ConsentIQ's ID for the event. */
public record InboundResponse(
        Boolean duplicate,
        String eventId,
        String status,
        Boolean success) {
    /** The keys this object always has, by their wire names. A required key may still hold null where the field is nullable. */
    public static final List<String> REQUIRED_FIELDS = List.of("event_id", "status", "success");
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of("event_id", "status", "success");

    /** Reads a decoded JSON object; returns null for null. */
    public static InboundResponse fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new InboundResponse(
                Wire.bool(map.get("duplicate"), "InboundResponse.duplicate"),
                Wire.str(map.get("event_id"), "InboundResponse.event_id"),
                Wire.str(map.get("status"), "InboundResponse.status"),
                Wire.bool(map.get("success"), "InboundResponse.success"));
    }

    /** The JSON object to send: a required field always, as null when unset; an optional one only when set. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        Wire.put(map, "duplicate", duplicate);
        map.put("event_id", eventId);
        map.put("status", status);
        map.put("success", success);
        return map;
    }
}
