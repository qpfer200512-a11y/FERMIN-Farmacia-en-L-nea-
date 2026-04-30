package com.delivery.farmacia.application.dto.response;

import java.util.List;
import java.util.UUID;

public class MeResponse {
    private UUID id;
    private String email;
    private List<String> roles;
    private List<String> permissions;

    private MeResponse() {}

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final MeResponse r = new MeResponse();

        public Builder id(UUID value) {
            r.id = value;
            return this;
        }

        public Builder email(String value) {
            r.email = value;
            return this;
        }

        public Builder roles(List<String> value) {
            r.roles = value;
            return this;
        }

        public Builder permissions(List<String> value) {
            r.permissions = value;
            return this;
        }

        public MeResponse build() {
            return r;
        }
    }

    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public List<String> getRoles() {
        return roles;
    }

    public List<String> getPermissions() {
        return permissions;
    }
}

