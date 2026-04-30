package com.delivery.farmacia.application.dto.response;

import java.util.List;
import java.util.UUID;

public class UserAdminResponse {
    private UUID id;
    private String email;
    private boolean enabled;
    private List<String> roles;

    private UserAdminResponse() {}

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final UserAdminResponse r = new UserAdminResponse();

        public Builder id(UUID value) {
            r.id = value;
            return this;
        }

        public Builder email(String value) {
            r.email = value;
            return this;
        }

        public Builder enabled(boolean value) {
            r.enabled = value;
            return this;
        }

        public Builder roles(List<String> value) {
            r.roles = value;
            return this;
        }

        public UserAdminResponse build() {
            return r;
        }
    }

    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public List<String> getRoles() {
        return roles;
    }
}

