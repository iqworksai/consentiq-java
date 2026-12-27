// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.List;

/** The protocol rules the spec publishes under x-consentiq-protocol. */
public final class Protocol {
    private Protocol() {}

    public static final String API_VERSION = "1.0.0";
    public static final String COLLECT_SERVER_MODE = "api";
    public static final List<String> ERROR_REASONS = List.of("captcha_required");
    public static final String IDEMPOTENCY_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_";
    public static final List<String> IDEMPOTENCY_CONFLICT_CODES = List.of("idempotency_in_progress", "idempotency_key_reused");
    public static final String IDEMPOTENCY_HEADER = "Idempotency-Key";
    public static final long IDEMPOTENCY_MAX_LENGTH = 128L;
    public static final long IDEMPOTENCY_MIN_LENGTH = 8L;
    public static final String IDEMPOTENCY_KEY_PATTERN_ECMA = "^[A-Za-z0-9_-]{8,128}$";
    public static final String IDEMPOTENCY_KEY_REGEX = "\\A[\\-0-9A-Z_a-z]{8,128}\\z";
    public static final String IDEMPOTENCY_REPLAYED_HEADER = "Idempotent-Replayed";
    public static final long IDEMPOTENCY_WINDOW_SECONDS = 86400L;
    public static final String IDENTITY_TOKEN_ALGORITHM = "HMAC-SHA512";
    public static final long IDENTITY_TOKEN_DEFAULT_TTL_SECONDS = 600L;
    public static final String IDENTITY_TOKEN_FORMAT = "v2.<expiry unix seconds>.<hex HMAC-SHA512 of \"<identifier>:<consent point token>:<expiry>\">";
    public static final long IDENTITY_TOKEN_TTL_SECONDS_MAX = 3600L;
    public static final long IDENTITY_TOKEN_TTL_SECONDS_MIN = 1L;
    public static final String IDENTITY_TOKEN_VERSION = "v2";
    public static final long INBOUND_MAX_BODY_BYTES = 131072L;
    public static final String SIGNATURE_ALGORITHM = "HMAC-SHA256";
    public static final String SIGNATURE_HEADER = "X-IQWorks-Signature";
    public static final String SIGNATURE_SCHEME = "t=<unix seconds>,v1=<hex HMAC-SHA256 of \"<t>.<raw body>\">";
    public static final long SIGNATURE_TOLERANCE_SECONDS = 300L;
    public static final String WEBHOOK_CONTRACT_VERSION = "2026-09-10";
    public static final List<String> WEBHOOK_EVENT_TYPES = List.of("consent.created", "consent.updated", "consent.withdrawn", "dsr.created", "dsr.status_changed", "dsr.assigned", "dsr.overdue");
    public static final String WEBHOOK_TEST_EVENT_TYPE = "webhook.test";
    public static final List<String> WEBHOOK_VERIFICATION_FAILURES = List.of("missing_signature", "malformed_signature", "timestamp_out_of_tolerance", "signature_mismatch", "invalid_payload");
}
