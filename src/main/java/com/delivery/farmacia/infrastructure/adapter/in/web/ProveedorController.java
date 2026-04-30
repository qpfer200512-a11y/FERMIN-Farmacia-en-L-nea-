package com.delivery.farmacia.infrastructure.adapter.in.web;

import com.delivery.farmacia.application.dto.command.RegistrarProveedorCommand;
import com.delivery.farmacia.application.dto.response.ProveedorResponse;
import com.delivery.farmacia.application.port.in.BuscarProveedorUseCase;
import com.delivery.farmacia.application.port.in.RegistrarProveedorUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/proveedores")
@Tag(name = "Proveedores", description = "Gestión de proveedores farmacéuticos")
@CrossOrigin(origins = "*")
public class ProveedorController {

    private final RegistrarProveedorUseCase registrarProveedorUseCase;
    private final BuscarProveedorUseCase buscarProveedorUseCase;

    public ProveedorController(RegistrarProveedorUseCase registrarProveedorUseCase,
                                BuscarProveedorUseCase buscarProveedorUseCase) {
        this.registrarProveedorUseCase = registrarProveedorUseCase;
        this.buscarProveedorUseCase    = buscarProveedorUseCase;
    }

    @PostMapping
    @Operation(summary = "Registrar proveedor")
    public ResponseEntity<ProveedorResponse> registrar(
            @Valid @RequestBody RegistrarProveedorCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(registrarProveedorUseCase.registrar(command));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar proveedor por ID")
    public ResponseEntity<ProveedorResponse> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(buscarProveedorUseCase.buscarPorId(id));
    }

    @GetMapping("/ruc/{ruc}")
    @Operation(summary = "Buscar proveedor por RUC")
    public ResponseEntity<ProveedorResponse> buscarPorRuc(@PathVariable String ruc) {
        return ResponseEntity.ok(buscarProveedorUseCase.buscarPorRuc(ruc));
    }

    @GetMapping
    @Operation(summary = "Listar todos los proveedores")
    public ResponseEntity<List<ProveedorResponse>> listarTodos() {
        return ResponseEntity.ok(buscarProveedorUseCase.listarTodos());
    }

    @GetMapping("/activos")
    @Operation(summary = "Listar proveedores activos")
    public ResponseEntity<List<ProveedorResponse>> listarActivos() {
        return ResponseEntity.ok(buscarProveedorUseCase.listarActivos());
    }
}
