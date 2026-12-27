// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.Optional;

/** A machine-readable error value some answers carry in place of prose. captcha_required: show a captcha and send the same request again with captchaToken. */
public enum ErrorReason {
    CAPTCHA_REQUIRED("captcha_required");

    private final String value;

    ErrorReason(String value) {
        this.value = value;
    }

    /** The value as the API sends it. */
    public String value() {
        return value;
    }

    /** Empty for a value this version of the SDK does not know. */
    public static Optional<ErrorReason> fromValue(String value) {
        for (ErrorReason item : values()) {
            if (item.value.equals(value)) return Optional.of(item);
        }
        return Optional.empty();
    }
}
