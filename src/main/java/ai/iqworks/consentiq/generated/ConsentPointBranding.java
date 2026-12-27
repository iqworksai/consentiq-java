// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** @param additionalProperties Fields the spec does not name, kept as received. */
public record ConsentPointBranding(
        String companyName,
        String logoUrl,
        Map<String, Object> presentation,
        Map<String, Object> additionalProperties) {
    /** The keys this object always has, by their wire names. A required key may still hold null where the field is nullable. */
    public static final List<String> REQUIRED_FIELDS = List.of();
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of();

    /** Reads a decoded JSON object; returns null for null. */
    public static ConsentPointBranding fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new ConsentPointBranding(
                Wire.str(map.get("companyName"), "ConsentPointBranding.companyName"),
                Wire.str(map.get("logoUrl"), "ConsentPointBranding.logoUrl"),
                Wire.map(map.get("presentation"), "ConsentPointBranding.presentation", v0 -> v0),
                Wire.except(map, java.util.Set.of("companyName", "logoUrl", "presentation")));
    }

    /** The JSON object to send: a required field always, as null when unset; an optional one only when set. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        Wire.put(map, "companyName", companyName);
        Wire.put(map, "logoUrl", logoUrl);
        Wire.put(map, "presentation", presentation);
        if (additionalProperties != null) additionalProperties.forEach(map::putIfAbsent);
        return map;
    }
}
