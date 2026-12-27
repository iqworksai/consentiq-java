package ai.iqworks.consentiq;

import ai.iqworks.consentiq.generated.ConflictCode;
import ai.iqworks.consentiq.generated.Protocol;
import ai.iqworks.consentiq.generated.WireFormatException;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Flow;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;

/**
 * Every request this SDK sends is safe to repeat: reads, a consent save carrying an Idempotency-Key, and an inbound
 * event carrying its event_id. So network failures, timeouts and transient statuses are all retried with the same
 * request.
 */
final class HttpTransport {
    static final int MAX_BODY_BYTES = 10 * 1024 * 1024;

    private static final Set<Integer> RETRY_STATUSES = Set.of(429, 500, 502, 503, 504);
    private static final String USER_AGENT = "consentiq-java/" + ConsentIQ.SDK_VERSION;

    record Request(
            String method,
            URI uri,
            String body,
            Supplier<Map<String, String>> headers,
            String idempotencyKey,
            Class<? extends Record> responseType) {}

    record Response(int status, Map<String, Object> body, HttpHeaders headers) {}

    private record Answer(int status, HttpHeaders headers, String body) {}

    private static final class TooLarge extends IOException {
        private static final long serialVersionUID = 1L;

        TooLarge() {
            super("The answer is larger than " + MAX_BODY_BYTES + " bytes");
        }
    }

    private final HttpClient client;
    private final ClientOptions options;

    HttpTransport(ClientOptions options) {
        this.options = options;
        this.client = options.httpClient() != null
                ? options.httpClient()
                : HttpClient.newBuilder()
                        .followRedirects(HttpClient.Redirect.NEVER)
                        .build();
    }

    ClientOptions options() {
        return options;
    }

    Response send(Request request) {
        ConsentIQException lastError = null;
        Long retryAfterMs = null;
        // Kept across attempts: a refusal that follows a lost answer does not undo what that attempt did.
        boolean mayHaveSucceeded = false;
        String key = request.idempotencyKey();
        for (int attempt = 0; attempt <= options.retries(); attempt++) {
            if (attempt > 0) sleep(backoffMs(attempt - 1, retryAfterMs), key, mayHaveSucceeded);
            Answer answer;
            try {
                answer = exchange(request);
            } catch (TimeoutException | HttpTimeoutException e) {
                mayHaveSucceeded = true;
                lastError = failure("ConsentIQ did not answer in time", 0, ConsentIQException.TIMEOUT, key, e);
                retryAfterMs = null;
                continue;
            } catch (TooLarge e) {
                throw failure(e.getMessage(), 0, ConsentIQException.INVALID_RESPONSE, key, e);
            } catch (IOException e) {
                mayHaveSucceeded = true;
                lastError = failure("Could not reach ConsentIQ", 0, ConsentIQException.NETWORK_ERROR, key, e);
                retryAfterMs = null;
                continue;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw cancelled(key, true, e);
            }

            int status = answer.status();
            Map<String, Object> body = Json.parseObject(answer.body());
            boolean ok = status >= 200 && status < 300;
            if (ok) {
                // The request may well have taken effect, so an answer we cannot read is reported, never resent.
                String problem = body == null
                        ? "ConsentIQ answered with something other than a JSON object"
                        : missingOrWrong(request.responseType(), body);
                if (problem != null) {
                    throw failure(problem, status, ConsentIQException.INVALID_RESPONSE, key, null);
                }
                return new Response(status, body, answer.headers());
            }
            if (status >= 300 && status < 400) {
                throw new ConsentIQException(
                        "ConsentIQ answered with a redirect, which the SDK does not follow",
                        status,
                        ConsentIQException.HTTP_ERROR,
                        null,
                        null,
                        body,
                        mayHaveSucceeded,
                        key,
                        null);
            }

            boolean inProgress = status == 409
                    && body != null
                    && ConflictCode.IDEMPOTENCY_IN_PROGRESS.value().equals(body.get("code"));
            if (status >= 500 || inProgress) mayHaveSucceeded = true;
            ConsentIQException error = ConsentIQException.fromResponse(status, body, mayHaveSucceeded, key);
            if (!inProgress && !RETRY_STATUSES.contains(status)) throw error;
            lastError = error;
            retryAfterMs = retryAfterMs(answer.headers(), Instant.now());
        }
        throw lastError;
    }

    /** One attempt, with the timeout covering the whole answer, body included. */
    private Answer exchange(Request request) throws IOException, InterruptedException, TimeoutException {
        CompletableFuture<HttpResponse<byte[]>> future =
                client.sendAsync(build(request), info -> new Capped(info.statusCode()));
        try {
            HttpResponse<byte[]> response = future.get(options.timeout().toMillis(), TimeUnit.MILLISECONDS);
            return new Answer(
                    response.statusCode(), response.headers(), new String(response.body(), StandardCharsets.UTF_8));
        } catch (TimeoutException | InterruptedException e) {
            future.cancel(true);
            throw e;
        } catch (CancellationException e) {
            throw new IOException("The request was cancelled", e);
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof IOException io) throw io;
            throw new IOException("Could not reach ConsentIQ", cause);
        }
    }

    private HttpRequest build(Request request) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(request.uri())
                .timeout(options.timeout())
                .header("Accept", "application/json")
                .header("User-Agent", USER_AGENT);
        if (request.body() != null) builder.header("Content-Type", "application/json");
        if (request.idempotencyKey() != null) builder.header(Protocol.IDEMPOTENCY_HEADER, request.idempotencyKey());
        if (request.headers() != null) request.headers().get().forEach(builder::setHeader);
        builder.method(
                request.method(),
                request.body() == null
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(request.body(), StandardCharsets.UTF_8));
        return builder.build();
    }

    /** Why the answer does not fit the response type, or null when it does. */
    static String missingOrWrong(Class<? extends Record> type, Map<String, Object> body) {
        if (type == null) return null;
        try {
            type.getMethod("fromMap", Map.class).invoke(null, body);
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof WireFormatException wrong) {
                return "ConsentIQ's answer has a value of the wrong type: " + wrong.getMessage();
            }
            throw new IllegalStateException("Cannot read " + type.getName(), e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read " + type.getName(), e);
        }
        String problem = ResponseShape.problem(type, body);
        return problem == null ? null : "ConsentIQ's answer has " + problem;
    }

    private long backoffMs(int attempt, Long retryAfterMs) {
        long max = options.maxDelay().toMillis();
        if (retryAfterMs != null) return Math.min(retryAfterMs, max);
        double exponential = options.baseDelay().toMillis() * Math.pow(2, attempt);
        double jittered = exponential / 2 + ThreadLocalRandom.current().nextDouble() * (exponential / 2);
        return (long) Math.min(jittered, max);
    }

    /** Retry-After as delta-seconds or an HTTP-date, in milliseconds from now; null when absent or unreadable. */
    static Long retryAfterMs(HttpHeaders headers, Instant now) {
        String value = headers.firstValue("Retry-After").map(String::strip).orElse(null);
        if (value == null || value.isEmpty()) return null;
        if (value.chars().allMatch(c -> c >= '0' && c <= '9')) {
            // Capped before multiplying, so a huge value cannot overflow.
            return value.length() > 9 ? Long.MAX_VALUE : Long.parseLong(value) * 1000;
        }
        try {
            Instant at = ZonedDateTime.parse(value, DateTimeFormatter.RFC_1123_DATE_TIME)
                    .toInstant();
            return Math.max(0, Duration.between(now, at).toMillis());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static void sleep(long ms, String key, boolean mayHaveSucceeded) {
        if (ms <= 0) return;
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw cancelled(key, mayHaveSucceeded, e);
        }
    }

    private static ConsentIQException failure(String message, int status, String code, String key, Throwable cause) {
        return new ConsentIQException(message, status, code, null, null, null, true, key, cause);
    }

    private static ConsentIQException cancelled(String key, boolean mayHaveSucceeded, InterruptedException cause) {
        return new ConsentIQException(
                "The thread was interrupted, so the request was stopped",
                0,
                ConsentIQException.CANCELED,
                null,
                null,
                null,
                mayHaveSucceeded,
                key,
                cause);
    }

    static Duration positive(Duration value, String name) {
        if (value == null || value.isNegative() || value.isZero()) {
            throw new IllegalArgumentException(name + " must be a positive duration");
        }
        return value;
    }

    /**
     * Collects the body up to {@link #MAX_BODY_BYTES}. A larger success is refused; a larger refusal is dropped, so it
     * is reported and retried by its status alone.
     */
    private static final class Capped implements HttpResponse.BodySubscriber<byte[]> {
        private final CompletableFuture<byte[]> result = new CompletableFuture<>();
        private final boolean success;
        private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        private Flow.Subscription subscription;

        Capped(int status) {
            this.success = status >= 200 && status < 300;
        }

        @Override
        public CompletionStage<byte[]> getBody() {
            return result;
        }

        @Override
        public void onSubscribe(Flow.Subscription subscription) {
            this.subscription = subscription;
            subscription.request(Long.MAX_VALUE);
        }

        @Override
        public void onNext(List<ByteBuffer> items) {
            if (result.isDone()) return;
            for (ByteBuffer item : items) {
                if (bytes.size() + item.remaining() > MAX_BODY_BYTES) {
                    subscription.cancel();
                    if (success) result.completeExceptionally(new TooLarge());
                    else result.complete(new byte[0]);
                    return;
                }
                byte[] chunk = new byte[item.remaining()];
                item.get(chunk);
                bytes.writeBytes(chunk);
            }
        }

        @Override
        public void onError(Throwable throwable) {
            result.completeExceptionally(throwable);
        }

        @Override
        public void onComplete() {
            result.complete(bytes.toByteArray());
        }
    }
}
