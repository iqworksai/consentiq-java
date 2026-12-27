package ai.iqworks.consentiq;

import ai.iqworks.consentiq.generated.Protocol;
import java.util.UUID;
import java.util.regex.Pattern;

/** The Idempotency-Key a consent save carries. */
public final class IdempotencyKey {
    private static final Pattern PATTERN = Pattern.compile(Protocol.IDEMPOTENCY_KEY_REGEX);

    private IdempotencyKey() {}

    /** True when ConsentIQ accepts the key: 8 to 128 letters, digits, hyphens or underscores. */
    public static boolean isValid(String key) {
        return key != null && PATTERN.matcher(key).matches();
    }

    /** A new random key. */
    public static String generate() {
        return UUID.randomUUID().toString();
    }
}
