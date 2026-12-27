// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** @param additionalProperties Fields the spec does not name, kept as received. */
public record ConsentPointContent(
        String childrenStatement,
        List<ConsentPointItem> consentItems,
        Map<String, Object> contact,
        Map<String, Object> customTags,
        ConsentPointContentDpo dpo,
        String intro,
        List<String> personalData,
        String purposeText,
        String retentionText,
        List<String> rights,
        String statement,
        String subtitle,
        Map<String, Object> ui,
        Map<String, Object> additionalProperties) {
    /** The keys this object always has, by their wire names. A required key may still hold null where the field is nullable. */
    public static final List<String> REQUIRED_FIELDS = List.of("consentItems", "dpo", "intro", "personalData", "purposeText", "rights", "statement", "subtitle");
    /** The required keys that are never null, by their wire names: the required fields the spec does not make nullable. */
    public static final List<String> NON_NULL_FIELDS = List.of("consentItems", "dpo", "intro", "personalData", "purposeText", "rights", "subtitle");

    /** Reads a decoded JSON object; returns null for null. */
    public static ConsentPointContent fromMap(Map<String, ?> map) {
        if (map == null) return null;
        return new ConsentPointContent(
                Wire.str(map.get("childrenStatement"), "ConsentPointContent.childrenStatement"),
                Wire.list(map.get("consentItems"), "ConsentPointContent.consentItems", v0 -> ConsentPointItem.fromMap(Wire.obj(v0, "ConsentPointContent.consentItems[]"))),
                Wire.map(map.get("contact"), "ConsentPointContent.contact", v0 -> v0),
                Wire.map(map.get("customTags"), "ConsentPointContent.customTags", v0 -> v0),
                ConsentPointContentDpo.fromMap(Wire.obj(map.get("dpo"), "ConsentPointContent.dpo")),
                Wire.str(map.get("intro"), "ConsentPointContent.intro"),
                Wire.list(map.get("personalData"), "ConsentPointContent.personalData", v0 -> Wire.str(v0, "ConsentPointContent.personalData[]")),
                Wire.str(map.get("purposeText"), "ConsentPointContent.purposeText"),
                Wire.str(map.get("retentionText"), "ConsentPointContent.retentionText"),
                Wire.list(map.get("rights"), "ConsentPointContent.rights", v0 -> Wire.str(v0, "ConsentPointContent.rights[]")),
                Wire.str(map.get("statement"), "ConsentPointContent.statement"),
                Wire.str(map.get("subtitle"), "ConsentPointContent.subtitle"),
                Wire.map(map.get("ui"), "ConsentPointContent.ui", v0 -> v0),
                Wire.except(map, java.util.Set.of("childrenStatement", "consentItems", "contact", "customTags", "dpo", "intro", "personalData", "purposeText", "retentionText", "rights", "statement", "subtitle", "ui")));
    }

    /** The JSON object to send: a required field always, as null when unset; an optional one only when set. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        Wire.put(map, "childrenStatement", childrenStatement);
        map.put("consentItems", Wire.encodeList(consentItems, v0 -> v0 == null ? null : v0.toMap()));
        Wire.put(map, "contact", contact);
        Wire.put(map, "customTags", customTags);
        map.put("dpo", dpo == null ? null : dpo.toMap());
        map.put("intro", intro);
        map.put("personalData", personalData);
        map.put("purposeText", purposeText);
        Wire.put(map, "retentionText", retentionText);
        map.put("rights", rights);
        map.put("statement", statement);
        map.put("subtitle", subtitle);
        Wire.put(map, "ui", ui);
        if (additionalProperties != null) additionalProperties.forEach(map::putIfAbsent);
        return map;
    }
}
