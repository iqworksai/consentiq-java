// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Any webhook, read without knowing its type: the fallback for an event type added after this SDK was built.
 * @param additionalProperties Fields the spec does not name, kept as received.
 */
public record WebhookEvent(
        Map<String, Object> data,
        WebhookDeliveryInfo delivery,
        String id,
        String occurredAt,
        String organizationId,
        String origin,
        String sentAt,
        String source,
        String type,
        String version,
        Map<String, Object> additionalProperties) {
    /** The keys this object always has, by their wire names. A required key may still hold null where the field is nullable. */
    public static final List<String> REQUIRED_FIELDS = List.of("data", "id", "occurred_at", "organization_id", "source", "type", "version");
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of("data", "id", "occurred_at", "organization_id", "source", "type", "version");

    /** Reads a decoded JSON object; returns null for null. */
    public static WebhookEvent fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new WebhookEvent(
                Wire.map(map.get("data"), "WebhookEvent.data", v0 -> v0),
                WebhookDeliveryInfo.fromMap(Wire.obj(map.get("delivery"), "WebhookEvent.delivery")),
                Wire.str(map.get("id"), "WebhookEvent.id"),
                Wire.str(map.get("occurred_at"), "WebhookEvent.occurred_at"),
                Wire.str(map.get("organization_id"), "WebhookEvent.organization_id"),
                Wire.str(map.get("origin"), "WebhookEvent.origin"),
                Wire.str(map.get("sent_at"), "WebhookEvent.sent_at"),
                Wire.str(map.get("source"), "WebhookEvent.source"),
                Wire.str(map.get("type"), "WebhookEvent.type"),
                Wire.str(map.get("version"), "WebhookEvent.version"),
                Wire.except(map, java.util.Set.of("data", "delivery", "id", "occurred_at", "organization_id", "origin", "sent_at", "source", "type", "version")));
    }

    /** The JSON object to send: a required field always, as null when unset; an optional one only when set. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("data", data);
        Wire.put(map, "delivery", delivery == null ? null : delivery.toMap());
        map.put("id", id);
        map.put("occurred_at", occurredAt);
        map.put("organization_id", organizationId);
        Wire.put(map, "origin", origin);
        Wire.put(map, "sent_at", sentAt);
        map.put("source", source);
        map.put("type", type);
        map.put("version", version);
        if (additionalProperties != null) additionalProperties.forEach(map::putIfAbsent);
        return map;
    }
}
