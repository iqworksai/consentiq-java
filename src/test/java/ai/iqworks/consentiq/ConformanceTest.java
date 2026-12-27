package ai.iqworks.consentiq;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

import ai.iqworks.consentiq.generated.Protocol;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

/** Asserts every case of the shared ConsentIQ SDK conformance vectors. A missing vectors file fails the build. */
class ConformanceTest {
    private static final Map<String, Object> VECTORS = load();

    @SuppressWarnings("unchecked")
    private static Map<String, Object> load() {
        String location = System.getProperty("consentiq.vectors");
        if (location == null) throw new IllegalStateException("The consentiq.vectors system property is not set");
        Path path = Path.of(location);
        if (!Files.isRegularFile(path)) {
            throw new IllegalStateException("No conformance vectors at " + path
                    + ": clone iqworksai/consentiq-sdk-tests there, or set CONSENTIQ_SDK_VECTORS");
        }
        try {
            return (Map<String, Object>) Json.parse(Files.readString(path, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + path, e);
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> group(String name) {
        return (Map<String, Object>) VECTORS.get(name);
    }

    // The case count each group must hold at the pinned vectors commit, so a dropped case fails the build.
    private static final Map<String, Integer> CASE_COUNTS = Map.of(
            "identityToken.normalization", 32,
            "identityToken.sign", 4,
            "webhookSignature.sign", 3,
            "webhookSignature.verify", 56,
            "idempotencyKey.cases", 19);

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> cases(String group, String list) {
        List<Map<String, Object>> cases =
                (List<Map<String, Object>>) group(group).get(list);
        assertEquals(CASE_COUNTS.get(group + "." + list), cases == null ? 0 : cases.size(), group + "." + list);
        return cases;
    }

    private static long number(Map<String, Object> c, String key) {
        return ((Number) c.get(key)).longValue();
    }

    @Test
    void matchesTheGeneratedProtocol() {
        assertEquals(1, number(VECTORS, "version"));
        assertEquals(Protocol.IDENTITY_TOKEN_TTL_SECONDS_MAX, number(group("identityToken"), "maxTtlSeconds"));
        assertEquals(Protocol.SIGNATURE_TOLERANCE_SECONDS, number(group("webhookSignature"), "toleranceSeconds"));
        assertTrue(Protocol.SIGNATURE_HEADER.equalsIgnoreCase(
                (String) group("webhookSignature").get("header")));
        assertEquals(Protocol.IDEMPOTENCY_HEADER, group("idempotencyKey").get("header"));
        assertEquals(
                Protocol.IDEMPOTENCY_KEY_PATTERN_ECMA, group("idempotencyKey").get("pattern"));
    }

    @TestFactory
    Stream<DynamicTest> identifierNormalization() {
        return cases("identityToken", "normalization").stream()
                .map(c -> dynamicTest((String) c.get("id"), () -> {
                    String expected = (String) c.get("expected");
                    boolean mayRefuse = Boolean.TRUE.equals(c.get("sdkMayRefuse"));
                    String actual;
                    try {
                        actual = Identity.normalizeIdentifier((String) c.get("input"));
                    } catch (IllegalArgumentException refused) {
                        if (expected != null && !mayRefuse)
                            fail("refused an identifier ConsentIQ accepts: " + refused.getMessage());
                        return;
                    }
                    if (expected == null) fail("accepted an identifier ConsentIQ refuses, as " + actual);
                    assertEquals(expected, actual);
                }));
    }

    @TestFactory
    Stream<DynamicTest> identityTokenSigning() {
        return cases("identityToken", "sign").stream()
                .map(c -> dynamicTest((String) c.get("id"), () -> {
                    assertEquals(
                            c.get("normalizedIdentifier"), Identity.normalizeIdentifier((String) c.get("identifier")));
                    assertEquals(
                            c.get("expected"),
                            Identity.signIdentityToken(
                                    (String) c.get("identifier"),
                                    (String) c.get("consentPointToken"),
                                    (String) c.get("secret"),
                                    number(c, "ttlSeconds"),
                                    number(c, "now")));
                }));
    }

    @TestFactory
    Stream<DynamicTest> webhookSigning() {
        return cases("webhookSignature", "sign").stream()
                .map(c -> dynamicTest(
                        (String) c.get("id"),
                        () -> assertEquals(
                                c.get("expected"),
                                Webhooks.signWebhookPayload(
                                        ((String) c.get("body")).getBytes(StandardCharsets.UTF_8),
                                        (String) c.get("secret"),
                                        number(c, "timestamp")))));
    }

    @TestFactory
    Stream<DynamicTest> webhookVerification() {
        long tolerance = number(group("webhookSignature"), "toleranceSeconds");
        return cases("webhookSignature", "verify").stream()
                .map(c -> dynamicTest((String) c.get("id"), () -> {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> headers = (Map<String, Object>) c.get("headers");
                    VerifyOptions options = VerifyOptions.defaults()
                            .withToleranceSeconds(tolerance)
                            .withNowSeconds(number(c, "now"));
                    String outcome;
                    try {
                        Webhooks.verifyWebhookHeaders(
                                ((String) c.get("body")).getBytes(StandardCharsets.UTF_8),
                                headers,
                                (String) c.get("secret"),
                                options);
                        outcome = "ok";
                    } catch (WebhookVerificationException e) {
                        outcome = e.reason().value();
                    }
                    assertEquals(c.get("expected"), outcome);
                }));
    }

    @TestFactory
    Stream<DynamicTest> idempotencyKeys() {
        List<DynamicTest> tests = new ArrayList<>();
        List<Map<String, Object>> cases = cases("idempotencyKey", "cases");
        for (int i = 0; i < cases.size(); i++) {
            Map<String, Object> c = cases.get(i);
            tests.add(dynamicTest(
                    "key-" + i, () -> assertEquals(c.get("valid"), IdempotencyKey.isValid((String) c.get("key")))));
        }
        return tests.stream();
    }
}
