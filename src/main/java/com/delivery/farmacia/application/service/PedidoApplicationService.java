package com.delivery.farmacia.application.service;

import com.delivery.farmacia.application.dto.command.CrearPedidoCommand;
import com.delivery.farmacia.application.dto.response.PedidoResponse;
import com.delivery.farmacia.application.mapper.PedidoMapper;
import com.delivery.farmacia.application.port.in.BuscarPedidoUseCase;
import com.delivery.farmacia.application.port.in.CrearPedidoUseCase;
import com.delivery.farmacia.application.port.in.GestionarPedidoUseCase;
import com.delivery.farmacia.domain.exception.ClienteNotFoundException;
import com.delivery.farmacia.domain.exception.PedidoNotFoundException;
import com.delivery.farmacia.domain.model.Cliente;
import com.delivery.farmacia.domain.model.DetallePedido;
import com.delivery.farmacia.domain.model.Pedido;
import com.delivery.farmacia.domain.model.Producto;
import com.delivery.farmacia.domain.model.valueobjects.*;
import com.delivery.farmacia.domain.repository.ClienteRepository;
import com.delivery.farmacia.domain.repository.PedidoRepository;
import com.delivery.farmacia.domain.repository.ProductoRepository;
import com.delivery.farmacia.domain.service.PedidoDomainService;
import com.delivery.farmacia.shared.annotation.UseCase;
import com.delivery.farmacia.shared.exception.BusinessException;
import com.delivery.farmacia.shared.exception.ErrorCode;
import com.delivery.farmacia.infrastructure.messaging.publisher.PedidoEventPublisher;
import com.delivery.farmacia.infrastructure.messaging.model.PedidoCreadoEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@UseCase
@Transactional
public class PedidoApplicationService
        implements CrearPedidoUseCase, GestionarPedidoUseCase, BuscarPedidoUseCase {

    private static final Logger log = LoggerFactory.getLogger(PedidoApplicationService.class);

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final ProductoRepository productoRepository;
    private final PedidoDomainService pedidoDomainService;
    private final PedidoMapper pedidoMapper;
    private final PedidoEventPublisher messagePublisher;

    public PedidoApplicationService(PedidoRepository pedidoRepository,
                                     ClienteRepository clienteRepository,
                                     ProductoRepository productoRepository,
                                     PedidoDomainService pedidoDomainService,
                                     PedidoMapper pedidoMapper,
                                     PedidoEventPublisher messagePublisher) {
        this.pedidoRepository    = pedidoRepository;
        this.clienteRepository   = clienteRepository;
        this.productoRepository  = productoRepository;
        this.pedidoDomainService = pedidoDomainService;
        this.pedidoMapper        = pedidoMapper;
        this.messagePublisher    = messagePublisher;
    }

    // ── CrearPedidoUseCase ────────────────────────────────────────────────

    @Override
    public PedidoResponse crear(CrearPedidoCommand command) {
        log.info("Creando pedido para cliente: {}", command.getClienteId());

        // 1. Validar que el cliente existe y está activo
        Cliente cliente = clienteRepository.findById(ClienteId.of(command.getClienteId()))
                .orElseThrow(() -> new ClienteNotFoundException(command.getClienteId()));

        if (!cliente.isActivo()) {
            throw new BusinessException(ErrorCode.CLIENTE_NO_ENCONTRADO,
                    "El cliente no está activo");
        }

        // 2. Obtener los productos del pedido
        List<UUID> productoIds = command.getItems().stream()
                .map(CrearPedidoCommand.ItemPedidoCommand::getProductoId)
                .toList();

        List<Producto> productos = productoIds.stream()
                .map(id -> productoRepository.findById(ProductoId.of(id))
                        .orElseThrow(() -> new BusinessException(
                                ErrorCode.PRODUCTO_NO_ENCONTRADO,
                                "Producto no encontrado: " + id)))
                .toList();

        // 3. Construir detalles del pedido
        List<DetallePedido> detalles = command.getItems().stream()
                .map(item -> {
                    Producto producto = productos.stream()
                            .filter(p -> p.getId().value().equals(item.getProductoId()))
                            .findFirst()
                            .orElseThrow();
                    return DetallePedido.crear(
                            producto.getId(),
                            producto.getNombre(),
                            item.getCantidad(),
                            producto.getPrecio()
                    );
                })
                .toList();

        // 4. Validar disponibilidad (stock, vigencia, activo)
        pedidoDomainService.validarDisponibilidadProductos(productos, detalles);

        // 5. Calcular subtotal y validar monto mínimo
        Dinero subtotal = pedidoDomainService.calcularSubtotal(detalles);
        pedidoDomainService.validarMontoMinimo(subtotal);

        // 6. Calcular costo delivery
        Dinero costoDelivery = pedidoDomainService.calcularCostoDelivery(
                subtotal, command.isZonaLejana());

        // 7. Construir dirección de entrega
        Direccion direccionEntrega = Direccion.of(
                command.getCalleEntrega(),
                command.getNumeroEntrega(),
                command.getDistritoEntrega(),
                command.getCiudadEntrega(),
                command.getReferenciaEntrega()
        );

        // 8. Crear el pedido
        Pedido pedido = Pedido.crear(
                cliente.getId(),
                direccionEntrega,
                detalles,
                costoDelivery,
                command.getNotasAdicionales()
        );

        // 9. Guardar pedido
        Pedido guardado = pedidoRepository.save(pedido);
        log.info("Pedido creado con ID: {}", guardado.getId());

        // Publicar notificación a RabbitMQ → EmailService → Mailtrap
        try {
            PedidoCreadoEvent event = new PedidoCreadoEvent(
                    guardado.getId().value(),
                    cliente.getId().value(),
                    cliente.nombreCompleto(),
                    cliente.getEmail().value(),
                    guardado.getDireccionEntrega().direccionCompleta(),
                    guardado.getTotal().valor(),
                    guardado.getDetalles().size(),
                    guardado.getFechaCreacion(),
                    guardado.getFechaEntregaEstimada()
            );
            messagePublisher.publicarPedidoCreado(event);
        } catch (Exception e) {
            log.error("Error al publicar notificación del pedido: {}", e.getMessage());
        }

        return pedidoMapper.toResponse(guardado, cliente);
    }

    // ── GestionarPedidoUseCase ────────────────────────────────────────────

    @Override
    public PedidoResponse confirmar(UUID pedidoId) {
        log.info("Confirmando pedido: {}", pedidoId);
        Pedido pedido = obtenerPedido(pedidoId);

        // Descontar stock al confirmar
        List<Producto> productos = obtenerProductosDePedido(pedido);
        pedidoDomainService.procesarStockParaPedido(productos, pedido.getDetalles());
        productos.forEach(productoRepository::save);

        pedido.confirmar();
        Pedido guardado = pedidoRepository.save(pedido);

        Cliente cliente = clienteRepository.findById(guardado.getClienteId()).orElse(null);
        return pedidoMapper.toResponse(guardado, cliente);
    }

    @Override
    public PedidoResponse iniciarPreparacion(UUID pedidoId) {
        log.info("Iniciando preparación del pedido: {}", pedidoId);
        Pedido pedido = obtenerPedido(pedidoId);
        pedido.iniciarPreparacion();
        Pedido guardado = pedidoRepository.save(pedido);
        Cliente cliente = clienteRepository.findById(guardado.getClienteId()).orElse(null);
        return pedidoMapper.toResponse(guardado, cliente);
    }

    @Override
    public PedidoResponse enviarADelivery(UUID pedidoId) {
        log.info("Enviando a delivery el pedido: {}", pedidoId);
        Pedido pedido = obtenerPedido(pedidoId);
        pedido.enviarADelivery();
        Pedido guardado = pedidoRepository.save(pedido);
        Cliente cliente = clienteRepository.findById(guardado.getClienteId()).orElse(null);
        return pedidoMapper.toResponse(guardado, cliente);
    }

    @Override
    public PedidoResponse marcarEntregado(UUID pedidoId) {
        log.info("Marcando como entregado el pedido: {}", pedidoId);
        Pedido pedido = obtenerPedido(pedidoId);
        pedido.marcarEntregado();
        Pedido guardado = pedidoRepository.save(pedido);
        Cliente cliente = clienteRepository.findById(guardado.getClienteId()).orElse(null);
        return pedidoMapper.toResponse(guardado, cliente);
    }

    @Override
    public PedidoResponse cancelar(UUID pedidoId, String motivo) {
        log.info("Cancelando pedido: {} por: {}", pedidoId, motivo);
        Pedido pedido = obtenerPedido(pedidoId);

        // Restaurar stock si el pedido ya estaba confirmado
        if (pedido.getEstado() != EstadoPedido.PENDIENTE) {
            List<Producto> productos = obtenerProductosDePedido(pedido);
            pedidoDomainService.restaurarStockPorCancelacion(productos, pedido.getDetalles());
            productos.forEach(productoRepository::save);
        }

        pedido.cancelar(motivo);
        Pedido guardado = pedidoRepository.save(pedido);
        Cliente cliente = clienteRepository.findById(guardado.getClienteId()).orElse(null);
        return pedidoMapper.toResponse(guardado, cliente);
    }

    // ── BuscarPedidoUseCase ───────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public PedidoResponse buscarPorId(UUID id) {
        Pedido pedido = obtenerPedido(id);
        Cliente cliente = clienteRepository.findById(pedido.getClienteId()).orElse(null);
        return pedidoMapper.toResponse(pedido, cliente);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PedidoResponse> listarPorCliente(UUID clienteId) {
        Cliente cliente = clienteRepository.findById(ClienteId.of(clienteId))
                .orElseThrow(() -> new ClienteNotFoundException(clienteId));
        return pedidoRepository.findByClienteId(ClienteId.of(clienteId)).stream()
                .map(p -> pedidoMapper.toResponse(p, cliente))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PedidoResponse> listarPorEstado(EstadoPedido estado) {
        return pedidoRepository.findByEstado(estado).stream()
                .map(p -> {
                    Cliente cliente = clienteRepository.findById(p.getClienteId()).orElse(null);
                    return pedidoMapper.toResponse(p, cliente);
                })
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PedidoResponse> listarTodos() {
        return pedidoRepository.findAll().stream()
                .map(p -> {
                    Cliente cliente = clienteRepository.findById(p.getClienteId()).orElse(null);
                    return pedidoMapper.toResponse(p, cliente);
                })
                .toList();
    }

    // ── Helpers privados ──────────────────────────────────────────────────

    private Pedido obtenerPedido(UUID pedidoId) {
        return pedidoRepository.findById(PedidoId.of(pedidoId))
                .orElseThrow(() -> new PedidoNotFoundException(pedidoId));
    }

    private List<Producto> obtenerProductosDePedido(Pedido pedido) {
        return pedido.getDetalles().stream()
                .map(d -> productoRepository.findById(d.getProductoId())
                        .orElseThrow(() -> new BusinessException(
                                ErrorCode.PRODUCTO_NO_ENCONTRADO,
                                "Producto no encontrado: " + d.getProductoId())))
                .toList();
    }
}
