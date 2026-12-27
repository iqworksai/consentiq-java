package ai.iqworks.consentiq;

import ai.iqworks.consentiq.generated.InboundEvent;
import ai.iqworks.consentiq.generated.InboundEventType;
import ai.iqworks.consentiq.generated.InboundIdentifier;
import ai.iqworks.consentiq.generated.InboundResponse;
import ai.iqworks.consentiq.generated.Operations;
import ai.iqworks.consentiq.generated.Protocol;
import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Sends events to a ConsentIQ inbound webhook endpoint. Each request is signed afresh on every attempt, and a resend
 * keeps the same event_id, so ConsentIQ applies an event once however many times it arrives.
 *
 * <p>Create one from {@link ConsentIQ#inboundWebhook(String, String)}, or on its own with
 * {@link #builder(String, String)}, which needs no API key.
 */
public final class InboundWebhook {
    private static final DateTimeFormatter ISO_MILLIS =
            DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC);

    private final URI url;
    private final String secret;
    private final HttpTransport http;

    InboundWebhook(String url, String secret, HttpTransport http) {
        if (url == null || !(url.startsWith("https://") || url.startsWith("http://"))) {
            throw new IllegalArgumentException("url must be the endpoint URL from ConsentIQ, starting with https://");
        }
        Crypto.requireSecret(secret);
        this.url = URI.create(url);
        this.secret = secret;
        this.http = http;
    }

    /**
     * Starts an endpoint that does not share a {@link ConsentIQ} client's settings.
     *
     * @param url the endpoint URL from Settings &gt; Inbound webhooks in ConsentIQ
     * @param secret the endpoint's signing secret, shown once when it was created
     * @return a builder
     */
    public static Builder builder(String url, String secret) {
        return new Builder(url, secret);
    }

    /** Records consent the person gave in one of your own systems. */
    public InboundResult assertConsent(InboundConsentInput input) {
        return consent(InboundEventType.CONSENT_ASSERTED, input);
    }

    /** Records a withdrawal the person made in one of your own systems. */
    public InboundResult withdrawConsent(InboundConsentInput input) {
        return consent(InboundEventType.CONSENT_WITHDRAWN, input);
    }

    /** Closes a rights request that your own team fulfilled or rejected. */
    public InboundResult updateDsrStatus(InboundDsrStatusInput input) {
        String eventId = input.eventId() != null ? input.eventId() : IdempotencyKey.generate();
        return send(new InboundEvent(
                null,
                eventId,
                null,
                occurredAt(input.occurredAt()),
                input.requestId(),
                input.status().value(),
                InboundEventType.DSR_STATUS_UPDATE.value()));
    }

    private InboundResult consent(InboundEventType type, InboundConsentInput input) {
        String eventId = input.eventId() != null ? input.eventId() : IdempotencyKey.generate();
        return send(new InboundEvent(
                input.decisions(),
                eventId,
                new InboundIdentifier(input.identifierType().value(), input.identifier()),
                occurredAt(input.occurredAt()),
                null,
                null,
                type.value()));
    }

    private InboundResult send(InboundEvent event) {
        String body = Json.write(event.toMap());
        HttpTransport.Response response = http.send(new HttpTransport.Request(
                Operations.SEND_INBOUND_EVENT.method(),
                url,
                body,
                () -> Map.of(Protocol.SIGNATURE_HEADER, Webhooks.signWebhookPayload(body, secret)),
                null,
                InboundResponse.class));
        InboundResponse answer = InboundResponse.fromMap(response.body());
        return new InboundResult(
                event.eventId(), answer.eventId(), answer.status(), Boolean.TRUE.equals(answer.duplicate()));
    }

    private static String occurredAt(Instant value) {
        return ISO_MILLIS.format(value != null ? value : Instant.now());
    }

    /** Builds an {@link InboundWebhook}. */
    public static final class Builder {
        private final String url;
        private final String secret;
        private ClientOptions options = ClientOptions.defaults();

        private Builder(String url, String secret) {
            this.url = url;
            this.secret = secret;
        }

        /** Per-attempt timeout. Defaults to 10 seconds. */
        public Builder timeout(Duration timeout) {
            this.options = options.withTimeout(timeout);
            return this;
        }

        /** Retries after the first attempt. Defaults to 3. */
        public Builder retries(int retries) {
            this.options = options.withRetries(retries);
            return this;
        }

        /** First backoff, doubled each retry. Defaults to 500 milliseconds. */
        public Builder baseDelay(Duration baseDelay) {
            this.options = options.withBaseDelay(baseDelay);
            return this;
        }

        /** Ceiling on any one wait, including a server's Retry-After. Defaults to 30 seconds. */
        public Builder maxDelay(Duration maxDelay) {
            this.options = options.withMaxDelay(maxDelay);
            return this;
        }

        /** The HTTP client to send with. Defaults to a new one. It must not follow redirects. */
        public Builder httpClient(HttpClient httpClient) {
            this.options = options.withHttpClient(httpClient);
            return this;
        }

        /**
         * @return the endpoint
         * @throws IllegalArgumentException when the URL is not http(s) or the secret is empty
         */
        public InboundWebhook build() {
            return new InboundWebhook(url, secret, new HttpTransport(options));
        }
    }
}
