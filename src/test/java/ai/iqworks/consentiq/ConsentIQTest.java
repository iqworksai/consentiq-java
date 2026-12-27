package ai.iqworks.consentiq;

import static ai.iqworks.consentiq.FakeHttpClient.json;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.iqworks.consentiq.generated.ConflictCode;
import ai.iqworks.consentiq.generated.ConsentPoint;
import ai.iqworks.consentiq.generated.ErrorCode;
import ai.iqworks.consentiq.generated.ServerChannel;
import java.io.IOException;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ConsentIQTest {
    private static final String SAVED = "{\"success\":true,\"consentId\":\"c1\",\"proofHash\":\"p1\"}";
    private static final Pattern UUID = Pattern.compile("[0-9a-f-]{36}");
    static final String POINT_FIELDS =
            "\"success\":true,\"branding\":{},\"content\":{\"consentItems\":[],\"dpo\":{},\"intro\":\"\",\"personalData\":[],"
                    + "\"purposeText\":\"\",\"rights\":[],\"statement\":\"\",\"subtitle\":\"\"},\"consentVariant\":\"adult\","
                    + "\"defaultLanguage\":\"en\",\"dir\":\"ltr\",\"identifierType\":\"email\",\"isRtl\":false,\"lang\":\"en\","
                    + "\"languages\":[],\"mode\":\"api\",\"recordRefusals\":true,\"requireCaptcha\":false,\"skipIfGranted\":true";
    private static final String POINT = "{" + POINT_FIELDS + ",\"token\":\"t\",\"consentItems\":[]}";

    private final FakeHttpClient http = new FakeHttpClient();

    private ConsentIQ.Builder builder() {
        return ConsentIQ.builder()
                .baseUrl("https://consent.example.com/")
                .apiKey("iqk_test")
                .identitySecret("id-secret")
                .httpClient(http)
                .retries(1)
                .baseDelay(Duration.ofMillis(1));
    }

    private ConsentIQ client() {
        return builder().build();
    }

    private static RecordConsentInput.Builder emailInput() {
        return RecordConsentInput.builder("t").email("a@b.co").items(Map.of("i1", true));
    }

    @Test
    void requiresAnHttpBaseUrl() {
        assertThrows(IllegalArgumentException.class, () -> ConsentIQ.builder().build());
        assertThrows(
                IllegalArgumentException.class,
                () -> ConsentIQ.builder().baseUrl("").build());
        assertThrows(
                IllegalArgumentException.class,
                () -> ConsentIQ.builder().baseUrl("consent.example.com").build());
    }

    @Test
    void refusesAnEmptyIdentitySecret() {
        assertThrows(
                IllegalArgumentException.class,
                () -> builder().identitySecret("").build());
    }

    @Test
    void dropsEveryTrailingSlashFromTheBaseUrl() {
        http.always(json(200, POINT));
        builder()
                .baseUrl("https://consent.example.com//base///")
                .build()
                .consentPoints()
                .get("t");
        assertEquals(
                "https://consent.example.com//base/api/public/consent-point/t",
                http.call(0).request().uri().toString());
    }

    @Test
    void refusesAnEmptyConsentPointTokenBeforeSending() {
        assertThrows(
                IllegalArgumentException.class, () -> client().consentPoints().get(""));
        assertThrows(
                IllegalArgumentException.class, () -> client().consentPoints().get(null));
        assertEquals(0, http.sent.size());
    }

    @Test
    void readsAConsentPointWithAndWithoutALanguage() {
        http.always(json(
                200,
                "{" + POINT_FIELDS
                        + ",\"token\":\"t\",\"consentItems\":[{\"consent_item_id\":\"i1\",\"label\":\"Marketing\",\"description\":\"\","
                        + "\"is_required\":false,\"data_items\":[\"email\"]}],\"unknown\":1}"));
        ConsentIQ ciq = client();
        ConsentPoint point = ciq.consentPoints().get("t/1");
        assertEquals("t", point.token());
        assertEquals("i1", point.consentItems().get(0).consentItemId());
        assertEquals(List.of("email"), point.consentItems().get(0).dataItems());
        assertEquals(
                "https://consent.example.com/api/public/consent-point/t%2F1",
                http.call(0).request().uri().toString());
        assertEquals("GET", http.call(0).request().method());
        ciq.consentPoints().get("t", "hi");
        assertEquals(
                "https://consent.example.com/api/public/consent-point/t?lang=hi",
                http.call(1).request().uri().toString());
    }

    @Nested
    class Record {
        @Test
        void postsModeApiWithTheKeyAndAGeneratedIdempotencyKey() {
            http.then(json(200, SAVED));
            RecordConsentResult result = client().consents()
                    .record(RecordConsentInput.builder("t")
                            .email("a@b.co")
                            .items(Map.of("i1", true))
                            .build());
            assertEquals(new RecordConsentResult("c1", "p1", false, null), result);
            FakeHttpClient.Sent call = http.call(0);
            assertEquals(
                    "https://consent.example.com/api/public/collect",
                    call.request().uri().toString());
            assertEquals("POST", call.request().method());
            assertEquals("Bearer iqk_test", call.header("Authorization"));
            assertEquals("application/json", call.header("Content-Type"));
            assertTrue(call.header("User-Agent").startsWith("consentiq-java/"));
            assertTrue(UUID.matcher(call.header("Idempotency-Key")).matches());
            assertEquals(
                    Map.of("token", "t", "mode", "api", "email", "a@b.co", "consentItemConsents", Map.of("i1", true)),
                    call.json());
        }

        @Test
        void sendsEveryOptionalFieldARefusalAndTheCallersKeyAndReportsAReplay() {
            http.then(json(
                    200,
                    "{\"success\":true,\"consentId\":\"c1\",\"proofHash\":\"p1\",\"consent\":{\"propertyKey\":\"pk\",\"consentMethod\":\"api\",\"consentPageId\":\"cp\","
                            + "\"consentedAt\":\"2026-01-01T00:00:00Z\",\"decisions\":{\"purposes\":[]},\"geoCountry\":null,"
                            + "\"privacyNotice\":{\"id\":\"n1\",\"version\":null},\"regulationApplied\":\"DPDP\"}}",
                    Map.of("Idempotent-Replayed", List.of("true"))));
            RecordConsentResult result = client().consents()
                    .record(RecordConsentInput.builder("t")
                            .phone("9876543210")
                            .phoneCountry("IN")
                            .refusal()
                            .channel(ServerChannel.IVR)
                            .evidenceRef("call-1")
                            .lang("hi")
                            .identityToken("v2.1.a")
                            .idempotencyKey("order-12345")
                            .build());
            assertTrue(result.replayed());
            assertEquals("pk", result.consent().propertyKey());
            assertEquals("order-12345", http.call(0).header("Idempotency-Key"));
            assertEquals(
                    Map.of(
                            "token", "t",
                            "mode", "api",
                            "phone", "9876543210",
                            "phoneCountry", "IN",
                            "refusal", true,
                            "channel", "ivr",
                            "evidenceRef", "call-1",
                            "lang", "hi",
                            "identityToken", "v2.1.a"),
                    http.call(0).json());
        }

        @Test
        void retriesALostAnswerWithTheSameIdempotencyKey() {
            http.then(FakeHttpClient.fail(new IOException("connection reset"))).then(json(200, SAVED));
            client().consents().record(emailInput().build());
            assertEquals(2, http.sent.size());
            assertEquals(http.call(0).header("Idempotency-Key"), http.call(1).header("Idempotency-Key"));
        }

        @Test
        void retriesA503AndA429WithTheSameKey() {
            http.then(json(503, "{}")).then(json(429, "{}")).then(json(200, SAVED));
            builder().retries(2).build().consents().record(emailInput().build());
            assertEquals(3, http.sent.size());
            String key = http.call(0).header("Idempotency-Key");
            assertEquals(key, http.call(1).header("Idempotency-Key"));
            assertEquals(key, http.call(2).header("Idempotency-Key"));
        }

        @Test
        void aTimeoutAfterSendingMayHaveSucceededAndCarriesTheKey() {
            http.always(FakeHttpClient.fail(new HttpTimeoutException("request timed out")));
            ConsentIQException error = assertThrows(
                    ConsentIQException.class,
                    () -> client().consents().record(emailInput().build()));
            assertEquals(ConsentIQException.TIMEOUT, error.errorCode());
            assertEquals(0, error.status());
            assertTrue(error.mayHaveSucceeded());
            assertEquals(2, http.sent.size());
            assertEquals(http.call(0).header("Idempotency-Key"), error.idempotencyKey());
            assertEquals(http.call(1).header("Idempotency-Key"), error.idempotencyKey());
        }

        @Test
        void aRepeatWithTheKeyFromTheErrorSendsThatKey() {
            http.then(FakeHttpClient.fail(new IOException("down")))
                    .then(FakeHttpClient.fail(new IOException("down")))
                    .then(json(200, SAVED));
            ConsentIQ ciq = client();
            RecordConsentInput input = emailInput().build();
            ConsentIQException error =
                    assertThrows(ConsentIQException.class, () -> ciq.consents().record(input));
            assertEquals(ConsentIQException.NETWORK_ERROR, error.errorCode());
            ciq.consents().record(input.withIdempotencyKey(error.idempotencyKey()));
            assertEquals(error.idempotencyKey(), http.call(2).header("Idempotency-Key"));
        }

        @Test
        void mapsAProblemBodyWithoutRetrying() {
            http.always(json(
                    400,
                    "{\"success\":false,\"type\":\"about:blank\",\"title\":\"Bad Request\",\"status\":400,"
                            + "\"errorCode\":\"VALIDATION_ERROR\",\"detail\":\"email is not valid\","
                            + "\"error\":\"email is not valid\",\"field\":\"email\"}"));
            ConsentIQException error = assertThrows(
                    ConsentIQException.class,
                    () -> client().consents().record(emailInput().build()));
            assertEquals(1, http.sent.size());
            assertEquals(400, error.status());
            assertEquals("VALIDATION_ERROR", error.errorCode());
            assertEquals(ErrorCode.VALIDATION_ERROR, error.apiErrorCode().orElseThrow());
            assertEquals("email", error.field());
            assertEquals("email is not valid", error.getMessage());
            assertEquals("Bad Request", error.body().get("title"));
            assertFalse(error.mayHaveSucceeded());
            assertNotNull(error.idempotencyKey());
        }

        @Test
        void readsAnAnswerThatIsNotAProblem() {
            http.always(json(403, "<html>Forbidden</html>"));
            ConsentIQException error = assertThrows(
                    ConsentIQException.class,
                    () -> client().consents().record(emailInput().build()));
            assertEquals(ConsentIQException.HTTP_ERROR, error.errorCode());
            assertEquals("ConsentIQ answered 403", error.getMessage());
            assertNull(error.body());
            assertTrue(error.apiErrorCode().isEmpty());
        }

        @Test
        void aReusedKeyConflictIsNotRetried() {
            http.always(json(
                    409, "{\"errorCode\":\"CONFLICT\",\"code\":\"idempotency_key_reused\",\"detail\":\"Key reused\"}"));
            ConsentIQException error = assertThrows(
                    ConsentIQException.class,
                    () -> client().consents().record(emailInput().build()));
            assertEquals(1, http.sent.size());
            assertEquals(409, error.status());
            assertEquals(
                    ConflictCode.IDEMPOTENCY_KEY_REUSED, error.conflictCode().orElseThrow());
            assertFalse(error.mayHaveSucceeded());
        }

        @Test
        void anInProgressConflictIsRetriedAndMayHaveSucceeded() {
            http.always(json(409, "{\"errorCode\":\"CONFLICT\",\"code\":\"idempotency_in_progress\"}"));
            ConsentIQException error = assertThrows(
                    ConsentIQException.class,
                    () -> client().consents().record(emailInput().build()));
            assertEquals(2, http.sent.size());
            assertEquals(
                    ConflictCode.IDEMPOTENCY_IN_PROGRESS, error.conflictCode().orElseThrow());
            assertTrue(error.mayHaveSucceeded());
        }

        @Test
        void aRefusalAfterALostAnswerStillMayHaveSucceeded() {
            http.then(json(502, "{}")).then(json(400, "{\"errorCode\":\"INVALID_INPUT\"}"));
            ConsentIQException error = assertThrows(
                    ConsentIQException.class,
                    () -> client().consents().record(emailInput().build()));
            assertEquals(400, error.status());
            assertTrue(error.mayHaveSucceeded());
        }

        @Test
        void aSuccessThatIsNotJsonIsReportedWithoutARetry() {
            http.always(json(200, "OK"));
            ConsentIQException error = assertThrows(
                    ConsentIQException.class,
                    () -> client().consents().record(emailInput().build()));
            assertEquals(1, http.sent.size());
            assertEquals(ConsentIQException.INVALID_RESPONSE, error.errorCode());
            assertTrue(error.mayHaveSucceeded());
        }

        @Test
        void honorsRetryAfterUpToTheMaxDelay() {
            http.then(json(429, "{\"errorCode\":\"RATE_LIMITED\"}", Map.of("Retry-After", List.of("120"))))
                    .then(json(200, SAVED));
            long started = System.nanoTime();
            builder()
                    .maxDelay(Duration.ofMillis(5))
                    .build()
                    .consents()
                    .record(emailInput().build());
            assertTrue(Duration.ofNanos(System.nanoTime() - started).toSeconds() < 5);
            assertEquals(2, http.sent.size());
        }

        @Test
        void needsAnApiKeyAndAWellFormedIdempotencyKey() {
            assertThrows(
                    IllegalStateException.class,
                    () -> builder()
                            .apiKey(null)
                            .build()
                            .consents()
                            .record(emailInput().build()));
            assertThrows(
                    IllegalArgumentException.class,
                    () -> client().consents()
                            .record(emailInput().idempotencyKey("bad key").build()));
            assertEquals(0, http.sent.size());
        }

        @Test
        void needsOneIdentifierAndOneDecision() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> RecordConsentInput.builder("t").items(Map.of()).build());
            assertThrows(
                    IllegalArgumentException.class,
                    () -> RecordConsentInput.builder("t")
                            .email("a@b.co")
                            .phone("+919876543210")
                            .items(Map.of())
                            .build());
            assertThrows(
                    IllegalArgumentException.class,
                    () -> RecordConsentInput.builder("t").email("a@b.co").build());
            assertThrows(
                    IllegalArgumentException.class,
                    () -> RecordConsentInput.builder("t")
                            .email("a@b.co")
                            .items(Map.of())
                            .refusal()
                            .build());
        }
    }

    @Nested
    class Status {
        @Test
        void signsAnIdentityTokenWithTheIdentitySecret() {
            http.then(json(200, "{\"success\":true,\"skip\":true,\"consentId\":\"c9\",\"redirectUrl\":\"https://r\"}"));
            ConsentStatusResult result = client().consents().status(ConsentStatusInput.of("t", "A@b.co"));
            assertEquals(new ConsentStatusResult(true, "c9", "https://r"), result);
            FakeHttpClient.Sent call = http.call(0);
            assertEquals(
                    "https://consent.example.com/api/public/consent-status",
                    call.request().uri().toString());
            assertEquals("POST", call.request().method());
            assertNull(call.header("Authorization"));
            String token = (String) call.json().get("identityToken");
            assertTrue(Pattern.matches("v2\\.\\d+\\.[0-9a-f]{128}", token));
            String exp = token.split("\\.")[1];
            long now = Long.parseLong(exp) - Identity.DEFAULT_TTL_SECONDS;
            assertEquals(
                    token, Identity.signIdentityToken("a@b.co", "t", "id-secret", Identity.DEFAULT_TTL_SECONDS, now));
            assertEquals("A@b.co", call.json().get("identifier"));
        }

        @Test
        void asksForASignedRedirectOnlyWhenGivenOne() {
            http.always(json(200, "{\"success\":true,\"skip\":false}"));
            ConsentIQ ciq = client();
            ciq.consents().status(ConsentStatusInput.of("t", "a@b.co").withRedirect("https://shop.example.com/next"));
            assertEquals("https://shop.example.com/next", http.call(0).json().get("redirect"));
            ciq.consents().status(ConsentStatusInput.of("t", "a@b.co"));
            assertFalse(http.call(1).json().containsKey("redirect"));
        }

        @Test
        void sendsAGivenTokenAsIsAndReadsABareAnswer() {
            http.always(json(200, "{\"success\":true,\"skip\":false}"));
            ConsentStatusResult result = builder()
                    .identitySecret(null)
                    .build()
                    .consents()
                    .status(ConsentStatusInput.of("t", "a@b.co").withIdentityToken("v2.9.x"));
            assertEquals(new ConsentStatusResult(false, null, null), result);
            assertEquals("v2.9.x", http.call(0).json().get("identityToken"));
        }

        @Test
        void needsASecretOrAToken() {
            assertThrows(
                    IllegalStateException.class,
                    () -> builder()
                            .identitySecret(null)
                            .build()
                            .consents()
                            .status(ConsentStatusInput.of("t", "a@b.co")));
            assertEquals(0, http.sent.size());
        }

        @Test
        void refusesAnIdentifierTheServerWouldRefuse() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> client().consents().status(ConsentStatusInput.of("t", "user@intranet")));
        }
    }

    @Test
    void handsOutAnInboundWebhookSharingItsSettings() {
        http.then(FakeHttpClient.fail(new IOException("down")))
                .then(json(200, "{\"success\":true,\"event_id\":\"e1\",\"status\":\"applied\"}"));
        InboundWebhook endpoint = client().inboundWebhook("https://consent.example.com/api/public/webhooks/in/x", "s");
        endpoint.updateDsrStatus(
                InboundDsrStatusInput.of("DSR-1", ai.iqworks.consentiq.generated.InboundDsrStatus.COMPLETED));
        assertEquals(2, http.sent.size());
    }

    @Test
    void reportsTheVersionTheBuildPublishes() {
        assertEquals(System.getProperty("consentiq.version"), ConsentIQ.SDK_VERSION);
    }
}
