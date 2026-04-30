package com.delivery.farmacia.infrastructure.adapter.in.web;

import com.delivery.farmacia.application.dto.command.CreateRoleCommand;
import com.delivery.farmacia.application.dto.command.UpdateRoleCommand;
import com.delivery.farmacia.application.dto.response.RoleResponse;
import com.delivery.farmacia.application.port.in.AdminRoleUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/roles")
@Tag(name = "Admin Roles", description = "RBAC - CRUD de roles")
@PreAuthorize("hasRole('ADMIN') and hasAuthority('PERM_ROLES_CRUD')")
public class AdminRoleController {

    private final AdminRoleUseCase adminRoleUseCase;

    public AdminRoleController(AdminRoleUseCase adminRoleUseCase) {
        this.adminRoleUseCase = adminRoleUseCase;
    }

    @GetMapping
    @Operation(summary = "Listar roles")
    public ResponseEntity<List<RoleResponse>> list() {
        return ResponseEntity.ok(adminRoleUseCase.listRoles());
    }

    @PostMapping
    @Operation(summary = "Crear rol")
    public ResponseEntity<RoleResponse> create(@Valid @RequestBody CreateRoleCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminRoleUseCase.createRole(command));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar rol")
    public ResponseEntity<RoleResponse> update(@PathVariable UUID id, @RequestBody UpdateRoleCommand command) {
        return ResponseEntity.ok(adminRoleUseCase.updateRole(id, command));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar rol")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        adminRoleUseCase.deleteRole(id);
        return ResponseEntity.noContent().build();
    }
}

