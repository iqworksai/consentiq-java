package ai.iqworks.consentiq;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import ai.iqworks.consentiq.generated.WebhookVerificationFailure;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class TrimTest {
    /** A long run of spaces between two other characters: the old regex trim took quadratic time on it. */
    private static final String SPACES = "a" + "\t".repeat(100_000) + "x";

    @Test
    void trimsWhatJavaScriptTrims() {
        String edges = "\t\n\u000B\f\r \u00A0\u1680\u2000\u2005\u200A\u2028\u2029\u202F\u205F\u3000\uFEFF";
        assertEquals("a \t b", EcmaScript.trim(edges + "a \t b" + edges));
    }

    @Test
    void keepsWhatJavaScriptKeeps() {
        assertEquals("\u0085a\u200B", EcmaScript.trim(" \u0085a\u200B "));
        assertEquals("", EcmaScript.trim(" \t\u3000"));
        assertEquals("", EcmaScript.trim(""));
    }

    @Test
    void trimsEachCharacterOfTheWhitespaceClassAndNoOther() {
        Pattern whitespace = Pattern.compile("[" + EcmaScript.WHITESPACE + "]");
        List<String> wrong = new ArrayList<>();
        for (char c = 0; c < Character.MAX_VALUE; c++) {
            boolean space = whitespace.matcher(String.valueOf(c)).matches();
            String trailing = "a" + c;
            String leading = c + "a";
            if (!EcmaScript.trim(trailing).equals(space ? "a" : trailing)
                    || !EcmaScript.trim(leading).equals(space ? "a" : leading)) {
                wrong.add(String.format("U+%04X", (int) c));
            }
        }
        assertEquals(List.of(), wrong);
    }

    @Test
    void aLongRunOfSpacesInAnIdentifierIsQuick() {
        assertTimeoutPreemptively(
                Duration.ofSeconds(1),
                () -> assertThrows(IllegalArgumentException.class, () -> Identity.normalizeIdentifier(SPACES)));
    }

    @Test
    void aLongRunOfSpacesInTheSignatureHeaderIsQuick() {
        WebhookVerificationException error = assertTimeoutPreemptively(
                Duration.ofSeconds(1),
                () -> assertThrows(
                        WebhookVerificationException.class,
                        () -> Webhooks.verifyWebhook("{}", "t=1800000000,v1=" + SPACES, "whsec")));
        assertEquals(WebhookVerificationFailure.MALFORMED_SIGNATURE, error.reason());
    }
}
