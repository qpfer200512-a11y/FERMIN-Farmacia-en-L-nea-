package com.delivery.farmacia.application.dto.response;

public class TokenResponse {
    private String tokenType;
    private String accessToken;

    private TokenResponse() {}

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final TokenResponse r = new TokenResponse();

        public Builder tokenType(String value) {
            r.tokenType = value;
            return this;
        }

        public Builder accessToken(String value) {
            r.accessToken = value;
            return this;
        }

        public TokenResponse build() {
            return r;
        }
    }

    public String getTokenType() {
        return tokenType;
    }

    public String getAccessToken() {
        return accessToken;
    }
}

