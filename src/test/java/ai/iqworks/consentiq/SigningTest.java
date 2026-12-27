package ai.iqworks.consentiq;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.iqworks.consentiq.generated.ConsentWebhookEvent;
import ai.iqworks.consentiq.generated.WebhookVerificationFailure;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SigningTest {
    private static final String BODY = "{\"id\":\"evt_1\",\"type\":\"consent.created\",\"version\":\"2026-09-10\","
            + "\"occurred_at\":\"2026-01-01T00:00:00Z\",\"organization_id\":\"org1\",\"future_field\":7,"
            + "\"data\":{\"consent_record_id\":\"r1\",\"consent_method\":\"a-method-added-later\"}}";

    @Test
    void refusesAnEmptySecretEverywhere() {
        byte[] body = BODY.getBytes(StandardCharsets.UTF_8);
        assertThrows(IllegalArgumentException.class, () -> Identity.signIdentityToken("a@b.co", "t", ""));
        assertThrows(IllegalArgumentException.class, () -> Identity.signIdentityToken("a@b.co", "t", null));
        assertThrows(IllegalArgumentException.class, () -> Webhooks.signWebhookPayload(body, ""));
        assertThrows(IllegalArgumentException.class, () -> Webhooks.verifyWebhook(body, "t=1,v1=ab", ""));
        assertThrows(IllegalArgumentException.class, () -> Webhooks.verifyWebhookHeaders(body, Map.of(), ""));
    }

    @Test
    void boundsTheTokenLifetime() {
        assertThrows(IllegalArgumentException.class, () -> Identity.signIdentityToken("a@b.co", "t", "s", 0, 1));
        assertThrows(IllegalArgumentException.class, () -> Identity.signIdentityToken("a@b.co", "t", "s", 3601, 1));
        assertTrue(Identity.signIdentityToken("a@b.co", "t", "s", 3600, 1).startsWith("v2.3601."));
        assertThrows(IllegalArgumentException.class, () -> Identity.signIdentityToken("a@b.co", "", "s"));
    }

    @Test
    void verifiesWhatItSignsAndReadsTheEnvelope() {
        String header = Webhooks.signWebhookPayload(BODY, "whsec");
        VerifiedWebhook event = Webhooks.verifyWebhook(BODY, header, "whsec");
        assertEquals("consent.created", event.type());
        assertEquals("evt_1", event.id());
        assertTrue(event.isConsentEvent());
        assertFalse(event.isDsrEvent());
        assertFalse(event.isTestEvent());
        assertNull(event.dsrEvent());
        ConsentWebhookEvent consent = event.consentEvent();
        assertEquals("2026-09-10", consent.version());
        assertEquals("2026-01-01T00:00:00Z", consent.occurredAt());
        assertEquals("org1", consent.organizationId());
        assertEquals("r1", consent.data().consentRecordId());
        assertEquals("a-method-added-later", consent.data().consentMethod());
        assertEquals(7, consent.additionalProperties().get("future_field"));
    }

    @Test
    void refusesAnEventWithAValueOfTheWrongType() {
        String body = "{\"id\":5,\"type\":\"consent.created\"}";
        WebhookVerificationException error = assertThrows(
                WebhookVerificationException.class,
                () -> Webhooks.verifyWebhook(body, Webhooks.signWebhookPayload(body, "whsec"), "whsec"));
        assertEquals(WebhookVerificationFailure.INVALID_PAYLOAD, error.reason());
    }

    @Test
    void readsARightsRequestEvent() {
        String body = "{\"id\":\"evt_2\",\"type\":\"dsr.status_changed\",\"data\":{\"request_id\":\"DSR-0042\","
                + "\"status\":\"Completed\",\"due_days\":30}}";
        VerifiedWebhook event = Webhooks.verifyWebhook(body, Webhooks.signWebhookPayload(body, "whsec"), "whsec");
        assertTrue(event.isDsrEvent());
        assertNull(event.consentEvent());
        assertEquals("DSR-0042", event.dsrEvent().data().requestId());
        assertEquals("Completed", event.dsrEvent().data().status());
        assertEquals(30L, event.dsrEvent().data().dueDays());
    }

    @Test
    void readsTheTestEventAndTheEnvelope() {
        String body = "{\"id\":\"evt_3\",\"type\":\"webhook.test\",\"delivery\":{\"id\":\"d1\"},"
                + "\"data\":{\"test\":true,\"message\":\"hello\"}}";
        VerifiedWebhook event = Webhooks.verifyWebhook(body, Webhooks.signWebhookPayload(body, "whsec"), "whsec");
        assertTrue(event.isTestEvent());
        assertFalse(event.isConsentEvent());
        assertEquals("hello", event.testEvent().data().message());
        assertEquals(Boolean.TRUE, event.testEvent().data().test());
        assertEquals("d1", event.event().delivery().id());
        assertEquals("hello", event.event().data().get("message"));
    }

    @Test
    void readsTheHeaderFromAMapWithoutRegardToCase() {
        byte[] body = BODY.getBytes(StandardCharsets.UTF_8);
        String header = Webhooks.signWebhookPayload(body, "whsec");
        assertEquals(
                "consent.created",
                Webhooks.verifyWebhookHeaders(body, Map.of("x-iqworks-signature", header), "whsec")
                        .type());
        assertEquals(
                "consent.created",
                Webhooks.verifyWebhookHeaders(body, Map.of("X-IQWorks-Signature", List.of(header)), "whsec")
                        .type());
        assertEquals(
                "consent.created",
                Webhooks.verifyWebhookHeaders(body, Map.of("X-IQWORKS-SIGNATURE", new String[] {header}), "whsec")
                        .type());
        WebhookVerificationException missing = assertThrows(
                WebhookVerificationException.class,
                () -> Webhooks.verifyWebhookHeaders(body, Map.of("other", "x"), "whsec"));
        assertEquals(WebhookVerificationFailure.MISSING_SIGNATURE, missing.reason());
    }

    @Test
    void appliesAToleranceOption() {
        String header = Webhooks.signWebhookPayload(BODY, "whsec", 1000);
        byte[] body = BODY.getBytes(StandardCharsets.UTF_8);
        VerifyOptions at = VerifyOptions.defaults().withNowSeconds(1010);
        assertEquals("evt_1", Webhooks.verifyWebhook(body, header, "whsec", at).id());
        WebhookVerificationException stale = assertThrows(
                WebhookVerificationException.class,
                () -> Webhooks.verifyWebhook(body, header, "whsec", at.withToleranceSeconds(5)));
        assertEquals(WebhookVerificationFailure.TIMESTAMP_OUT_OF_TOLERANCE, stale.reason());
        assertEquals("timestamp_out_of_tolerance", stale.reason().value());
    }

    @Test
    void validatesIdempotencyKeys() {
        assertTrue(IdempotencyKey.isValid(IdempotencyKey.generate()));
        assertFalse(IdempotencyKey.isValid(null));
        assertFalse(IdempotencyKey.isValid("aaaaaaaa\n"));
    }
}
