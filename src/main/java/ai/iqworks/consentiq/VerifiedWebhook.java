package ai.iqworks.consentiq;

import ai.iqworks.consentiq.generated.ConsentWebhookEvent;
import ai.iqworks.consentiq.generated.DsrWebhookEvent;
import ai.iqworks.consentiq.generated.Protocol;
import ai.iqworks.consentiq.generated.WebhookEvent;
import ai.iqworks.consentiq.generated.WebhookTestEvent;
import java.util.Map;

/**
 * A webhook that passed {@link Webhooks#verifyWebhook}. {@link #event()} is the envelope every event shares; read a
 * {@code consent.*} event with {@link #consentEvent()}, a {@code dsr.*} event with {@link #dsrEvent()} and the test
 * event with {@link #testEvent()}.
 */
public final class VerifiedWebhook {
    private final WebhookEvent event;
    private final ConsentWebhookEvent consentEvent;
    private final DsrWebhookEvent dsrEvent;
    private final WebhookTestEvent testEvent;

    VerifiedWebhook(Map<String, Object> payload) {
        this.event = WebhookEvent.fromMap(payload);
        String type = event.type();
        this.consentEvent = type.startsWith("consent.") ? ConsentWebhookEvent.fromMap(payload) : null;
        this.dsrEvent = type.startsWith("dsr.") ? DsrWebhookEvent.fromMap(payload) : null;
        this.testEvent = Protocol.WEBHOOK_TEST_EVENT_TYPE.equals(type) ? WebhookTestEvent.fromMap(payload) : null;
    }

    /** The envelope: type, ID, times, delivery and the data as a map, with unknown fields kept. */
    public WebhookEvent event() {
        return event;
    }

    /** The event type, such as {@code consent.created} or {@code dsr.status_changed}. */
    public String type() {
        return event.type();
    }

    /** The event's ID, the same on every delivery of it. */
    public String id() {
        return event.id();
    }

    /** True for a {@code consent.*} event. */
    public boolean isConsentEvent() {
        return consentEvent != null;
    }

    /** True for a {@code dsr.*} event. */
    public boolean isDsrEvent() {
        return dsrEvent != null;
    }

    /** True for the test event sent from the webhook's settings. */
    public boolean isTestEvent() {
        return testEvent != null;
    }

    /** The event as a consent webhook, or null when it is not a {@code consent.*} event. */
    public ConsentWebhookEvent consentEvent() {
        return consentEvent;
    }

    /** The event as a rights-request webhook, or null when it is not a {@code dsr.*} event. */
    public DsrWebhookEvent dsrEvent() {
        return dsrEvent;
    }

    /** The event as the test webhook, or null when it is not the test event. */
    public WebhookTestEvent testEvent() {
        return testEvent;
    }

    @Override
    public String toString() {
        return "VerifiedWebhook{type=" + type() + ", id=" + id() + "}";
    }
}
