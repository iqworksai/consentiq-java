// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.util.List;

/** Every operation of the ConsentIQ server API. */
public final class Operations {
    private Operations() {}

    /** Read a consent page */
    public static final Operation GET_CONSENT_POINT = new Operation(
            "getConsentPoint",
            "GET",
            "/api/public/consent-point/{token}",
            List.of("token"),
            List.of("lang", "ui"),
            false,
            null,
            null,
            "ConsentPoint",
            List.of(200),
            List.of("NOT_FOUND", "RATE_LIMITED", "SERVICE_UNAVAILABLE"));

    /** Check whether a person already consented */
    public static final Operation GET_CONSENT_STATUS = new Operation(
            "getConsentStatus",
            "POST",
            "/api/public/consent-status",
            List.of(),
            List.of(),
            false,
            null,
            "ConsentStatusRequest",
            "ConsentStatusResponse",
            List.of(200),
            List.of("CAPTCHA_REQUIRED", "INTERNAL_ERROR", "MISSING_REQUIRED_FIELD", "NOT_FOUND", "ORIGIN_NOT_ALLOWED", "RATE_LIMITED", "SERVICE_UNAVAILABLE"));

    /** Record a consent decision */
    public static final Operation RECORD_CONSENT = new Operation(
            "recordConsent",
            "POST",
            "/api/public/collect",
            List.of(),
            List.of(),
            true,
            "bearer",
            "CollectRequest",
            "CollectResponse",
            List.of(200),
            List.of("CAPTCHA_FAILED", "CAPTCHA_REQUIRED", "CONFLICT", "FORBIDDEN", "IDENTITY_NOT_VERIFIED", "INTERNAL_ERROR", "INVALID_INPUT", "MISSING_REQUIRED_FIELD", "NOT_FOUND", "ORIGIN_NOT_ALLOWED", "RATE_LIMITED", "SERVICE_UNAVAILABLE", "UNAUTHORIZED", "VALIDATION_ERROR"));

    /** Send an event from your own systems */
    public static final Operation SEND_INBOUND_EVENT = new Operation(
            "sendInboundEvent",
            "POST",
            "/api/public/webhooks/in/{endpointId}",
            List.of("endpointId"),
            List.of(),
            false,
            "signature",
            "InboundEvent",
            "InboundResponse",
            List.of(200, 202),
            List.of("CONFLICT", "INTERNAL_ERROR", "INVALID_INPUT", "MISSING_REQUIRED_FIELD", "NOT_FOUND", "PAYLOAD_TOO_LARGE", "RATE_LIMITED", "SERVICE_UNAVAILABLE", "UNAUTHORIZED", "VALIDATION_ERROR"));

    public static final List<Operation> ALL = List.of(GET_CONSENT_POINT, GET_CONSENT_STATUS, RECORD_CONSENT, SEND_INBOUND_EVENT);
}
