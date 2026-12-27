// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @param consentItemId The key to use in consentItemConsents.
 * @param isRequired True when the consent cannot be recorded without this item granted. A marketing item is never required.
 */
public record ConsentPointItem(
        String consentItemId,
        List<String> dataItems,
        String description,
        Boolean isRequired,
        String label) {
    /** The keys this object always has, by their wire names. A required key may still hold null where the field is nullable. */
    public static final List<String> REQUIRED_FIELDS = List.of("consent_item_id", "data_items", "description", "is_required", "label");
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of("consent_item_id", "description", "is_required", "label");

    /** Reads a decoded JSON object; returns null for null. */
    public static ConsentPointItem fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new ConsentPointItem(
                Wire.str(map.get("consent_item_id"), "ConsentPointItem.consent_item_id"),
                Wire.list(map.get("data_items"), "ConsentPointItem.data_items", v0 -> Wire.str(v0, "ConsentPointItem.data_items[]")),
                Wire.str(map.get("description"), "ConsentPointItem.description"),
                Wire.bool(map.get("is_required"), "ConsentPointItem.is_required"),
                Wire.str(map.get("label"), "ConsentPointItem.label"));
    }

    /** The JSON object to send: a required field always, as null when unset; an optional one only when set. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("consent_item_id", consentItemId);
        map.put("data_items", dataItems);
        map.put("description", description);
        map.put("is_required", isRequired);
        map.put("label", label);
        return map;
    }
}
