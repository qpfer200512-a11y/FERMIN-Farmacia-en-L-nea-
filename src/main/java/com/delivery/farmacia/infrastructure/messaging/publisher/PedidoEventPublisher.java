package com.delivery.farmacia.infrastructure.messaging.publisher;

import com.delivery.farmacia.infrastructure.messaging.config.RabbitMQConfig;
import com.delivery.farmacia.infrastructure.messaging.model.PedidoCreadoEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * Publica eventos de pedido en RabbitMQ.
 * Cuando se crea un pedido, envía el evento al exchange
 * para que el consumer lo procese y envíe el email.
 */
@Component
public class PedidoEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(PedidoEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public PedidoEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publicarPedidoCreado(PedidoCreadoEvent event) {
        try {
            log.info("Publicando evento pedido creado para: {} → {}",
                    event.getNombreCliente(), event.getEmailCliente());

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_PEDIDOS,
                    RabbitMQConfig.ROUTING_KEY_PEDIDO,
                    event
            );

            log.info("Evento publicado exitosamente para pedido: {}", event.getPedidoId());

        } catch (Exception e) {
            // No fallamos el pedido si RabbitMQ no está disponible
            log.error("Error al publicar evento de pedido: {}", e.getMessage(), e);
        }
    }
}
