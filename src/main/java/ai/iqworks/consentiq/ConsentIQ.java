package ai.iqworks.consentiq;

import ai.iqworks.consentiq.generated.Operation;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.StringJoiner;

/**
 * The ConsentIQ server client. Create one with {@link #builder()} and share it: it is thread-safe.
 *
 * <pre>{@code
 * ConsentIQ consentiq = ConsentIQ.builder()
 *         .baseUrl("https://consent.iqworks.ai")
 *         .apiKey(System.getenv("CONSENTIQ_KEY"))
 *         .identitySecret(System.getenv("CONSENTIQ_IDENTITY_SECRET"))
 *         .build();
 * }</pre>
 */
public final class ConsentIQ {
    /** This SDK's version, sent in the User-Agent header. */
    public static final String SDK_VERSION = "0.1.0";

    private final String baseUrl;
    private final String apiKey;
    private final String identitySecret;
    private final HttpTransport http;
    private final ConsentPoints consentPoints;
    private final Consents consents;

    private ConsentIQ(Builder b) {
        this.baseUrl = withoutTrailingSlashes(b.baseUrl);
        this.apiKey = b.apiKey;
        this.identitySecret = b.identitySecret;
        this.http = new HttpTransport(b.options);
        this.consentPoints = new ConsentPoints(this);
        this.consents = new Consents(this);
    }

    /** Starts a client. */
    public static Builder builder() {
        return new Builder();
    }

    /** Reads consent pages. */
    public ConsentPoints consentPoints() {
        return consentPoints;
    }

    /** Records and checks consent. */
    public Consents consents() {
        return consents;
    }

    /**
     * An inbound webhook endpoint, sharing this client's HTTP client, retry and timeout settings.
     *
     * @param url the endpoint URL from Settings &gt; Inbound webhooks in ConsentIQ
     * @param secret the endpoint's signing secret, shown once when it was created
     * @return the endpoint
     */
    public InboundWebhook inboundWebhook(String url, String secret) {
        return new InboundWebhook(url, secret, http);
    }

    HttpTransport http() {
        return http;
    }

    String apiKey() {
        return apiKey;
    }

    String identitySecret() {
        return identitySecret;
    }

    URI url(Operation operation, Map<String, String> pathParams, Map<String, String> query) {
        String path = operation.buildPath(pathParams);
        StringJoiner search = new StringJoiner("&", "?", "");
        search.setEmptyValue("");
        query.forEach((name, value) -> {
            if (value != null && !value.isEmpty()) search.add(encode(name) + "=" + encode(value));
        });
        return URI.create(baseUrl + path + search);
    }

    static Map<String, String> params(String... pairs) {
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) map.put(pairs[i], pairs[i + 1]);
        return map;
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }

    // A loop rather than a regex, which backtracks quadratically on a long run of slashes not at the end.
    private static String withoutTrailingSlashes(String url) {
        int end = url.length();
        while (end > 0 && url.charAt(end - 1) == '/') end--;
        return url.substring(0, end);
    }

    /** Builds a {@link ConsentIQ} client. */
    public static final class Builder {
        private String baseUrl;
        private String apiKey;
        private String identitySecret;
        private ClientOptions options = ClientOptions.defaults();

        private Builder() {}

        /** The ConsentIQ host your properties live on, as the integration guide shows it. Required. */
        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        /** A server API key (iqk_...) from the property's Credentials. Needed to record consent. */
        public Builder apiKey(String apiKey) {
            this.apiKey = apiKey;
            return this;
        }

        /** The property's identity secret. Needed for {@link Consents#status} unless you pass an identity token. */
        public Builder identitySecret(String identitySecret) {
            this.identitySecret = identitySecret;
            return this;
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

        /**
         * The HTTP client to send with, for a proxy, an executor or tests. Defaults to a new one. It must not follow
         * redirects: a redirect is reported as an error, never followed, so credentials never reach another host.
         */
        public Builder httpClient(HttpClient httpClient) {
            this.options = options.withHttpClient(httpClient);
            return this;
        }

        /**
         * @return the client
         * @throws IllegalArgumentException when baseUrl is missing or not http(s), a secret is set but empty, or the
         *     API key holds a line break
         */
        public ConsentIQ build() {
            if (baseUrl == null || !(baseUrl.startsWith("https://") || baseUrl.startsWith("http://"))) {
                throw new IllegalArgumentException(
                        "baseUrl is required: the ConsentIQ host from the integration guide, starting with https://");
            }
            if (identitySecret != null) Crypto.requireSecret(identitySecret);
            if (apiKey != null && (apiKey.indexOf('\r') >= 0 || apiKey.indexOf('\n') >= 0)) {
                throw new IllegalArgumentException("apiKey must not contain a line break");
            }
            return new ConsentIQ(this);
        }
    }
}
