package com.delivery.farmacia.infrastructure.adapter.in.web;

import com.delivery.farmacia.application.dto.command.UpdateUserCommand;
import com.delivery.farmacia.application.dto.response.UserAdminResponse;
import com.delivery.farmacia.application.port.in.AdminUserUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/assignments")
@Tag(name = "Admin Assignments", description = "RBAC - Asignación roles-usuarios")
@PreAuthorize("hasRole('ADMIN') and hasAuthority('PERM_ASSIGN_ROLES')")
public class AdminAssignmentController {

    private final AdminUserUseCase adminUserUseCase;

    public AdminAssignmentController(AdminUserUseCase adminUserUseCase) {
        this.adminUserUseCase = adminUserUseCase;
    }

    public static class AssignRolesRequest {
        @NotEmpty(message = "roleIds no puede estar vacío")
        private List<String> roleIds;

        public List<String> getRoleIds() {
            return roleIds;
        }

        public void setRoleIds(List<String> roleIds) {
            this.roleIds = roleIds;
        }
    }

    @PostMapping("/users/{id}/roles")
    @Operation(summary = "Asignar roles a usuario", description = "Reemplaza los roles del usuario por la lista enviada")
    public ResponseEntity<UserAdminResponse> setRoles(@PathVariable UUID id, @Valid @RequestBody AssignRolesRequest request) {
        UpdateUserCommand cmd = new UpdateUserCommand();
        cmd.setRoleIds(request.getRoleIds());
        return ResponseEntity.ok(adminUserUseCase.updateUser(id, cmd));
    }
}
