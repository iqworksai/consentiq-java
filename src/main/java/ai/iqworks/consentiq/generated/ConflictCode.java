// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.Optional;

/** Sent as code on a 409 from collect with an Idempotency-Key. idempotency_in_progress: try again shortly. idempotency_key_reused: the key was used for a different request. */
public enum ConflictCode {
    IDEMPOTENCY_IN_PROGRESS("idempotency_in_progress"),
    IDEMPOTENCY_KEY_REUSED("idempotency_key_reused");

    private final String value;

    ConflictCode(String value) {
        this.value = value;
    }

    /** The value as the API sends it. */
    public String value() {
        return value;
    }

    /** Empty for a value this version of the SDK does not know. */
    public static Optional<ConflictCode> fromValue(String value) {
        for (ConflictCode item : values()) {
            if (item.value.equals(value)) return Optional.of(item);
        }
        return Optional.empty();
    }
}
