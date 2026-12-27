# consentiq-java

Server-side Java SDK for ConsentIQ. Record consent from your backend, check whether a person
already consented, send events from your own systems through an inbound webhook, and verify the
webhooks ConsentIQ sends you.

Java 17 or later. One runtime dependency, Jackson databind (2.12 or later; the SDK is built against 2.23.1).

Gradle:

```kotlin
implementation("ai.iqworks:consentiq-java:0.1.0")
```

Maven:

```xml
<dependency>
  <groupId>ai.iqworks</groupId>
  <artifactId>consentiq-java</artifactId>
  <version>0.1.0</version>
</dependency>
```

## Set up

```java
import ai.iqworks.consentiq.ConsentIQ;

ConsentIQ consentiq = ConsentIQ.builder()
        .baseUrl("https://<your ConsentIQ host>")                     // as the integration guide shows it
        .apiKey(System.getenv("CONSENTIQ_KEY"))                       // server API key from the property's Credentials
        .identitySecret(System.getenv("CONSENTIQ_IDENTITY_SECRET"))   // optional, for consents().status
        .build();
```

Keep the API key and secrets on your server. Never send them to a browser or an app.

The client is thread-safe: create one and share it.

## Record consent

```java
import ai.iqworks.consentiq.RecordConsentInput;
import ai.iqworks.consentiq.RecordConsentResult;
import ai.iqworks.consentiq.generated.ConsentPoint;
import ai.iqworks.consentiq.generated.ServerChannel;

ConsentPoint point = consentiq.consentPoints().get("<consent point token>");
// point.consentItems(): consentItemId(), label(), description(), dataItems(), isRequired()

RecordConsentResult result = consentiq.consents().record(
        RecordConsentInput.builder("<consent point token>")
                .email("person@example.com")              // or .phone("+919876543210")
                .items(Map.of("<consent_item_id>", true)) // every required item must be true
                .channel(ServerChannel.API)               // optional: API, CHATBOT or IVR
                .evidenceRef("order-1234")                // optional: what proves the person agreed
                .idempotencyKey("order-1234")             // recommended: your own ID for this one decision
                .build());
String consentId = result.consentId();
String proofHash = result.proofHash();
```

Each save carries an idempotency key, and a failed or timed-out request is retried with the same
key, so a retry returns the first record instead of creating a second one. Pass your own
`idempotencyKey`, built from the order, call or message ID, so a repeat that starts on your side is
covered too, such as a redelivered message or a restarted process. A key is remembered for a day.

- It takes 8 to 128 letters, digits, `-` or `_`. Hash an ID that has other characters, such as a
  WhatsApp message ID, to hex with SHA-256. `IdempotencyKey.isValid(key)` checks one.
- Use a new key for each new decision. The same key with different input is refused with the code
  `idempotency_key_reused`.

If `record()` still fails after its retries, the exception carries the key it used. Call it again
with that key and the same input:

```java
import ai.iqworks.consentiq.ConsentIQException;

try {
    consentiq.consents().record(input);
} catch (ConsentIQException error) {
    if (!error.mayHaveSucceeded()) throw error;
    saveForLater(input.withIdempotencyKey(error.idempotencyKey()));
}
```

## Check existing consent

```java
import ai.iqworks.consentiq.ConsentStatusInput;
import ai.iqworks.consentiq.ConsentStatusResult;

ConsentStatusResult status = consentiq.consents().status(
        ConsentStatusInput.of("<consent point token>", "person@example.com"));
if (status.skip()) {
    String consentId = status.consentId();
}
```

The client signs an identity token with `identitySecret`. To sign one yourself, for example to
hand it to a web page, use `Identity.signIdentityToken(identifier, consentPointToken, secret)`.
Phone numbers must be in E.164 form with their country code. An identifier ConsentIQ would refuse,
such as an email without a dot in its domain or a phone number too short to be valid, throws an
`IllegalArgumentException` instead of signing a token the server cannot match.

Call `withRedirect(url)` on the input, with a URL on one of the consent page's redirect origins, to
get it back signed as `redirectUrl()` when `skip()` is true.

## Send events from your systems

Create an endpoint under **Settings > Inbound webhooks** in ConsentIQ and keep its URL and signing
secret.

```java
import ai.iqworks.consentiq.InboundConsentInput;
import ai.iqworks.consentiq.InboundDsrStatusInput;
import ai.iqworks.consentiq.InboundWebhook;
import ai.iqworks.consentiq.generated.InboundDsrStatus;

InboundWebhook endpoint = consentiq.inboundWebhook(
        System.getenv("CONSENTIQ_INBOUND_URL"),
        System.getenv("CONSENTIQ_INBOUND_SECRET"));

endpoint.assertConsent(InboundConsentInput.email("person@example.com", Map.of("<consent_item_id>", true))
        .withEventId("crm-event-123")); // optional; a resend with the same id is ignored
endpoint.withdrawConsent(InboundConsentInput.email("person@example.com", Map.of("<consent_item_id>", false)));
endpoint.updateDsrStatus(InboundDsrStatusInput.of("DSR-0042", InboundDsrStatus.COMPLETED));
```

`InboundWebhook.builder(url, secret).build()` creates one on its own, without an API key.

## Verify ConsentIQ's webhooks

```java
import ai.iqworks.consentiq.VerifiedWebhook;
import ai.iqworks.consentiq.WebhookVerificationException;
import ai.iqworks.consentiq.Webhooks;

@PostMapping("/hooks/consentiq")
ResponseEntity<Void> receive(@RequestBody byte[] body, @RequestHeader HttpHeaders headers) {
    try {
        VerifiedWebhook event = Webhooks.verifyWebhook(
                body,
                String.join(", ", headers.getOrEmpty(Webhooks.SIGNATURE_HEADER)),
                System.getenv("CONSENTIQ_WEBHOOK_SECRET"));
        if (event.isConsentEvent()) {
            // event.consentEvent().data().decisions().purposes() ...
        }
        return ResponseEntity.ok().build();
    } catch (WebhookVerificationException e) {
        return ResponseEntity.badRequest().build();
    }
}
```

Pass the raw body: the signature covers the exact bytes. `verifyWebhookHeaders(body, headers, secret)`
reads the signature from a map of request headers instead, matched without regard to case; a header
sent more than once is read as its values joined with `, `. During a secret rotation a webhook
carries one `v1` per secret, and any one that matches verifies. Both throw a `WebhookVerificationException` with a
`reason()` (a `WebhookVerificationFailure`) when the signature is missing, malformed, too old or
wrong, or the body is not an event, and an `IllegalArgumentException` when the secret is empty.

## Errors and retries

A refused request throws `ConsentIQException` with `status()`, `errorCode()`, `field()` and
`code()`. Network failures, timeouts, `429` and `5xx` answers are retried up to three times with
backoff, honoring `Retry-After` (seconds or an HTTP date, capped at `maxDelay`); `retries(0)` sends
once. The timeout covers the whole answer, body included. A success over 10 MiB is refused as
`INVALID_RESPONSE`; a larger refusal is reported as `HTTP_ERROR` and retried by its status.
Redirects are never followed: a `3xx` is reported as an error, so the API key never reaches another
host, and a custom `HttpClient` that follows redirects is refused. A success that is not JSON, does not
fit the model, lacks a field the API always sends or holds null where the API never does, at any
depth, is reported as `INVALID_RESPONSE` with `mayHaveSucceeded()` true and is not retried. An interrupted thread stops the
request with `CANCELED` and keeps its interrupt flag. `mayHaveSucceeded()` is true when the request may have been
recorded even though no answer arrived, and `idempotencyKey()` is the key `consents().record` sent.
Tune it with `retries`, `baseDelay`, `maxDelay` and `timeout` on the builder, or pass your own
`java.net.http.HttpClient`.

## Development

```sh
git clone https://github.com/iqworksai/consentiq-sdk-tests consentiq-sdk-tests
./gradlew build
```

The build runs the unit tests and every case of the shared conformance vectors in
`consentiq-sdk-tests`, which every ConsentIQ server SDK passes. Set `CONSENTIQ_SDK_VECTORS` to the
path of a `vectors.json` to read it from elsewhere. `./gradlew spotlessApply` formats
the code.

The `ai.iqworks.consentiq.generated` package is generated from the ConsentIQ OpenAPI spec, API
version 1.0.0 and webhook contract 2026-09-10 (`Protocol.API_VERSION` and
`Protocol.WEBHOOK_CONTRACT_VERSION`). Do not edit it by hand.

## License

[MIT](LICENSE)
