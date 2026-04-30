package com.delivery.farmacia.application.port.in;

import com.delivery.farmacia.application.dto.command.CreateRoleCommand;
import com.delivery.farmacia.application.dto.command.UpdateRoleCommand;
import com.delivery.farmacia.application.dto.response.RoleResponse;

import java.util.List;
import java.util.UUID;

public interface AdminRoleUseCase {
    List<RoleResponse> listRoles();

    RoleResponse createRole(CreateRoleCommand command);

    RoleResponse updateRole(UUID id, UpdateRoleCommand command);

    void deleteRole(UUID id);
}

