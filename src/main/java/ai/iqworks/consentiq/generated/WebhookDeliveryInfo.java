// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @param subscriptionId Null when the test is sent before the endpoint is saved.
 * @param additionalProperties Fields the spec does not name, kept as received.
 */
public record WebhookDeliveryInfo(
        String id,
        String subscriptionId,
        Map<String, Object> additionalProperties) {
    /** The keys this object always has, by their wire names. A required key may still hold null where the field is nullable. */
    public static final List<String> REQUIRED_FIELDS = List.of("id", "subscription_id");
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of("id");

    /** Reads a decoded JSON object; returns null for null. */
    public static WebhookDeliveryInfo fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new WebhookDeliveryInfo(
                Wire.str(map.get("id"), "WebhookDeliveryInfo.id"),
                Wire.str(map.get("subscription_id"), "WebhookDeliveryInfo.subscription_id"),
                Wire.except(map, java.util.Set.of("id", "subscription_id")));
    }

    /** The JSON object to send: a required field always, as null when unset; an optional one only when set. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", id);
        map.put("subscription_id", subscriptionId);
        if (additionalProperties != null) additionalProperties.forEach(map::putIfAbsent);
        return map;
    }
}
