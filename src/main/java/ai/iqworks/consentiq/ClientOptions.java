package ai.iqworks.consentiq;

import java.net.http.HttpClient;
import java.time.Duration;

record ClientOptions(Duration timeout, int retries, Duration baseDelay, Duration maxDelay, HttpClient httpClient) {
    static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(10);
    static final int DEFAULT_RETRIES = 3;
    static final Duration DEFAULT_BASE_DELAY = Duration.ofMillis(500);
    static final Duration DEFAULT_MAX_DELAY = Duration.ofSeconds(30);

    static ClientOptions defaults() {
        return new ClientOptions(DEFAULT_TIMEOUT, DEFAULT_RETRIES, DEFAULT_BASE_DELAY, DEFAULT_MAX_DELAY, null);
    }

    ClientOptions withTimeout(Duration value) {
        return new ClientOptions(HttpTransport.positive(value, "timeout"), retries, baseDelay, maxDelay, httpClient);
    }

    ClientOptions withRetries(int value) {
        if (value < 0) throw new IllegalArgumentException("retries must be 0 or more");
        return new ClientOptions(timeout, value, baseDelay, maxDelay, httpClient);
    }

    ClientOptions withBaseDelay(Duration value) {
        if (value == null || value.isNegative()) throw new IllegalArgumentException("baseDelay must not be negative");
        return new ClientOptions(timeout, retries, value, maxDelay, httpClient);
    }

    ClientOptions withMaxDelay(Duration value) {
        if (value == null || value.isNegative()) throw new IllegalArgumentException("maxDelay must not be negative");
        return new ClientOptions(timeout, retries, baseDelay, value, httpClient);
    }

    ClientOptions withHttpClient(HttpClient value) {
        if (value != null && value.followRedirects() != HttpClient.Redirect.NEVER) {
            throw new IllegalArgumentException(
                    "httpClient must not follow redirects, so the API key is never sent to another host");
        }
        return new ClientOptions(timeout, retries, baseDelay, maxDelay, value);
    }
}
