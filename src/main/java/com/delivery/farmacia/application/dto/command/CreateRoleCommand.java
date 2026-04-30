package com.delivery.farmacia.application.dto.command;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public class CreateRoleCommand {

    @NotBlank(message = "El nombre del rol es obligatorio")
    private String name;

    private List<String> permissions;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getPermissions() {
        return permissions;
    }

    public void setPermissions(List<String> permissions) {
        this.permissions = permissions;
    }
}

