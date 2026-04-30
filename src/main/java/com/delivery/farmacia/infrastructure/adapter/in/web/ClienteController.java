package com.delivery.farmacia.infrastructure.adapter.in.web;

import com.delivery.farmacia.application.dto.command.ActualizarClienteCommand;
import com.delivery.farmacia.application.dto.command.RegistrarClienteCommand;
import com.delivery.farmacia.application.dto.response.ClienteResponse;
import com.delivery.farmacia.application.port.in.ActualizarClienteUseCase;
import com.delivery.farmacia.application.port.in.BuscarClienteUseCase;
import com.delivery.farmacia.application.port.in.EliminarClienteUseCase;
import com.delivery.farmacia.application.port.in.RegistrarClienteUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/clientes")
@Tag(name = "Clientes", description = "Gestión de clientes del sistema de delivery")
@CrossOrigin(origins = "*")
public class ClienteController {

    private final RegistrarClienteUseCase registrarClienteUseCase;
    private final BuscarClienteUseCase buscarClienteUseCase;
    private final ActualizarClienteUseCase actualizarClienteUseCase;
    private final EliminarClienteUseCase eliminarClienteUseCase;

    public ClienteController(RegistrarClienteUseCase registrarClienteUseCase,
                              BuscarClienteUseCase buscarClienteUseCase,
                              ActualizarClienteUseCase actualizarClienteUseCase,
                              EliminarClienteUseCase eliminarClienteUseCase) {
        this.registrarClienteUseCase = registrarClienteUseCase;
        this.buscarClienteUseCase    = buscarClienteUseCase;
        this.actualizarClienteUseCase = actualizarClienteUseCase;
        this.eliminarClienteUseCase = eliminarClienteUseCase;
    }

    @PostMapping
    @Operation(summary = "Registrar cliente", description = "Registra un nuevo cliente en el sistema")
    public ResponseEntity<ClienteResponse> registrar(
            @Valid @RequestBody RegistrarClienteCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(registrarClienteUseCase.registrar(command));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar cliente por ID")
    public ResponseEntity<ClienteResponse> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(buscarClienteUseCase.buscarPorId(id));
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Buscar cliente por email")
    public ResponseEntity<ClienteResponse> buscarPorEmail(@PathVariable String email) {
        return ResponseEntity.ok(buscarClienteUseCase.buscarPorEmail(email));
    }

    @GetMapping
    @Operation(summary = "Listar todos los clientes")
    public ResponseEntity<List<ClienteResponse>> listarTodos() {
        return ResponseEntity.ok(buscarClienteUseCase.listarTodos());
    }

    @GetMapping("/activos")
    @Operation(summary = "Listar clientes activos")
    public ResponseEntity<List<ClienteResponse>> listarActivos() {
        return ResponseEntity.ok(buscarClienteUseCase.listarActivos());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar cliente", description = "Actualiza datos del cliente (soft fields) por ID")
    public ResponseEntity<ClienteResponse> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody ActualizarClienteCommand command
    ) {
        return ResponseEntity.ok(actualizarClienteUseCase.actualizar(id, command));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar cliente", description = "Desactiva (soft delete) el cliente por ID")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        eliminarClienteUseCase.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
