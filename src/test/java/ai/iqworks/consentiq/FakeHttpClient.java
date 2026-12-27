package ai.iqworks.consentiq;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.Authenticator;
import java.net.CookieHandler;
import java.net.ProxySelector;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Flow;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSession;

/** An HttpClient that answers from a queue and records what it was sent. */
final class FakeHttpClient extends HttpClient {
    interface Answer {
        HttpResponse<String> answer(HttpRequest request) throws IOException;
    }

    record Sent(HttpRequest request, String body) {
        String header(String name) {
            return request.headers().firstValue(name).orElse(null);
        }

        Map<String, Object> json() {
            return Json.parseObject(body);
        }
    }

    private final Deque<Answer> answers = new ArrayDeque<>();
    private Answer fallback;
    final List<Sent> sent = new ArrayList<>();

    FakeHttpClient then(Answer answer) {
        answers.add(answer);
        return this;
    }

    FakeHttpClient always(Answer answer) {
        fallback = answer;
        return this;
    }

    Sent call(int i) {
        return sent.get(i);
    }

    static Answer json(int status, String body) {
        return json(status, body, Map.of());
    }

    static Answer json(int status, String body, Map<String, List<String>> headers) {
        return request -> new FakeResponse(request, status, body, HttpHeaders.of(headers, (a, b) -> true));
    }

    static Answer fail(IOException e) {
        return request -> {
            throw e;
        };
    }

    /** Never answers, as a server that stops sending halfway through a body. */
    static Answer hang() {
        return request -> null;
    }

    @Override
    public <T> HttpResponse<T> send(HttpRequest request, HttpResponse.BodyHandler<T> handler) {
        throw new UnsupportedOperationException("The SDK sends with sendAsync");
    }

    private Answer next(HttpRequest request) {
        sent.add(new Sent(request, readBody(request)));
        Answer answer = answers.isEmpty() ? fallback : answers.poll();
        if (answer == null) throw new AssertionError("No answer queued for " + request.uri());
        return answer;
    }

    @Override
    public <T> CompletableFuture<HttpResponse<T>> sendAsync(HttpRequest request, HttpResponse.BodyHandler<T> handler) {
        HttpResponse<String> response;
        try {
            response = next(request).answer(request);
        } catch (IOException e) {
            return CompletableFuture.failedFuture(e);
        }
        if (response == null) return new CompletableFuture<>();
        HttpResponse.BodySubscriber<T> subscriber = handler.apply(new HttpResponse.ResponseInfo() {
            @Override
            public int statusCode() {
                return response.statusCode();
            }

            @Override
            public HttpHeaders headers() {
                return response.headers();
            }

            @Override
            public Version version() {
                return Version.HTTP_1_1;
            }
        });
        byte[] bytes = response.body().getBytes(StandardCharsets.UTF_8);
        subscriber.onSubscribe(new Flow.Subscription() {
            @Override
            public void request(long n) {}

            @Override
            public void cancel() {}
        });
        subscriber.onNext(List.of(ByteBuffer.wrap(bytes)));
        subscriber.onComplete();
        return subscriber.getBody().toCompletableFuture().thenApply(body -> new TypedResponse<>(response, body));
    }

    record TypedResponse<T>(HttpResponse<String> response, T body) implements HttpResponse<T> {
        @Override
        public int statusCode() {
            return response.statusCode();
        }

        @Override
        public HttpRequest request() {
            return response.request();
        }

        @Override
        public Optional<HttpResponse<T>> previousResponse() {
            return Optional.empty();
        }

        @Override
        public HttpHeaders headers() {
            return response.headers();
        }

        @Override
        public Optional<SSLSession> sslSession() {
            return Optional.empty();
        }

        @Override
        public URI uri() {
            return response.request().uri();
        }

        @Override
        public Version version() {
            return Version.HTTP_1_1;
        }
    }

    private static String readBody(HttpRequest request) {
        if (request.bodyPublisher().isEmpty()) return null;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        CompletableFuture<Void> done = new CompletableFuture<>();
        request.bodyPublisher().get().subscribe(new Flow.Subscriber<ByteBuffer>() {
            @Override
            public void onSubscribe(Flow.Subscription subscription) {
                subscription.request(Long.MAX_VALUE);
            }

            @Override
            public void onNext(ByteBuffer item) {
                byte[] bytes = new byte[item.remaining()];
                item.get(bytes);
                out.writeBytes(bytes);
            }

            @Override
            public void onError(Throwable throwable) {
                done.completeExceptionally(throwable);
            }

            @Override
            public void onComplete() {
                done.complete(null);
            }
        });
        done.join();
        return out.size() == 0 ? null : out.toString(StandardCharsets.UTF_8);
    }

    @Override
    public <T> CompletableFuture<HttpResponse<T>> sendAsync(
            HttpRequest request, HttpResponse.BodyHandler<T> handler, HttpResponse.PushPromiseHandler<T> push) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Optional<CookieHandler> cookieHandler() {
        return Optional.empty();
    }

    @Override
    public Optional<Duration> connectTimeout() {
        return Optional.empty();
    }

    @Override
    public Redirect followRedirects() {
        return Redirect.NEVER;
    }

    @Override
    public Optional<ProxySelector> proxy() {
        return Optional.empty();
    }

    @Override
    public SSLContext sslContext() {
        return null;
    }

    @Override
    public SSLParameters sslParameters() {
        return null;
    }

    @Override
    public Optional<Authenticator> authenticator() {
        return Optional.empty();
    }

    @Override
    public Version version() {
        return Version.HTTP_1_1;
    }

    @Override
    public Optional<Executor> executor() {
        return Optional.empty();
    }

    record FakeResponse(HttpRequest request, int statusCode, String body, HttpHeaders headers)
            implements HttpResponse<String> {
        @Override
        public Optional<HttpResponse<String>> previousResponse() {
            return Optional.empty();
        }

        @Override
        public Optional<SSLSession> sslSession() {
            return Optional.empty();
        }

        @Override
        public URI uri() {
            return request.uri();
        }

        @Override
        public Version version() {
            return Version.HTTP_1_1;
        }
    }
}
