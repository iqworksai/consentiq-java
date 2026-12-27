package ai.iqworks.consentiq;

import ai.iqworks.consentiq.generated.ServerChannel;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** One consent decision to record with {@link Consents#record(RecordConsentInput)}. Build it with {@link #builder(String)}. */
public final class RecordConsentInput {
    private final String token;
    private final String email;
    private final String phone;
    private final String phoneCountry;
    private final Map<String, Boolean> items;
    private final boolean refusal;
    private final ServerChannel channel;
    private final String evidenceRef;
    private final String lang;
    private final String identityToken;
    private final String idempotencyKey;

    private RecordConsentInput(Builder b) {
        this.token = b.token;
        this.email = b.email;
        this.phone = b.phone;
        this.phoneCountry = b.phoneCountry;
        this.items = b.items == null ? null : Collections.unmodifiableMap(new LinkedHashMap<>(b.items));
        this.refusal = b.refusal;
        this.channel = b.channel;
        this.evidenceRef = b.evidenceRef;
        this.lang = b.lang;
        this.identityToken = b.identityToken;
        this.idempotencyKey = b.idempotencyKey;
    }

    /**
     * Starts an input for a consent page.
     *
     * @param token the consent point token of the consent page
     * @return a builder; set an email or a phone, and items or a refusal
     */
    public static Builder builder(String token) {
        return new Builder(token);
    }

    /** A copy of this input that sends the given idempotency key, for repeating a save that may have succeeded. */
    public RecordConsentInput withIdempotencyKey(String idempotencyKey) {
        return toBuilder().idempotencyKey(idempotencyKey).build();
    }

    /** A builder holding this input's values. */
    public Builder toBuilder() {
        Builder b = new Builder(token);
        b.email = email;
        b.phone = phone;
        b.phoneCountry = phoneCountry;
        b.items = items;
        b.refusal = refusal;
        b.channel = channel;
        b.evidenceRef = evidenceRef;
        b.lang = lang;
        b.identityToken = identityToken;
        b.idempotencyKey = idempotencyKey;
        return b;
    }

    /** The consent point token. */
    public String token() {
        return token;
    }

    /** The person's email, or null when a phone number is sent. */
    public String email() {
        return email;
    }

    /** The person's phone number, or null when an email is sent. */
    public String phone() {
        return phone;
    }

    /** Two-letter country code for a phone number sent without its country code, or null. */
    public String phoneCountry() {
        return phoneCountry;
    }

    /** Consent item ID to granted (true) or declined (false), or null for a refusal. */
    public Map<String, Boolean> items() {
        return items;
    }

    /** True for an all-declined decision. */
    public boolean refusal() {
        return refusal;
    }

    /** Where the person agreed, or null. */
    public ServerChannel channel() {
        return channel;
    }

    /** What proves the person agreed, or null. */
    public String evidenceRef() {
        return evidenceRef;
    }

    /** Language code the notice was shown in, or null. */
    public String lang() {
        return lang;
    }

    /** A v2 identity token to send, or null. */
    public String identityToken() {
        return identityToken;
    }

    /** The caller's idempotency key, or null to have one generated per call. */
    public String idempotencyKey() {
        return idempotencyKey;
    }

    /** Builds a {@link RecordConsentInput}. */
    public static final class Builder {
        private final String token;
        private String email;
        private String phone;
        private String phoneCountry;
        private Map<String, Boolean> items;
        private boolean refusal;
        private ServerChannel channel;
        private String evidenceRef;
        private String lang;
        private String identityToken;
        private String idempotencyKey;

        private Builder(String token) {
            this.token = token;
        }

        /** The person's email. Send an email or a phone number, whichever the consent page identifies people by. */
        public Builder email(String email) {
            this.email = email;
            return this;
        }

        /** The person's phone number, in E.164 form such as +919876543210 unless {@link #phoneCountry} is set. */
        public Builder phone(String phone) {
            this.phone = phone;
            return this;
        }

        /** Two-letter country code, for example IN, for a phone number sent without its country code. */
        public Builder phoneCountry(String phoneCountry) {
            this.phoneCountry = phoneCountry;
            return this;
        }

        /** Consent item ID to granted (true) or declined (false). Every required item must be true. */
        public Builder items(Map<String, Boolean> items) {
            this.items = items;
            return this;
        }

        /** Records an all-declined decision instead of items. */
        public Builder refusal() {
            this.refusal = true;
            return this;
        }

        /** Where the person agreed, shown on the record. */
        public Builder channel(ServerChannel channel) {
            this.channel = channel;
            return this;
        }

        /** A call ID, recording reference or conversation ID that proves the person agreed. */
        public Builder evidenceRef(String evidenceRef) {
            this.evidenceRef = evidenceRef;
            return this;
        }

        /** Language code the notice was shown in. */
        public Builder lang(String lang) {
            this.lang = lang;
            return this;
        }

        /** A v2 identity token, which records the consent as verified by your organization. */
        public Builder identityToken(String identityToken) {
            this.identityToken = identityToken;
            return this;
        }

        /**
         * Makes the save safe to repeat: the same key with the same request returns the first record for a day. One
         * is generated per call when omitted; pass your own, built from the order, call or message ID, to keep that
         * safety across restarts. 8 to 128 letters, digits, hyphens or underscores.
         */
        public Builder idempotencyKey(String idempotencyKey) {
            this.idempotencyKey = idempotencyKey;
            return this;
        }

        /**
         * @return the input
         * @throws IllegalArgumentException without a token, without exactly one of email and phone, or without
         *     exactly one of items and a refusal
         */
        public RecordConsentInput build() {
            if (token == null || token.isEmpty()) throw new IllegalArgumentException("token is required");
            if ((email == null) == (phone == null)) {
                throw new IllegalArgumentException("Set exactly one of email and phone");
            }
            if ((items == null) == !refusal) {
                throw new IllegalArgumentException("Set exactly one of items and refusal");
            }
            return new RecordConsentInput(this);
        }
    }
}
