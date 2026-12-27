package ai.iqworks.consentiq;

import ai.iqworks.consentiq.generated.Protocol;

/**
 * Options for {@link Webhooks#verifyWebhook(byte[], String, String, VerifyOptions)}.
 *
 * @param toleranceSeconds how far the signature's timestamp may be from now, either way
 * @param nowSeconds Unix seconds to check the timestamp against, or null for the current time
 */
public record VerifyOptions(long toleranceSeconds, Long nowSeconds) {
    /** Refuses a negative tolerance. */
    public VerifyOptions {
        if (toleranceSeconds < 0) throw new IllegalArgumentException("toleranceSeconds must not be negative");
    }

    /** Checks the timestamp against the current time with ConsentIQ's tolerance. */
    public static VerifyOptions defaults() {
        return new VerifyOptions(Protocol.SIGNATURE_TOLERANCE_SECONDS, null);
    }

    /** A copy with another tolerance. */
    public VerifyOptions withToleranceSeconds(long toleranceSeconds) {
        return new VerifyOptions(toleranceSeconds, nowSeconds);
    }

    /** A copy that checks the timestamp against the given Unix seconds instead of the current time. */
    public VerifyOptions withNowSeconds(long nowSeconds) {
        return new VerifyOptions(toleranceSeconds, nowSeconds);
    }
}
