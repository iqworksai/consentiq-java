// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.Optional;

public enum InboundStatus {
    ACCEPTED("accepted"),
    APPLIED("applied"),
    IGNORED("ignored");

    private final String value;

    InboundStatus(String value) {
        this.value = value;
    }

    /** The value as the API sends it. */
    public String value() {
        return value;
    }

    /** Empty for a value this version of the SDK does not know. */
    public static Optional<InboundStatus> fromValue(String value) {
        for (InboundStatus item : values()) {
            if (item.value.equals(value)) return Optional.of(item);
        }
        return Optional.empty();
    }
}
