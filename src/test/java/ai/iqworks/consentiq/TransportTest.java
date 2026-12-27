package ai.iqworks.consentiq;

import static ai.iqworks.consentiq.FakeHttpClient.json;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class TransportTest {
    private final FakeHttpClient http = new FakeHttpClient();

    private ConsentIQ.Builder builder() {
        return ConsentIQ.builder()
                .baseUrl("https://consent.example.com")
                .apiKey("iqk_test")
                .httpClient(http)
                .retries(1)
                .baseDelay(Duration.ofMillis(1));
    }

    private ConsentIQException record(ConsentIQ client) {
        return assertThrows(
                ConsentIQException.class,
                () -> client.consents()
                        .record(RecordConsentInput.builder("t")
                                .email("a@b.co")
                                .items(Map.of("i1", true))
                                .build()));
    }

    @Test
    void aRedirectIsNeitherFollowedNorRetried() {
        http.always(json(302, "", Map.of("Location", List.of("https://elsewhere.example.com/"))));
        ConsentIQException error = record(builder().build());
        assertEquals(302, error.status());
        assertEquals(ConsentIQException.HTTP_ERROR, error.errorCode());
        assertEquals(1, http.sent.size());
    }

    @Test
    void refusesAnHttpClientThatFollowsRedirects() {
        HttpClient following = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        assertThrows(IllegalArgumentException.class, () -> builder().httpClient(following));
    }

    @Test
    void aSuccessMissingARequiredFieldIsAnInvalidResponseAndNotRetried() {
        http.always(json(200, "{\"success\":true,\"consentId\":\"c1\"}"));
        ConsentIQException error = record(builder().build());
        assertEquals(ConsentIQException.INVALID_RESPONSE, error.errorCode());
        assertTrue(error.getMessage().contains("proofHash"));
        assertEquals(1, http.sent.size());
    }

    @Test
    void aSuccessWithANullRequiredFieldIsAnInvalidResponseAndNotRetried() {
        http.always(json(200, "{\"success\":true,\"consentId\":\"c1\",\"proofHash\":null}"));
        ConsentIQException error = record(builder().build());
        assertEquals(ConsentIQException.INVALID_RESPONSE, error.errorCode());
        assertTrue(error.getMessage().contains("null proofHash"), error.getMessage());
        assertTrue(error.mayHaveSucceeded());
        assertEquals(1, http.sent.size());
    }

    @Test
    void aConsentPointWithANullNestedRequiredFieldIsAnInvalidResponse() {
        http.always(json(
                200,
                "{" + ConsentIQTest.POINT_FIELDS + ",\"token\":\"t\",\"consentItems\":[{\"consent_item_id\":\"i1\","
                        + "\"label\":null,\"description\":\"\",\"is_required\":false,\"data_items\":[]}]}"));
        ConsentIQException error = assertThrows(
                ConsentIQException.class,
                () -> builder().build().consentPoints().get("t"));
        assertEquals(ConsentIQException.INVALID_RESPONSE, error.errorCode());
        assertTrue(error.getMessage().contains("null consentItems[0].label"), error.getMessage());
        assertTrue(error.mayHaveSucceeded());
        assertEquals(1, http.sent.size());
    }

    @Test
    void aNullableRequiredFieldMayBeNull() {
        http.always(json(
                200,
                "{\"success\":true,\"consentId\":\"c1\",\"proofHash\":\"p1\",\"consent\":{\"propertyKey\":\"pk\","
                        + "\"consentMethod\":\"api\",\"consentPageId\":\"cp\",\"consentedAt\":\"2026-01-01T00:00:00Z\","
                        + "\"decisions\":{\"purposes\":[]},\"geoCountry\":null,\"privacyNotice\":{\"id\":\"n1\",\"version\":null},"
                        + "\"regulationApplied\":\"DPDP\"}}"));
        RecordConsentResult result = builder()
                .build()
                .consents()
                .record(RecordConsentInput.builder("t")
                        .email("a@b.co")
                        .items(Map.of("i1", true))
                        .build());
        assertEquals("c1", result.consentId());
        assertEquals(1, http.sent.size());
    }

    @Test
    void zeroRetriesMeansOneAttempt() {
        http.always(json(503, "{}"));
        record(builder().retries(0).build());
        assertEquals(1, http.sent.size());
    }

    @Test
    void theTimeoutCoversTheWholeAnswer() {
        http.always(FakeHttpClient.hang());
        ConsentIQException error =
                record(builder().retries(0).timeout(Duration.ofMillis(50)).build());
        assertEquals(ConsentIQException.TIMEOUT, error.errorCode());
        assertTrue(error.mayHaveSucceeded());
    }

    @Test
    void anOversizedRefusalIsReportedAndRetriedByItsStatus() {
        http.always(json(503, "x".repeat(HttpTransport.MAX_BODY_BYTES + 1)));
        ConsentIQException error = record(builder().build());
        assertEquals(ConsentIQException.HTTP_ERROR, error.errorCode());
        assertEquals(503, error.status());
        assertEquals(2, http.sent.size());
    }

    @Test
    void refusesAnAnswerOverTheSizeCap() {
        http.always(json(200, "x".repeat(HttpTransport.MAX_BODY_BYTES + 1)));
        ConsentIQException error = record(builder().build());
        assertEquals(ConsentIQException.INVALID_RESPONSE, error.errorCode());
        assertTrue(error.mayHaveSucceeded());
        assertEquals(1, http.sent.size());
    }

    @Test
    void aSuccessWithAFieldOfTheWrongTypeIsAnInvalidResponse() {
        http.always(json(200, "{\"success\":true,\"consentId\":7,\"proofHash\":\"p\"}"));
        ConsentIQException error = record(builder().build());
        assertEquals(ConsentIQException.INVALID_RESPONSE, error.errorCode());
        assertTrue(error.getMessage().contains("consentId"));
        assertTrue(error.mayHaveSucceeded());
        assertEquals(1, http.sent.size());
    }

    @Test
    void aConsentPointMissingANestedRequiredFieldIsAnInvalidResponse() {
        http.always(
                json(200, "{" + ConsentIQTest.POINT_FIELDS + ",\"token\":\"t\",\"consentItems\":[{\"label\":\"x\"}]}"));
        ConsentIQException error = assertThrows(
                ConsentIQException.class,
                () -> builder().build().consentPoints().get("t"));
        assertEquals(ConsentIQException.INVALID_RESPONSE, error.errorCode());
        assertTrue(error.getMessage().contains("consentItems[0]."), error.getMessage());
        assertEquals(1, http.sent.size());
    }

    @Test
    void anInterruptStopsTheRequestAndKeepsTheFlag() {
        http.always(FakeHttpClient.hang());
        ConsentIQ client = builder().build();
        Thread.currentThread().interrupt();
        try {
            ConsentIQException error = record(client);
            assertEquals(ConsentIQException.CANCELED, error.errorCode());
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }

    @Test
    void readsRetryAfterAsSecondsOrAnHttpDate() {
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        assertEquals(120_000L, HttpTransport.retryAfterMs(headers("120"), now));
        assertEquals(30_000L, HttpTransport.retryAfterMs(headers("Thu, 01 Jan 2026 00:00:30 GMT"), now));
        assertEquals(0L, HttpTransport.retryAfterMs(headers("Wed, 31 Dec 2025 23:59:00 GMT"), now));
        assertEquals(Long.MAX_VALUE, HttpTransport.retryAfterMs(headers("99999999999999999999"), now));
        assertNull(HttpTransport.retryAfterMs(headers("soon"), now));
        assertNull(HttpTransport.retryAfterMs(headers("-5"), now));
    }

    @Test
    void refusesAnApiKeyWithALineBreak() {
        assertThrows(
                IllegalArgumentException.class,
                () -> builder().apiKey("iqk_a\r\nX-Evil: 1").build());
        assertThrows(
                IllegalArgumentException.class,
                () -> builder().apiKey("iqk_a\n").build());
    }

    @Test
    void personalDataStaysOutOfToString() {
        String status = ConsentStatusInput.of("t", "person@example.com")
                .withIdentityToken("v2.1.abc")
                .toString();
        assertFalse(status.contains("person@example.com"));
        assertFalse(status.contains("v2.1.abc"));
        String inbound = InboundConsentInput.email("person@example.com", Map.of("i1", true))
                .toString();
        assertFalse(inbound.contains("person@example.com"));
    }

    private static HttpHeaders headers(String retryAfter) {
        return HttpHeaders.of(Map.of("Retry-After", List.of(retryAfter)), (a, b) -> true);
    }
}
