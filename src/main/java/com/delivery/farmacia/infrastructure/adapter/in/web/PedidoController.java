package com.delivery.farmacia.infrastructure.adapter.in.web;

import com.delivery.farmacia.application.dto.command.CrearPedidoCommand;
import com.delivery.farmacia.application.dto.response.PedidoResponse;
import com.delivery.farmacia.application.port.in.BuscarPedidoUseCase;
import com.delivery.farmacia.application.port.in.CrearPedidoUseCase;
import com.delivery.farmacia.application.port.in.GestionarPedidoUseCase;
import com.delivery.farmacia.domain.model.valueobjects.EstadoPedido;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/pedidos")
@Tag(name = "Pedidos", description = "Gestión de pedidos de delivery farmacéutico")
@CrossOrigin(origins = "*")
public class PedidoController {

    private final CrearPedidoUseCase crearPedidoUseCase;
    private final GestionarPedidoUseCase gestionarPedidoUseCase;
    private final BuscarPedidoUseCase buscarPedidoUseCase;

    public PedidoController(CrearPedidoUseCase crearPedidoUseCase,
                             GestionarPedidoUseCase gestionarPedidoUseCase,
                             BuscarPedidoUseCase buscarPedidoUseCase) {
        this.crearPedidoUseCase    = crearPedidoUseCase;
        this.gestionarPedidoUseCase = gestionarPedidoUseCase;
        this.buscarPedidoUseCase   = buscarPedidoUseCase;
    }

    @PostMapping
    @Operation(summary = "Crear pedido", description = "Crea un nuevo pedido de delivery")
    public ResponseEntity<PedidoResponse> crear(
            @Valid @RequestBody CrearPedidoCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(crearPedidoUseCase.crear(command));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener pedido por ID")
    public ResponseEntity<PedidoResponse> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(buscarPedidoUseCase.buscarPorId(id));
    }

    @GetMapping
    @Operation(summary = "Listar todos los pedidos")
    public ResponseEntity<List<PedidoResponse>> listarTodos() {
        return ResponseEntity.ok(buscarPedidoUseCase.listarTodos());
    }

    @GetMapping("/cliente/{clienteId}")
    @Operation(summary = "Listar pedidos por cliente")
    public ResponseEntity<List<PedidoResponse>> listarPorCliente(
            @PathVariable UUID clienteId) {
        return ResponseEntity.ok(buscarPedidoUseCase.listarPorCliente(clienteId));
    }

    @GetMapping("/estado/{estado}")
    @Operation(summary = "Listar pedidos por estado")
    public ResponseEntity<List<PedidoResponse>> listarPorEstado(
            @PathVariable EstadoPedido estado) {
        return ResponseEntity.ok(buscarPedidoUseCase.listarPorEstado(estado));
    }

    @PatchMapping("/{id}/confirmar")
    @Operation(summary = "Confirmar pedido")
    public ResponseEntity<PedidoResponse> confirmar(@PathVariable UUID id) {
        return ResponseEntity.ok(gestionarPedidoUseCase.confirmar(id));
    }

    @PatchMapping("/{id}/preparar")
    @Operation(summary = "Iniciar preparación del pedido")
    public ResponseEntity<PedidoResponse> iniciarPreparacion(@PathVariable UUID id) {
        return ResponseEntity.ok(gestionarPedidoUseCase.iniciarPreparacion(id));
    }

    @PatchMapping("/{id}/enviar")
    @Operation(summary = "Enviar pedido a delivery")
    public ResponseEntity<PedidoResponse> enviarADelivery(@PathVariable UUID id) {
        return ResponseEntity.ok(gestionarPedidoUseCase.enviarADelivery(id));
    }

    @PatchMapping("/{id}/entregar")
    @Operation(summary = "Marcar pedido como entregado")
    public ResponseEntity<PedidoResponse> marcarEntregado(@PathVariable UUID id) {
        return ResponseEntity.ok(gestionarPedidoUseCase.marcarEntregado(id));
    }

    @PatchMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar pedido")
    public ResponseEntity<PedidoResponse> cancelar(
            @PathVariable UUID id,
            @RequestBody Map<String, String> body) {
        String motivo = body.getOrDefault("motivo", "Cancelado por el cliente");
        return ResponseEntity.ok(gestionarPedidoUseCase.cancelar(id, motivo));
    }
}
