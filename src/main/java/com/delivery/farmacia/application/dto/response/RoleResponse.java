package com.delivery.farmacia.application.dto.response;

import java.util.List;
import java.util.UUID;

public class RoleResponse {
    private UUID id;
    private String name;
    private List<String> permissions;

    private RoleResponse() {}

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final RoleResponse r = new RoleResponse();

        public Builder id(UUID value) {
            r.id = value;
            return this;
        }

        public Builder name(String value) {
            r.name = value;
            return this;
        }

        public Builder permissions(List<String> value) {
            r.permissions = value;
            return this;
        }

        public RoleResponse build() {
            return r;
        }
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<String> getPermissions() {
        return permissions;
    }
}

