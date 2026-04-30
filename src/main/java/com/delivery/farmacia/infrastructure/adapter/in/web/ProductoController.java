package com.delivery.farmacia.infrastructure.adapter.in.web;

import com.delivery.farmacia.application.dto.command.RegistrarProductoCommand;
import com.delivery.farmacia.application.dto.response.ProductoResponse;
import com.delivery.farmacia.application.port.in.BuscarProductoUseCase;
import com.delivery.farmacia.application.port.in.RegistrarProductoUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/productos")
@Tag(name = "Productos", description = "Gestión del catálogo de productos farmacéuticos")
@CrossOrigin(origins = "*")
public class ProductoController {

    private final RegistrarProductoUseCase registrarProductoUseCase;
    private final BuscarProductoUseCase buscarProductoUseCase;

    public ProductoController(RegistrarProductoUseCase registrarProductoUseCase,
                               BuscarProductoUseCase buscarProductoUseCase) {
        this.registrarProductoUseCase = registrarProductoUseCase;
        this.buscarProductoUseCase    = buscarProductoUseCase;
    }

    @PostMapping
    @Operation(summary = "Registrar producto", description = "Registra un nuevo producto farmacéutico")
    public ResponseEntity<ProductoResponse> registrar(
            @Valid @RequestBody RegistrarProductoCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(registrarProductoUseCase.registrar(command));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar por ID", description = "Obtiene un producto por su ID")
    public ResponseEntity<ProductoResponse> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(buscarProductoUseCase.buscarPorId(id));
    }

    @GetMapping("/codigo/{codigoBarras}")
    @Operation(summary = "Buscar por código de barras")
    public ResponseEntity<ProductoResponse> buscarPorCodigo(
            @PathVariable String codigoBarras) {
        return ResponseEntity.ok(buscarProductoUseCase.buscarPorCodigoBarras(codigoBarras));
    }

    @GetMapping
    @Operation(summary = "Listar todos los productos")
    public ResponseEntity<List<ProductoResponse>> listarTodos() {
        return ResponseEntity.ok(buscarProductoUseCase.listarTodos());
    }

    @GetMapping("/activos")
    @Operation(summary = "Listar productos activos")
    public ResponseEntity<List<ProductoResponse>> listarActivos() {
        return ResponseEntity.ok(buscarProductoUseCase.listarActivos());
    }

    @GetMapping("/stock-bajo")
    @Operation(summary = "Listar productos con stock bajo")
    public ResponseEntity<List<ProductoResponse>> listarConStockBajo() {
        return ResponseEntity.ok(buscarProductoUseCase.listarConStockBajo());
    }

    @GetMapping("/proximos-vencer")
    @Operation(summary = "Listar productos próximos a vencer")
    public ResponseEntity<List<ProductoResponse>> listarProximosAVencer(
            @RequestParam(defaultValue = "30") int dias) {
        return ResponseEntity.ok(buscarProductoUseCase.listarProximosAVencer(dias));
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar productos por nombre")
    public ResponseEntity<List<ProductoResponse>> buscarPorNombre(
            @RequestParam String nombre) {
        return ResponseEntity.ok(buscarProductoUseCase.buscarPorNombre(nombre));
    }
}
