package com.delivery.farmacia.application.dto.response;

public class LoginResponse {
    private boolean mfaRequired;
    private String mfaToken;
    private String mfaCode;

    private LoginResponse() {}

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final LoginResponse r = new LoginResponse();

        public Builder mfaRequired(boolean value) {
            r.mfaRequired = value;
            return this;
        }

        public Builder mfaToken(String value) {
            r.mfaToken = value;
            return this;
        }

        public Builder mfaCode(String value) {
            r.mfaCode = value;
            return this;
        }

        public LoginResponse build() {
            return r;
        }
    }

    public boolean isMfaRequired() {
        return mfaRequired;
    }

    public String getMfaToken() {
        return mfaToken;
    }

    public String getMfaCode() {
        return mfaCode;
    }
}

