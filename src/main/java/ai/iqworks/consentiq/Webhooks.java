package ai.iqworks.consentiq;

import ai.iqworks.consentiq.generated.Protocol;
import ai.iqworks.consentiq.generated.WebhookVerificationFailure;
import ai.iqworks.consentiq.generated.WireFormatException;
import com.fasterxml.jackson.core.JacksonException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.regex.Pattern;

/** Signs and verifies the {@code X-IQWorks-Signature} header ConsentIQ puts on webhooks. */
public final class Webhooks {
    /** The signature header's name. Header names are case-insensitive. */
    public static final String SIGNATURE_HEADER = Protocol.SIGNATURE_HEADER;

    private static final Pattern TIMESTAMP = Pattern.compile("[0-9]{1,12}");
    private static final Pattern CANDIDATE = Pattern.compile("[0-9a-fA-F]{64}");

    private Webhooks() {}

    /**
     * The signature header value for a body, signed now.
     *
     * @param rawBody the exact bytes sent
     * @param secret the signing secret
     * @return {@code t=<unix seconds>,v1=<hex HMAC-SHA256 of "<t>.<body>">}
     */
    public static String signWebhookPayload(byte[] rawBody, String secret) {
        return signWebhookPayload(rawBody, secret, Identity.nowSeconds());
    }

    /**
     * The signature header value for a body.
     *
     * @param rawBody the exact bytes sent
     * @param secret the signing secret
     * @param timestampSeconds the Unix seconds to sign with
     * @return {@code t=<unix seconds>,v1=<hex HMAC-SHA256 of "<t>.<body>">}
     */
    public static String signWebhookPayload(byte[] rawBody, String secret, long timestampSeconds) {
        Crypto.requireSecret(secret);
        return "t=" + timestampSeconds + ",v1=" + hmacHex(secret, Long.toString(timestampSeconds), rawBody);
    }

    /** The signature header value for a body, signed now. The body is signed as UTF-8. */
    public static String signWebhookPayload(String rawBody, String secret) {
        return signWebhookPayload(rawBody.getBytes(StandardCharsets.UTF_8), secret);
    }

    /** The signature header value for a body. The body is signed as UTF-8. */
    public static String signWebhookPayload(String rawBody, String secret, long timestampSeconds) {
        return signWebhookPayload(rawBody.getBytes(StandardCharsets.UTF_8), secret, timestampSeconds);
    }

    /**
     * Checks a webhook from ConsentIQ against its subscription's signing secret and returns the event.
     *
     * <p>Pass the raw request bytes: the signature covers them, so a body parsed and re-serialized first will not
     * verify.
     *
     * @param rawBody the request body exactly as received
     * @param signatureHeader the value of the {@link #SIGNATURE_HEADER} header, or null when it was absent
     * @param secret the subscription's signing secret
     * @param options the tolerance and clock to check the timestamp with
     * @return the verified event
     * @throws IllegalArgumentException when the secret is empty
     * @throws WebhookVerificationException when the webhook does not verify
     */
    public static VerifiedWebhook verifyWebhook(
            byte[] rawBody, String signatureHeader, String secret, VerifyOptions options) {
        Crypto.requireSecret(secret);
        if (signatureHeader == null || signatureHeader.isEmpty()) {
            throw new WebhookVerificationException(
                    WebhookVerificationFailure.MISSING_SIGNATURE, "The " + SIGNATURE_HEADER + " header is missing");
        }
        String timestamp = null;
        List<byte[]> candidates = new ArrayList<>();
        for (String piece : signatureHeader.split(",", -1)) {
            int eq = piece.indexOf('=');
            if (eq <= 0) continue;
            String key = EcmaScript.trim(piece.substring(0, eq));
            String value = EcmaScript.trim(piece.substring(eq + 1));
            if (key.equals("t")) timestamp = value;
            else if (key.equals("v1") && CANDIDATE.matcher(value).matches()) candidates.add(Crypto.unhex(value));
        }
        if (timestamp == null || !TIMESTAMP.matcher(timestamp).matches() || candidates.isEmpty()) {
            throw new WebhookVerificationException(
                    WebhookVerificationFailure.MALFORMED_SIGNATURE,
                    "The " + SIGNATURE_HEADER + " header is not t=<seconds>,v1=<64 hex characters>");
        }

        VerifyOptions opts = options == null ? VerifyOptions.defaults() : options;
        long now = opts.nowSeconds() != null ? opts.nowSeconds() : Identity.nowSeconds();
        if (Math.abs(now - Long.parseLong(timestamp)) > opts.toleranceSeconds()) {
            throw new WebhookVerificationException(
                    WebhookVerificationFailure.TIMESTAMP_OUT_OF_TOLERANCE,
                    "The signature timestamp is too far from now");
        }

        byte[] body = rawBody == null ? new byte[0] : rawBody;
        byte[] expected = Crypto.hmac("HmacSHA256", secret, (timestamp + ".").getBytes(StandardCharsets.UTF_8), body);
        // Every candidate is compared, with no early exit, so the time taken does not say which one matched.
        boolean matched = false;
        for (byte[] candidate : candidates) matched |= MessageDigest.isEqual(candidate, expected);
        if (!matched) {
            throw new WebhookVerificationException(
                    WebhookVerificationFailure.SIGNATURE_MISMATCH, "The signature does not match this body and secret");
        }

        Object event;
        try {
            event = Json.parse(new String(body, StandardCharsets.UTF_8));
        } catch (JacksonException e) {
            throw new WebhookVerificationException(WebhookVerificationFailure.INVALID_PAYLOAD, "The body is not JSON");
        }
        if (!(event instanceof Map<?, ?> map) || !(map.get("type") instanceof String)) {
            throw new WebhookVerificationException(
                    WebhookVerificationFailure.INVALID_PAYLOAD, "The body is not a ConsentIQ event");
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> payload = (Map<String, Object>) map;
        try {
            return new VerifiedWebhook(payload);
        } catch (WireFormatException e) {
            throw new WebhookVerificationException(
                    WebhookVerificationFailure.INVALID_PAYLOAD, "The event has a value of the wrong type");
        }
    }

    /** {@link #verifyWebhook(byte[], String, String, VerifyOptions)} with the default tolerance and clock. */
    public static VerifiedWebhook verifyWebhook(byte[] rawBody, String signatureHeader, String secret) {
        return verifyWebhook(rawBody, signatureHeader, secret, VerifyOptions.defaults());
    }

    /**
     * {@link #verifyWebhook(byte[], String, String, VerifyOptions)} for a body received as text. Only use this when
     * the framework hands you the body unchanged; the text is checked as UTF-8.
     */
    public static VerifiedWebhook verifyWebhook(String rawBody, String signatureHeader, String secret) {
        return verifyWebhook(rawBody.getBytes(StandardCharsets.UTF_8), signatureHeader, secret);
    }

    /**
     * {@link #verifyWebhook(byte[], String, String, VerifyOptions)} reading the signature from a map of request
     * headers. Names are matched without regard to case. A value may be a String, a String array or a collection of
     * Strings; a header sent more than once is read as its values joined with ", ", in order.
     */
    public static VerifiedWebhook verifyWebhookHeaders(
            byte[] rawBody, Map<String, ?> headers, String secret, VerifyOptions options) {
        Crypto.requireSecret(secret);
        return verifyWebhook(rawBody, readHeader(headers, SIGNATURE_HEADER), secret, options);
    }

    /** {@link #verifyWebhookHeaders(byte[], Map, String, VerifyOptions)} with the default tolerance and clock. */
    public static VerifiedWebhook verifyWebhookHeaders(byte[] rawBody, Map<String, ?> headers, String secret) {
        return verifyWebhookHeaders(rawBody, headers, secret, VerifyOptions.defaults());
    }

    private static String readHeader(Map<String, ?> headers, String name) {
        if (headers == null) return null;
        for (Map.Entry<String, ?> entry : headers.entrySet()) {
            if (entry.getKey() == null || !entry.getKey().equalsIgnoreCase(name)) continue;
            Object value = entry.getValue();
            if (value instanceof String[] values) value = Arrays.asList(values);
            if (value instanceof Collection<?> values) {
                StringJoiner joined = new StringJoiner(", ");
                for (Object item : values) {
                    if (item instanceof String s) joined.add(s);
                }
                return values.isEmpty() ? null : joined.toString();
            }
            return value instanceof String s ? s : null;
        }
        return null;
    }

    private static String hmacHex(String secret, String timestamp, byte[] body) {
        return Crypto.hex(Crypto.hmac(
                "HmacSHA256",
                secret,
                (timestamp + ".").getBytes(StandardCharsets.UTF_8),
                body == null ? new byte[0] : body));
    }
}
