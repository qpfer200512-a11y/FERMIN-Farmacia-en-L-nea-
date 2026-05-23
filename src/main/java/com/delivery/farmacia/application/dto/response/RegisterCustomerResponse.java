package com.delivery.farmacia.application.dto.response;

import java.util.UUID;

public class RegisterCustomerResponse {
    private boolean ok;
    private UUID userId;
    private UUID clienteId;

    private RegisterCustomerResponse() {}

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final RegisterCustomerResponse r = new RegisterCustomerResponse();

        public Builder ok(boolean value) {
            r.ok = value;
            return this;
        }

        public Builder userId(UUID value) {
            r.userId = value;
            return this;
        }

        public Builder clienteId(UUID value) {
            r.clienteId = value;
            return this;
        }

        public RegisterCustomerResponse build() {
            return r;
        }
    }

    public boolean isOk() {
        return ok;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getClienteId() {
        return clienteId;
    }
}

