// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @param decisions Consent events: consent item ID to true (granted) or false (withdrawn).
 * @param eventId Your own ID for the event. A resend with the same ID is not applied twice.
 * @param identifier Consent events: the person, by email or phone number.
 * @param occurredAt When it happened in your system. Defaults to now.
 * @param requestId dsr.status_update: the ID ConsentIQ shows for the request, such as DSR-0042.
 * @param status dsr.status_update: the new status.
 * @param type The endpoint must be set to accept this type.
 */
public record InboundEvent(
        Map<String, Boolean> decisions,
        String eventId,
        InboundIdentifier identifier,
        String occurredAt,
        String requestId,
        String status,
        String type) {
    /** The keys this object always has, by their wire names. A required key may still hold null where the field is nullable. */
    public static final List<String> REQUIRED_FIELDS = List.of("event_id", "type");
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of("event_id", "type");

    /** Reads a decoded JSON object; returns null for null. */
    public static InboundEvent fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new InboundEvent(
                Wire.map(map.get("decisions"), "InboundEvent.decisions", v0 -> Wire.bool(v0, "InboundEvent.decisions{}")),
                Wire.str(map.get("event_id"), "InboundEvent.event_id"),
                InboundIdentifier.fromMap(Wire.obj(map.get("identifier"), "InboundEvent.identifier")),
                Wire.str(map.get("occurred_at"), "InboundEvent.occurred_at"),
                Wire.str(map.get("request_id"), "InboundEvent.request_id"),
                Wire.str(map.get("status"), "InboundEvent.status"),
                Wire.str(map.get("type"), "InboundEvent.type"));
    }

    /** The JSON object to send: a required field always, as null when unset; an optional one only when set. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        Wire.put(map, "decisions", decisions);
        map.put("event_id", eventId);
        Wire.put(map, "identifier", identifier == null ? null : identifier.toMap());
        Wire.put(map, "occurred_at", occurredAt);
        Wire.put(map, "request_id", requestId);
        Wire.put(map, "status", status);
        map.put("type", type);
        return map;
    }
}
