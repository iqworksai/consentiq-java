package ai.iqworks.consentiq;

import static ai.iqworks.consentiq.FakeHttpClient.json;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.iqworks.consentiq.generated.InboundDsrStatus;
import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;

class InboundWebhookTest {
    private static final String URL = "https://consent.example.com/api/public/webhooks/in/ep1";
    private static final String APPLIED = "{\"success\":true,\"event_id\":\"srv-1\",\"status\":\"applied\"}";

    private final FakeHttpClient http = new FakeHttpClient();

    private InboundWebhook endpoint() {
        return InboundWebhook.builder(URL, "inbound-secret")
                .httpClient(http)
                .retries(1)
                .baseDelay(Duration.ofMillis(1))
                .build();
    }

    @Test
    void refusesABadUrlAndAnEmptySecret() {
        assertThrows(
                IllegalArgumentException.class,
                () -> InboundWebhook.builder("ftp://x", "s").build());
        assertThrows(
                IllegalArgumentException.class,
                () -> InboundWebhook.builder(URL, "").build());
        assertThrows(
                IllegalArgumentException.class,
                () -> InboundWebhook.builder(URL, null).build());
    }

    @Test
    void assertsConsentSignedWithTheEndpointSecret() {
        http.then(json(200, APPLIED));
        InboundResult result = endpoint()
                .assertConsent(InboundConsentInput.email("person@example.com", Map.of("i1", true))
                        .withEventId("crm-event-123")
                        .withOccurredAt(Instant.parse("2026-01-02T03:04:05Z")));
        assertEquals(new InboundResult("crm-event-123", "srv-1", "applied", false), result);
        FakeHttpClient.Sent call = http.call(0);
        assertEquals(URL, call.request().uri().toString());
        assertEquals("POST", call.request().method());
        assertEquals(
                Map.of(
                        "event_id", "crm-event-123",
                        "type", "consent.asserted",
                        "occurred_at", "2026-01-02T03:04:05.000Z",
                        "identifier", Map.of("type", "email", "value", "person@example.com"),
                        "decisions", Map.of("i1", true)),
                call.json());
        String signature = call.header("X-IQWorks-Signature");
        VerifiedWebhook verified = Webhooks.verifyWebhook(call.body(), signature, "inbound-secret");
        assertEquals("consent.asserted", verified.type());
    }

    @Test
    void withdrawsConsentAndUpdatesARightsRequest() {
        http.always(json(200, "{\"success\":true,\"event_id\":\"srv-2\",\"status\":\"ignored\",\"duplicate\":true}"));
        InboundWebhook endpoint = endpoint();
        InboundResult withdrawn =
                endpoint.withdrawConsent(InboundConsentInput.phone("+919876543210", Map.of("i1", false)));
        assertTrue(withdrawn.duplicate());
        assertEquals("consent.withdrawn", http.call(0).json().get("type"));
        assertEquals(
                Map.of("type", "phone", "value", "+919876543210"),
                http.call(0).json().get("identifier"));
        assertTrue(((String) http.call(0).json().get("occurred_at"))
                .matches("\\d{4}-\\d\\d-\\d\\dT\\d\\d:\\d\\d:\\d\\d\\.\\d{3}Z"));

        InboundResult closed =
                endpoint.updateDsrStatus(InboundDsrStatusInput.of("DSR-0042", InboundDsrStatus.REJECTED));
        assertEquals("srv-2", closed.id());
        Map<String, Object> body = http.call(1).json();
        assertEquals("dsr.status_update", body.get("type"));
        assertEquals("DSR-0042", body.get("request_id"));
        assertEquals("Rejected", body.get("status"));
        assertEquals(closed.eventId(), body.get("event_id"));
    }

    @Test
    void aResendKeepsTheEventIdAndIsSignedAfresh() {
        http.then(json(503, "{}")).then(json(200, APPLIED));
        endpoint().assertConsent(InboundConsentInput.email("person@example.com", Map.of("i1", true)));
        assertEquals(2, http.sent.size());
        assertEquals(http.call(0).body(), http.call(1).body());
        assertTrue(http.call(1).header("X-IQWorks-Signature").startsWith("t="));
    }

    @Test
    void generatesADifferentEventIdPerEvent() {
        http.always(json(200, APPLIED));
        InboundWebhook endpoint = endpoint();
        InboundResult first = endpoint.assertConsent(InboundConsentInput.email("a@b.co", Map.of("i1", true)));
        InboundResult second = endpoint.assertConsent(InboundConsentInput.email("a@b.co", Map.of("i1", true)));
        assertNotEquals(first.eventId(), second.eventId());
    }

    @Test
    void reportsAnEndpointThatCannotBeReached() {
        http.always(FakeHttpClient.fail(new IOException("down")));
        ConsentIQException error = assertThrows(
                ConsentIQException.class,
                () -> endpoint().assertConsent(InboundConsentInput.email("a@b.co", Map.of("i1", true))));
        assertEquals(ConsentIQException.NETWORK_ERROR, error.errorCode());
        assertTrue(error.mayHaveSucceeded());
    }

    @Test
    void validatesItsInputs() {
        assertThrows(IllegalArgumentException.class, () -> InboundConsentInput.email("a@b.co", Map.of()));
        assertThrows(IllegalArgumentException.class, () -> InboundDsrStatusInput.of("", InboundDsrStatus.COMPLETED));
        assertThrows(IllegalArgumentException.class, () -> InboundDsrStatusInput.of("DSR-1", null));
    }
}
