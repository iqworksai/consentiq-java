package ai.iqworks.consentiq;

/**
 * The answer to {@link Consents#status(ConsentStatusInput)}.
 *
 * @param skip true when the person already holds a current consent with every required item granted
 * @param consentId the current consent's ID; only when skip is true
 * @param redirectUrl the signed redirect; only when skip is true and a redirect was asked for
 */
public record ConsentStatusResult(boolean skip, String consentId, String redirectUrl) {}
