// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The webhook.test event, sent on demand to check an endpoint. Nobody subscribes to it.
 * @param additionalProperties Fields the spec does not name, kept as received.
 */
public record WebhookTestEvent(
        WebhookTestData data,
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
    public static final List<String> REQUIRED_FIELDS = List.of("data", "delivery", "id", "occurred_at", "organization_id", "sent_at", "source", "type", "version");
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of("data", "delivery", "id", "occurred_at", "organization_id", "sent_at", "source", "type", "version");

    /** Reads a decoded JSON object; returns null for null. */
    public static WebhookTestEvent fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new WebhookTestEvent(
                WebhookTestData.fromMap(Wire.obj(map.get("data"), "WebhookTestEvent.data")),
                WebhookDeliveryInfo.fromMap(Wire.obj(map.get("delivery"), "WebhookTestEvent.delivery")),
                Wire.str(map.get("id"), "WebhookTestEvent.id"),
                Wire.str(map.get("occurred_at"), "WebhookTestEvent.occurred_at"),
                Wire.str(map.get("organization_id"), "WebhookTestEvent.organization_id"),
                Wire.str(map.get("origin"), "WebhookTestEvent.origin"),
                Wire.str(map.get("sent_at"), "WebhookTestEvent.sent_at"),
                Wire.str(map.get("source"), "WebhookTestEvent.source"),
                Wire.str(map.get("type"), "WebhookTestEvent.type"),
                Wire.str(map.get("version"), "WebhookTestEvent.version"),
                Wire.except(map, java.util.Set.of("data", "delivery", "id", "occurred_at", "organization_id", "origin", "sent_at", "source", "type", "version")));
    }

    /** The JSON object to send: a required field always, as null when unset; an optional one only when set. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("data", data == null ? null : data.toMap());
        map.put("delivery", delivery == null ? null : delivery.toMap());
        map.put("id", id);
        map.put("occurred_at", occurredAt);
        map.put("organization_id", organizationId);
        Wire.put(map, "origin", origin);
        map.put("sent_at", sentAt);
        map.put("source", source);
        map.put("type", type);
        map.put("version", version);
        if (additionalProperties != null) additionalProperties.forEach(map::putIfAbsent);
        return map;
    }
}
