// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.Optional;

/** The state of one purpose, category or channel decision: granted, denied, or withdrawn after it was granted. */
public enum WebhookDecisionStatus {
    DENIED("denied"),
    GRANTED("granted"),
    WITHDRAWN("withdrawn");

    private final String value;

    WebhookDecisionStatus(String value) {
        this.value = value;
    }

    /** The value as the API sends it. */
    public String value() {
        return value;
    }

    /** Empty for a value this version of the SDK does not know. */
    public static Optional<WebhookDecisionStatus> fromValue(String value) {
        for (WebhookDecisionStatus item : values()) {
            if (item.value.equals(value)) return Optional.of(item);
        }
        return Optional.empty();
    }
}
