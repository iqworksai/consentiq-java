package ai.iqworks.consentiq;

import ai.iqworks.consentiq.generated.CapturedConsent;

/**
 * What {@link Consents#record(RecordConsentInput)} recorded.
 *
 * @param consentId the consent record's ID
 * @param proofHash the record's proof hash
 * @param replayed true when ConsentIQ answered from an earlier save with the same idempotency key
 * @param consent what was recorded; null in an answer replayed for an idempotency key
 */
public record RecordConsentResult(String consentId, String proofHash, boolean replayed, CapturedConsent consent) {}
