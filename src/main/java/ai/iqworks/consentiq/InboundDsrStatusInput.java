package ai.iqworks.consentiq;

import ai.iqworks.consentiq.generated.InboundDsrStatus;
import java.time.Instant;

/**
 * A rights request your own team fulfilled or rejected.
 *
 * @param requestId the ID ConsentIQ shows for the request, such as DSR-0042
 * @param status the new status
 * @param eventId your own ID for this event, so a resend is ignored; generated when null
 * @param occurredAt when it happened in your system; now when null
 */
public record InboundDsrStatusInput(String requestId, InboundDsrStatus status, String eventId, Instant occurredAt) {
    /** Validates the request ID and status. */
    public InboundDsrStatusInput {
        if (requestId == null || requestId.isEmpty()) throw new IllegalArgumentException("requestId is required");
        if (status == null) throw new IllegalArgumentException("status is required");
    }

    /** An update with a generated event ID, happening now. */
    public static InboundDsrStatusInput of(String requestId, InboundDsrStatus status) {
        return new InboundDsrStatusInput(requestId, status, null, null);
    }

    /** A copy with your own event ID; a resend with the same ID is ignored. */
    public InboundDsrStatusInput withEventId(String eventId) {
        return new InboundDsrStatusInput(requestId, status, eventId, occurredAt);
    }

    /** A copy with the time it happened in your system. */
    public InboundDsrStatusInput withOccurredAt(Instant occurredAt) {
        return new InboundDsrStatusInput(requestId, status, eventId, occurredAt);
    }
}
