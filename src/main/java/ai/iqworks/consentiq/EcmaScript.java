package ai.iqworks.consentiq;

import java.util.Locale;

/** ECMAScript's string rules, so every ConsentIQ SDK trims and lowercases exactly what the server's JavaScript does. */
final class EcmaScript {
    /** WhiteSpace and LineTerminator as ECMAScript defines them: BOM and NBSP included, NEL (U+0085) not. */
    static final String WHITESPACE =
            "\\t\\n\\x0B\\f\\r \\u00A0\\u1680\\u2000-\\u200A\\u2028\\u2029\\u202F\\u205F\\u3000\\uFEFF";

    /** Word_Break MidLetter, MidNumLet and Single_Quote, all in the BMP. */
    private static final String MID_LETTER_OR_QUOTE =
            "'.:\u00B7\u0387\u055F\u05F4\u2018\u2019\u2024\u2027\uFE13\uFE52\uFE55\uFF07\uFF0E\uFF1A";

    private static final int CAPITAL_SIGMA = 0x03A3;
    private static final char SMALL_SIGMA = '\u03C3';
    private static final char FINAL_SIGMA = '\u03C2';

    private EcmaScript() {}

    /** One character of {@link #WHITESPACE}. Every one of them is in the BMP, so a char is enough. */
    static boolean isWhitespace(char c) {
        return switch (c) {
            case '\t',
                    '\n',
                    '\u000B',
                    '\f',
                    '\r',
                    ' ',
                    '\u00A0',
                    '\u1680',
                    '\u2028',
                    '\u2029',
                    '\u202F',
                    '\u205F',
                    '\u3000',
                    '\uFEFF' -> true;
            default -> c >= '\u2000' && c <= '\u200A';
        };
    }

    /**
     * {@code String.prototype.trim()}. It steps in from each end instead of removing {@code [space]+\z}, which takes
     * quadratic time on a long run of spaces in the middle of a string (100,000 tabs took more than a second). The
     * webhook signature header goes through this before it is verified.
     */
    static String trim(String value) {
        int start = 0;
        int end = value.length();
        while (start < end && isWhitespace(value.charAt(start))) start++;
        while (end > start && isWhitespace(value.charAt(end - 1))) end--;
        return value.substring(start, end);
    }

    /**
     * {@code String.prototype.toLowerCase()}. Capital sigma follows Unicode's Final_Sigma condition, which is what
     * JavaScript applies; the JDK's own rule looks at letters rather than cased and case-ignorable characters.
     */
    static String toLowerCase(String value) {
        if (value.indexOf(CAPITAL_SIGMA) < 0) return value.toLowerCase(Locale.ROOT);
        StringBuilder out = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); ) {
            int cp = value.codePointAt(i);
            if (cp == CAPITAL_SIGMA) {
                out.append(finalSigma(value, i) ? FINAL_SIGMA : SMALL_SIGMA);
            } else {
                out.append(new String(Character.toChars(cp)).toLowerCase(Locale.ROOT));
            }
            i += Character.charCount(cp);
        }
        return out.toString();
    }

    private static boolean finalSigma(String value, int at) {
        boolean casedBefore = false;
        for (int i = at; i > 0; ) {
            int cp = value.codePointBefore(i);
            i -= Character.charCount(cp);
            if (caseIgnorable(cp)) continue;
            casedBefore = cased(cp);
            break;
        }
        if (!casedBefore) return false;
        for (int i = at + 1; i < value.length(); ) {
            int cp = value.codePointAt(i);
            i += Character.charCount(cp);
            if (caseIgnorable(cp)) continue;
            return !cased(cp);
        }
        return true;
    }

    // Unicode's Cased: Lowercase, Uppercase (both including their Other_ forms, as the JDK's tests do) or Lt.
    private static boolean cased(int cp) {
        return Character.isLowerCase(cp) || Character.isUpperCase(cp) || Character.isTitleCase(cp);
    }

    // Unicode's Case_Ignorable: Mn, Me, Cf, Lm, Sk, or Word_Break MidLetter, MidNumLet or Single_Quote.
    private static boolean caseIgnorable(int cp) {
        switch (Character.getType(cp)) {
            case Character.NON_SPACING_MARK,
                    Character.ENCLOSING_MARK,
                    Character.FORMAT,
                    Character.MODIFIER_LETTER,
                    Character.MODIFIER_SYMBOL:
                return true;
            default:
                break;
        }
        return cp <= 0xFFFF && MID_LETTER_OR_QUOTE.indexOf(cp) >= 0;
    }
}
