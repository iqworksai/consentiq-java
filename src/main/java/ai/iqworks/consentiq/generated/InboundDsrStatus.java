// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.Optional;

public enum InboundDsrStatus {
    COMPLETED("Completed"),
    REJECTED("Rejected");

    private final String value;

    InboundDsrStatus(String value) {
        this.value = value;
    }

    /** The value as the API sends it. */
    public String value() {
        return value;
    }

    /** Empty for a value this version of the SDK does not know. */
    public static Optional<InboundDsrStatus> fromValue(String value) {
        for (InboundDsrStatus item : values()) {
            if (item.value.equals(value)) return Optional.of(item);
        }
        return Optional.empty();
    }
}
