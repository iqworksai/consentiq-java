package ai.iqworks.consentiq;

import ai.iqworks.consentiq.generated.Protocol;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

/** Identity tokens, which let ConsentIQ trust an identifier your server vouches for. */
public final class Identity {
    /** How long a token stays valid when no TTL is given, in seconds. */
    public static final long DEFAULT_TTL_SECONDS = Protocol.IDENTITY_TOKEN_DEFAULT_TTL_SECONDS;

    private static final Pattern PHONE_SEPARATORS = Pattern.compile("[" + EcmaScript.WHITESPACE + "().-]");
    // Eight digits at least, so a number too short to be valid is refused as the server refuses it. Niue (+683)
    // and Tokelau (+690) have valid seven-digit numbers, which this refuses too: send those with identityToken.
    private static final Pattern E164 = Pattern.compile("\\+[1-9][0-9]{7,14}");
    private static final Pattern EMAIL = Pattern.compile("[^" + EcmaScript.WHITESPACE + "@]+@[^" + EcmaScript.WHITESPACE
            + "@]+\\.[^" + EcmaScript.WHITESPACE + "@]+");
    private static final int EMAIL_MAX_LENGTH = 254;

    private Identity() {}

    /**
     * Normalizes an identifier the way ConsentIQ does before it checks a token, and refuses one the server would
     * refuse. An email is trimmed and lowercased exactly as JavaScript's {@code trim()} and {@code toLowerCase()} do
     * (Java's root-locale lowercasing applies the same Unicode rules, final sigma included), and must be a single
     * address with a dot in its domain. A phone
     * number must already carry its country code, because the server's own phone parsing cannot be reproduced here
     * and a guess would sign a token the server refuses.
     *
     * @param identifier the person's email, or phone number in E.164 form such as +919876543210
     * @return the normalized identifier
     * @throws IllegalArgumentException when ConsentIQ would refuse the identifier
     */
    public static String normalizeIdentifier(String identifier) {
        if (identifier == null) throw new IllegalArgumentException("identifier is required");
        String trimmed = EcmaScript.trim(identifier);
        if (trimmed.indexOf('@') >= 0) {
            if (trimmed.length() > EMAIL_MAX_LENGTH || !EMAIL.matcher(trimmed).matches()) {
                throw new IllegalArgumentException("An email must be a single address such as person@example.com");
            }
            return EcmaScript.toLowerCase(trimmed);
        }
        String phone = PHONE_SEPARATORS.matcher(trimmed).replaceAll("");
        if (!E164.matcher(phone).matches()) {
            throw new IllegalArgumentException(
                    "A phone number must be in E.164 form with its country code, for example +919876543210");
        }
        return phone;
    }

    /**
     * Signs a v2 identity token valid for {@link #DEFAULT_TTL_SECONDS} from now.
     *
     * @param identifier the person's email or E.164 phone number; normalized before signing
     * @param consentPointToken the consent point token of the consent page
     * @param secret the property's identity secret, from the property's Credentials in ConsentIQ
     * @return {@code v2.<expiry>.<hex HMAC-SHA512 of "<identifier>:<consent point token>:<expiry>">}
     */
    public static String signIdentityToken(String identifier, String consentPointToken, String secret) {
        return signIdentityToken(identifier, consentPointToken, secret, DEFAULT_TTL_SECONDS, nowSeconds());
    }

    /**
     * Signs a v2 identity token.
     *
     * @param identifier the person's email or E.164 phone number; normalized before signing
     * @param consentPointToken the consent point token of the consent page
     * @param secret the property's identity secret, from the property's Credentials in ConsentIQ
     * @param ttlSeconds how long the token stays valid, 1 to 3600 seconds
     * @param nowSeconds Unix seconds to count the expiry from
     * @return {@code v2.<expiry>.<hex HMAC-SHA512 of "<identifier>:<consent point token>:<expiry>">}
     */
    public static String signIdentityToken(
            String identifier, String consentPointToken, String secret, long ttlSeconds, long nowSeconds) {
        Crypto.requireSecret(secret);
        if (ttlSeconds < Protocol.IDENTITY_TOKEN_TTL_SECONDS_MIN
                || ttlSeconds > Protocol.IDENTITY_TOKEN_TTL_SECONDS_MAX) {
            throw new IllegalArgumentException("ttlSeconds must be from " + Protocol.IDENTITY_TOKEN_TTL_SECONDS_MIN
                    + " to " + Protocol.IDENTITY_TOKEN_TTL_SECONDS_MAX);
        }
        if (consentPointToken == null || consentPointToken.isEmpty()) {
            throw new IllegalArgumentException("consentPointToken is required");
        }
        long exp = nowSeconds + ttlSeconds;
        String normalized = normalizeIdentifier(identifier);
        String message = normalized + ":" + consentPointToken + ":" + exp;
        byte[] mac = Crypto.hmac("HmacSHA512", secret, message.getBytes(StandardCharsets.UTF_8));
        return Protocol.IDENTITY_TOKEN_VERSION + "." + exp + "." + Crypto.hex(mac);
    }

    static long nowSeconds() {
        return System.currentTimeMillis() / 1000;
    }
}
