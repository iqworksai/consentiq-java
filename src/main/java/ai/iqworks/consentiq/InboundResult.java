package ai.iqworks.consentiq;

/**
 * ConsentIQ's answer to an inbound event.
 *
 * @param eventId the event ID sent, yours or the generated one
 * @param id ConsentIQ's own ID for the event
 * @param status {@code accepted}, {@code applied} or {@code ignored}; see
 *     {@link ai.iqworks.consentiq.generated.InboundStatus}
 * @param duplicate true when ConsentIQ had already received this event ID
 */
public record InboundResult(String eventId, String id, String status, boolean duplicate) {}
