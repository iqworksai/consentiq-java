// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Any consent.* webhook.
 * @param id The event id; the same on every retry and replay, so a receiver can drop duplicates.
 * @param origin Where the event was raised: "database" for an event raised when a record changes.
 * @param type The event type. Kept a string so a receiver built today still parses an event type added later.
 * @param version The webhook contract version, a date in YYYY-MM-DD form. A new version is announced when the contract changes.
 * @param additionalProperties Fields the spec does not name, kept as received.
 */
public record ConsentWebhookEvent(
        ConsentWebhookData data,
        WebhookEventDelivery delivery,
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
    public static final List<String> REQUIRED_FIELDS = List.of("data", "delivery", "id", "occurred_at", "organization_id", "origin", "sent_at", "source", "type", "version");
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of("data", "delivery", "id", "occurred_at", "organization_id", "origin", "sent_at", "source", "type", "version");

    /** Reads a decoded JSON object; returns null for null. */
    public static ConsentWebhookEvent fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new ConsentWebhookEvent(
                ConsentWebhookData.fromMap(Wire.obj(map.get("data"), "ConsentWebhookEvent.data")),
                WebhookEventDelivery.fromMap(Wire.obj(map.get("delivery"), "ConsentWebhookEvent.delivery")),
                Wire.str(map.get("id"), "ConsentWebhookEvent.id"),
                Wire.str(map.get("occurred_at"), "ConsentWebhookEvent.occurred_at"),
                Wire.str(map.get("organization_id"), "ConsentWebhookEvent.organization_id"),
                Wire.str(map.get("origin"), "ConsentWebhookEvent.origin"),
                Wire.str(map.get("sent_at"), "ConsentWebhookEvent.sent_at"),
                Wire.str(map.get("source"), "ConsentWebhookEvent.source"),
                Wire.str(map.get("type"), "ConsentWebhookEvent.type"),
                Wire.str(map.get("version"), "ConsentWebhookEvent.version"),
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
        map.put("origin", origin);
        map.put("sent_at", sentAt);
        map.put("source", source);
        map.put("type", type);
        map.put("version", version);
        if (additionalProperties != null) additionalProperties.forEach(map::putIfAbsent);
        return map;
    }
}
