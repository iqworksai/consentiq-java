package ai.iqworks.consentiq;

import ai.iqworks.consentiq.generated.ConsentPoint;
import ai.iqworks.consentiq.generated.Operation;
import ai.iqworks.consentiq.generated.Operations;

/** Reads consent pages. Get it from {@link ConsentIQ#consentPoints()}. */
public final class ConsentPoints {
    private final ConsentIQ client;

    ConsentPoints(ConsentIQ client) {
        this.client = client;
    }

    /**
     * Reads a consent page in its default language.
     *
     * @param token the consent point token
     * @return the consent page, with its consent items
     * @throws ConsentIQException when ConsentIQ refuses or cannot be reached
     */
    public ConsentPoint get(String token) {
        return get(token, null);
    }

    /**
     * Reads a consent page.
     *
     * @param token the consent point token
     * @param lang the language code to read it in, or null for its default
     * @return the consent page, with its consent items
     * @throws ConsentIQException when ConsentIQ refuses or cannot be reached
     */
    public ConsentPoint get(String token, String lang) {
        Operation op = Operations.GET_CONSENT_POINT;
        HttpTransport.Response response = client.http()
                .send(new HttpTransport.Request(
                        op.method(),
                        client.url(op, ConsentIQ.params("token", token), ConsentIQ.params("lang", lang)),
                        null,
                        null,
                        null,
                        ConsentPoint.class));
        return ConsentPoint.fromMap(response.body());
    }
}
