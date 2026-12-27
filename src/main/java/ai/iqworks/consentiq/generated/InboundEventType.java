// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.Optional;

public enum InboundEventType {
    CONSENT_ASSERTED("consent.asserted"),
    CONSENT_WITHDRAWN("consent.withdrawn"),
    DSR_STATUS_UPDATE("dsr.status_update");

    private final String value;

    InboundEventType(String value) {
        this.value = value;
    }

    /** The value as the API sends it. */
    public String value() {
        return value;
    }

    /** Empty for a value this version of the SDK does not know. */
    public static Optional<InboundEventType> fromValue(String value) {
        for (InboundEventType item : values()) {
            if (item.value.equals(value)) return Optional.of(item);
        }
        return Optional.empty();
    }
}
