// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.Optional;

/** Why a receiver refuses a webhook. The SDK test vectors use these as their expected outcomes. */
public enum WebhookVerificationFailure {
    INVALID_PAYLOAD("invalid_payload"),
    MALFORMED_SIGNATURE("malformed_signature"),
    MISSING_SIGNATURE("missing_signature"),
    SIGNATURE_MISMATCH("signature_mismatch"),
    TIMESTAMP_OUT_OF_TOLERANCE("timestamp_out_of_tolerance");

    private final String value;

    WebhookVerificationFailure(String value) {
        this.value = value;
    }

    /** The value as the API sends it. */
    public String value() {
        return value;
    }

    /** Empty for a value this version of the SDK does not know. */
    public static Optional<WebhookVerificationFailure> fromValue(String value) {
        for (WebhookVerificationFailure item : values()) {
            if (item.value.equals(value)) return Optional.of(item);
        }
        return Optional.empty();
    }
}
