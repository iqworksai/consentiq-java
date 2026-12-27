package ai.iqworks.consentiq;

import ai.iqworks.consentiq.generated.ConflictCode;
import ai.iqworks.consentiq.generated.ErrorCode;
import ai.iqworks.consentiq.generated.Problem;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

/**
 * A request ConsentIQ refused, or one that got no usable answer after its retries.
 *
 * <p>When {@link #mayHaveSucceeded()} is true, the request may have been recorded even though no answer arrived.
 * For a consent save, repeat it with {@link #idempotencyKey()} and the same input: ConsentIQ then returns the first
 * record instead of creating a second one.
 */
public final class ConsentIQException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /** The request did not get an answer within the timeout. */
    public static final String TIMEOUT = "TIMEOUT";
    /** ConsentIQ could not be reached, or the connection dropped. */
    public static final String NETWORK_ERROR = "NETWORK_ERROR";
    /**
     * A success status came back without a JSON object, with a field of the wrong type, without a field it must
     * carry or with null in one that may not be null (at any depth), or over 10 MiB. It is never retried, and {@link #mayHaveSucceeded()} is true.
     */
    public static final String INVALID_RESPONSE = "INVALID_RESPONSE";
    /** The calling thread was interrupted, so the request was stopped; the thread's interrupt flag stays set. */
    public static final String CANCELED = "CANCELED";
    /** A refusal came back without an errorCode, for example from a proxy, or a redirect, which is never followed. */
    public static final String HTTP_ERROR = "HTTP_ERROR";

    private final int status;
    private final String errorCode;
    private final String code;
    private final String field;
    private final transient Map<String, Object> body;
    private final boolean mayHaveSucceeded;
    private final String idempotencyKey;

    ConsentIQException(
            String message,
            int status,
            String errorCode,
            String code,
            String field,
            Map<String, Object> body,
            boolean mayHaveSucceeded,
            String idempotencyKey,
            Throwable cause) {
        super(message, cause);
        this.status = status;
        this.errorCode = errorCode;
        this.code = code;
        this.field = field;
        this.body = body == null ? null : Collections.unmodifiableMap(body);
        this.mayHaveSucceeded = mayHaveSucceeded;
        this.idempotencyKey = idempotencyKey;
    }

    static ConsentIQException fromResponse(
            int status, Map<String, Object> body, boolean mayHaveSucceeded, String idempotencyKey) {
        Problem problem = Problem.fromMap(body);
        String message = null;
        String errorCode = null;
        String code = null;
        String field = null;
        if (problem != null) {
            message = problem.detail() != null ? problem.detail() : problem.error();
            errorCode = problem.errorCode();
            code = problem.code();
            field = problem.field();
        }
        return new ConsentIQException(
                message != null ? message : "ConsentIQ answered " + status,
                status,
                errorCode != null ? errorCode : HTTP_ERROR,
                code,
                field,
                body,
                mayHaveSucceeded,
                idempotencyKey,
                null);
    }

    /** The HTTP status, or 0 when no answer arrived. */
    public int status() {
        return status;
    }

    /**
     * A stable code to branch on: one of {@link ErrorCode}'s values from the API, or {@link #TIMEOUT},
     * {@link #NETWORK_ERROR}, {@link #INVALID_RESPONSE} or {@link #HTTP_ERROR} set by the SDK.
     */
    public String errorCode() {
        return errorCode;
    }

    /** {@link #errorCode()} as an {@link ErrorCode}, empty for a code the SDK sets or does not know. */
    public Optional<ErrorCode> apiErrorCode() {
        return ErrorCode.fromValue(errorCode);
    }

    /** A finer code some refusals carry, such as a {@link ConflictCode} value on a 409. */
    public String code() {
        return code;
    }

    /** {@link #code()} as a {@link ConflictCode}, empty when it is not one. */
    public Optional<ConflictCode> conflictCode() {
        return code == null ? Optional.empty() : ConflictCode.fromValue(code);
    }

    /** The request field at fault, when ConsentIQ named one. */
    public String field() {
        return field;
    }

    /** The decoded problem body, or null when the answer was not a JSON object. */
    public Map<String, Object> body() {
        return body;
    }

    /** True when this request, or an earlier attempt at it, may have been recorded before it failed. */
    public boolean mayHaveSucceeded() {
        return mayHaveSucceeded;
    }

    /**
     * The Idempotency-Key a consent save sent, or null for other requests. Repeat the save with this key and the
     * same input to avoid a second record.
     */
    public String idempotencyKey() {
        return idempotencyKey;
    }
}
