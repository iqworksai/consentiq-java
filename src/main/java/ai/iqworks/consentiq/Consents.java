package ai.iqworks.consentiq;

import ai.iqworks.consentiq.generated.CollectRequest;
import ai.iqworks.consentiq.generated.CollectResponse;
import ai.iqworks.consentiq.generated.ConsentStatusRequest;
import ai.iqworks.consentiq.generated.ConsentStatusResponse;
import ai.iqworks.consentiq.generated.Operation;
import ai.iqworks.consentiq.generated.Operations;
import ai.iqworks.consentiq.generated.Protocol;
import java.util.Map;

/** Records and checks consent. Get it from {@link ConsentIQ#consents()}. */
public final class Consents {
    private final ConsentIQ client;

    Consents(ConsentIQ client) {
        this.client = client;
    }

    /**
     * Records a consent decision. The save carries an idempotency key, the caller's or a generated one, and a failed
     * or timed-out attempt is retried with the same key, so a retry returns the first record instead of creating a
     * second one.
     *
     * @param input the decision
     * @return the record
     * @throws IllegalStateException when the client has no API key
     * @throws IllegalArgumentException when the idempotency key is not 8 to 128 letters, digits, hyphens or
     *     underscores
     * @throws ConsentIQException when ConsentIQ refuses or cannot be reached; it carries the key used
     */
    public RecordConsentResult record(RecordConsentInput input) {
        String apiKey = client.apiKey();
        if (apiKey == null || apiKey.isEmpty()) {
            throw new IllegalStateException(
                    "apiKey is required to record consent: create a server API key under the property's Credentials");
        }
        String key = input.idempotencyKey() != null ? input.idempotencyKey() : IdempotencyKey.generate();
        if (!IdempotencyKey.isValid(key)) {
            throw new IllegalArgumentException(
                    "idempotencyKey must be 8 to 128 letters, digits, hyphens or underscores");
        }
        CollectRequest body = new CollectRequest(
                input.channel() == null ? null : input.channel().value(),
                input.refusal() ? null : input.items(),
                input.email(),
                blankToNull(input.evidenceRef()),
                blankToNull(input.identityToken()),
                blankToNull(input.lang()),
                Protocol.COLLECT_SERVER_MODE,
                input.email() != null ? null : input.phone(),
                blankToNull(input.phoneCountry()),
                input.refusal() ? Boolean.TRUE : null,
                input.token());
        Operation op = Operations.RECORD_CONSENT;
        String authorization = "Bearer " + apiKey;
        HttpTransport.Response response = client.http()
                .send(new HttpTransport.Request(
                        op.method(),
                        client.url(op, Map.of(), Map.of()),
                        Json.write(body.toMap()),
                        () -> Map.of("Authorization", authorization),
                        key,
                        CollectResponse.class));
        CollectResponse answer = CollectResponse.fromMap(response.body());
        boolean replayed = "true"
                .equals(response.headers()
                        .firstValue(Protocol.IDEMPOTENCY_REPLAYED_HEADER)
                        .orElse(null));
        return new RecordConsentResult(answer.consentId(), answer.proofHash(), replayed, answer.consent());
    }

    /**
     * Checks whether a person already holds a current consent with every required item granted. Without an identity
     * token in the input, the client signs one with its identity secret.
     *
     * @param input the check
     * @return the answer
     * @throws IllegalStateException when the input has no identity token and the client has no identity secret
     * @throws IllegalArgumentException when the identifier is one ConsentIQ would refuse
     * @throws ConsentIQException when ConsentIQ refuses or cannot be reached
     */
    public ConsentStatusResult status(ConsentStatusInput input) {
        String identityToken = input.identityToken();
        if (identityToken == null || identityToken.isEmpty()) {
            if (client.identitySecret() == null) {
                throw new IllegalStateException(
                        "identitySecret is required to check consent from a server, or pass identityToken");
            }
            identityToken = Identity.signIdentityToken(input.identifier(), input.token(), client.identitySecret());
        }
        ConsentStatusRequest body = new ConsentStatusRequest(
                null,
                null,
                input.identifier(),
                identityToken,
                null,
                null,
                blankToNull(input.redirect()),
                input.token());
        Operation op = Operations.GET_CONSENT_STATUS;
        HttpTransport.Response response = client.http()
                .send(new HttpTransport.Request(
                        op.method(),
                        client.url(op, Map.of(), Map.of()),
                        Json.write(body.toMap()),
                        null,
                        null,
                        ConsentStatusResponse.class));
        ConsentStatusResponse answer = ConsentStatusResponse.fromMap(response.body());
        return new ConsentStatusResult(Boolean.TRUE.equals(answer.skip()), answer.consentId(), answer.redirectUrl());
    }

    private static String blankToNull(String value) {
        return value == null || value.isEmpty() ? null : value;
    }
}
