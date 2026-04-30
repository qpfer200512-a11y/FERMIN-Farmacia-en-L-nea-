package com.delivery.farmacia.domain.model;

import com.delivery.farmacia.domain.model.valueobjects.*;
import com.delivery.farmacia.shared.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Pedido - Pruebas de dominio")
class PedidoTest {

    private Pedido pedido;
    private Direccion direccionEntrega;
    private List<DetallePedido> detalles;

    @BeforeEach
    void setUp() {
        direccionEntrega = Direccion.of(
                "Av. Los Álamos", "234",
                "Miraflores", "Lima",
                "Frente al parque"
        );

        detalles = List.of(
                DetallePedido.crear(
                        ProductoId.generate(),
                        "Paracetamol 500mg",
                        2,
                        Dinero.of(8.50)
                ),
                DetallePedido.crear(
                        ProductoId.generate(),
                        "Vitamina C 1000mg",
                        1,
                        Dinero.of(25.00)
                )
        );

        pedido = Pedido.crear(
                ClienteId.generate(),
                direccionEntrega,
                detalles,
                Dinero.of(5.00),
                "Por favor tocar el timbre"
        );
    }

    @Nested
    @DisplayName("Creación del pedido")
    class Creacion {

        @Test
        @DisplayName("Debe crear el pedido en estado PENDIENTE")
        void debeCrearPedidoEnEstadoPendiente() {
            assertThat(pedido.getEstado()).isEqualTo(EstadoPedido.PENDIENTE);
        }

        @Test
        @DisplayName("Debe calcular el total correctamente incluyendo delivery")
        void debeCalcularTotalConDelivery() {
            // 2 * 8.50 + 1 * 25.00 + 5.00 delivery = 47.00
            assertThat(pedido.getTotal().valor())
                    .isEqualByComparingTo("47.00");
        }

        @Test
        @DisplayName("Debe fallar si no tiene detalles")
        void debeFallarSinDetalles() {
            assertThatThrownBy(() ->
                    Pedido.crear(ClienteId.generate(), direccionEntrega,
                            List.of(), Dinero.of(5.00), null))
                    .isInstanceOf(BusinessException.class);
        }
    }

    @Nested
    @DisplayName("Transiciones de estado")
    class Transiciones {

        @Test
        @DisplayName("Flujo completo: PENDIENTE → CONFIRMADO → EN_PREPARACION → EN_CAMINO → ENTREGADO")
        void flujoCompletoDelivery() {
            assertThat(pedido.getEstado()).isEqualTo(EstadoPedido.PENDIENTE);

            pedido.confirmar();
            assertThat(pedido.getEstado()).isEqualTo(EstadoPedido.CONFIRMADO);

            pedido.iniciarPreparacion();
            assertThat(pedido.getEstado()).isEqualTo(EstadoPedido.EN_PREPARACION);

            pedido.enviarADelivery();
            assertThat(pedido.getEstado()).isEqualTo(EstadoPedido.EN_CAMINO);

            pedido.marcarEntregado();
            assertThat(pedido.getEstado()).isEqualTo(EstadoPedido.ENTREGADO);
        }

        @Test
        @DisplayName("No debe permitir ir de PENDIENTE a EN_CAMINO directamente")
        void noDebePermitirSaltarEstados() {
            assertThatThrownBy(() -> pedido.enviarADelivery())
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("No se puede cambiar el estado");
        }

        @Test
        @DisplayName("Debe cancelar un pedido PENDIENTE")
        void debeCancelarPedidoPendiente() {
            pedido.cancelar("El cliente no disponible");
            assertThat(pedido.getEstado()).isEqualTo(EstadoPedido.CANCELADO);
            assertThat(pedido.getMotivoCancelacion()).isEqualTo("El cliente no disponible");
        }

        @Test
        @DisplayName("No debe cancelar un pedido EN_CAMINO")
        void noDebeCancelarPedidoEnCamino() {
            pedido.confirmar();
            pedido.iniciarPreparacion();
            pedido.enviarADelivery();
            assertThatThrownBy(() -> pedido.cancelar("Intento de cancelación"))
                    .isInstanceOf(BusinessException.class);
        }

        @Test
        @DisplayName("No debe modificar un pedido ENTREGADO")
        void noDebeModificarPedidoEntregado() {
            pedido.confirmar();
            pedido.iniciarPreparacion();
            pedido.enviarADelivery();
            pedido.marcarEntregado();
            assertThatThrownBy(() -> pedido.confirmar())
                    .isInstanceOf(BusinessException.class);
        }
    }
}
