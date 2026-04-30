package com.delivery.farmacia.infrastructure.adapter.in.web;

import com.delivery.farmacia.application.dto.command.CreateUserCommand;
import com.delivery.farmacia.application.dto.command.UpdateUserCommand;
import com.delivery.farmacia.application.dto.response.UserAdminResponse;
import com.delivery.farmacia.application.port.in.AdminUserUseCase;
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
@RequestMapping("/api/v1/admin/users")
@Tag(name = "Admin Users", description = "RBAC - CRUD de usuarios y asignación de roles")
@PreAuthorize("hasRole('ADMIN') and hasAuthority('PERM_USERS_CRUD')")
public class AdminUserController {

    private final AdminUserUseCase adminUserUseCase;

    public AdminUserController(AdminUserUseCase adminUserUseCase) {
        this.adminUserUseCase = adminUserUseCase;
    }

    @GetMapping
    @Operation(summary = "Listar usuarios")
    public ResponseEntity<List<UserAdminResponse>> list() {
        return ResponseEntity.ok(adminUserUseCase.listUsers());
    }

    @PostMapping
    @Operation(summary = "Crear usuario")
    public ResponseEntity<UserAdminResponse> create(@Valid @RequestBody CreateUserCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminUserUseCase.createUser(command));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar usuario (incluye roles)")
    public ResponseEntity<UserAdminResponse> update(@PathVariable UUID id, @RequestBody UpdateUserCommand command) {
        return ResponseEntity.ok(adminUserUseCase.updateUser(id, command));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar usuario")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        adminUserUseCase.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}

