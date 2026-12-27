package ai.iqworks.consentiq;

import ai.iqworks.consentiq.generated.WebhookVerificationFailure;

/** A webhook that did not verify. {@link #reason()} says why. */
public final class WebhookVerificationException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final WebhookVerificationFailure reason;

    WebhookVerificationException(WebhookVerificationFailure reason, String message) {
        super(message);
        this.reason = reason;
    }

    /** Why the webhook did not verify; its {@code value()} is the name every ConsentIQ SDK uses. */
    public WebhookVerificationFailure reason() {
        return reason;
    }
}
