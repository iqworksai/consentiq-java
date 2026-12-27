package ai.iqworks.consentiq;

/**
 * A check of whether a person already consented, for {@link Consents#status(ConsentStatusInput)}.
 *
 * @param token the consent point token of the consent page
 * @param identifier the person's email or phone number (E.164)
 * @param identityToken sent as is; when null, the client signs one with its identity secret
 * @param redirect a URL to have signed and returned as redirectUrl when the person may skip; its origin must be one of
 *     the consent page's redirects. When null, no redirectUrl comes back.
 */
public record ConsentStatusInput(String token, String identifier, String identityToken, String redirect) {
    /** A check the client signs an identity token for. */
    public static ConsentStatusInput of(String token, String identifier) {
        return new ConsentStatusInput(token, identifier, null, null);
    }

    /** A copy that sends the given identity token as is. */
    public ConsentStatusInput withIdentityToken(String identityToken) {
        return new ConsentStatusInput(token, identifier, identityToken, redirect);
    }

    /** Leaves out the identifier and identity token, which are personal data. */
    @Override
    public String toString() {
        return "ConsentStatusInput{token=" + token + ", identifier=[redacted], identityToken="
                + (identityToken == null ? "null" : "[redacted]") + ", redirect=" + redirect + "}";
    }

    /** A copy that asks for the given URL back, signed, when the person may skip. */
    public ConsentStatusInput withRedirect(String redirect) {
        return new ConsentStatusInput(token, identifier, identityToken, redirect);
    }
}
