// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.Optional;

/** Every errorCode the endpoints here send. Each operation lists its own under x-error-codes. */
public enum ErrorCode {
    CAPTCHA_FAILED("CAPTCHA_FAILED"),
    CAPTCHA_REQUIRED("CAPTCHA_REQUIRED"),
    CONFLICT("CONFLICT"),
    FORBIDDEN("FORBIDDEN"),
    IDENTITY_NOT_VERIFIED("IDENTITY_NOT_VERIFIED"),
    INTERNAL_ERROR("INTERNAL_ERROR"),
    INVALID_INPUT("INVALID_INPUT"),
    MISSING_REQUIRED_FIELD("MISSING_REQUIRED_FIELD"),
    NOT_FOUND("NOT_FOUND"),
    ORIGIN_NOT_ALLOWED("ORIGIN_NOT_ALLOWED"),
    PAYLOAD_TOO_LARGE("PAYLOAD_TOO_LARGE"),
    RATE_LIMITED("RATE_LIMITED"),
    SERVICE_UNAVAILABLE("SERVICE_UNAVAILABLE"),
    UNAUTHORIZED("UNAUTHORIZED"),
    VALIDATION_ERROR("VALIDATION_ERROR");

    private final String value;

    ErrorCode(String value) {
        this.value = value;
    }

    /** The value as the API sends it. */
    public String value() {
        return value;
    }

    /** Empty for a value this version of the SDK does not know. */
    public static Optional<ErrorCode> fromValue(String value) {
        for (ErrorCode item : values()) {
            if (item.value.equals(value)) return Optional.of(item);
        }
        return Optional.empty();
    }
}
