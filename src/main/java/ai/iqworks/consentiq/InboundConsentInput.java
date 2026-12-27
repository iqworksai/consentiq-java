package ai.iqworks.consentiq;

import ai.iqworks.consentiq.generated.IdentifierType;
import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A consent given or withdrawn in one of your own systems.
 *
 * @param identifierType whether the person is identified by email or phone
 * @param identifier the email or E.164 phone number
 * @param decisions consent item ID to true (granted) or false (withdrawn), 1 to 200 items
 * @param eventId your own ID for this event, so a resend is ignored; generated when null
 * @param occurredAt when it happened in your system; now when null
 */
public record InboundConsentInput(
        IdentifierType identifierType,
        String identifier,
        Map<String, Boolean> decisions,
        String eventId,
        Instant occurredAt) {
    /** Validates and copies the decisions. */
    public InboundConsentInput {
        if (identifierType == null) throw new IllegalArgumentException("identifierType is required");
        if (identifier == null || identifier.isEmpty()) throw new IllegalArgumentException("identifier is required");
        if (decisions == null || decisions.isEmpty()) throw new IllegalArgumentException("decisions is required");
        decisions = Collections.unmodifiableMap(new LinkedHashMap<>(decisions));
    }

    /** A person identified by email, with a generated event ID, happening now. */
    public static InboundConsentInput email(String email, Map<String, Boolean> decisions) {
        return new InboundConsentInput(IdentifierType.EMAIL, email, decisions, null, null);
    }

    /** A person identified by E.164 phone number, with a generated event ID, happening now. */
    public static InboundConsentInput phone(String phone, Map<String, Boolean> decisions) {
        return new InboundConsentInput(IdentifierType.PHONE, phone, decisions, null, null);
    }

    /** A copy with your own event ID; a resend with the same ID is ignored. */
    public InboundConsentInput withEventId(String eventId) {
        return new InboundConsentInput(identifierType, identifier, decisions, eventId, occurredAt);
    }

    /** Leaves out the identifier, which is personal data. */
    @Override
    public String toString() {
        return "InboundConsentInput{identifierType=" + identifierType + ", identifier=[redacted], decisions="
                + decisions + ", eventId=" + eventId + ", occurredAt=" + occurredAt + "}";
    }

    /** A copy with the time it happened in your system. */
    public InboundConsentInput withOccurredAt(Instant occurredAt) {
        return new InboundConsentInput(identifierType, identifier, decisions, eventId, occurredAt);
    }
}
