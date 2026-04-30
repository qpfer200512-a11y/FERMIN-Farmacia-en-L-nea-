package com.delivery.farmacia.infrastructure.messaging.consumer;

import com.delivery.farmacia.infrastructure.email.EmailService;
import com.delivery.farmacia.infrastructure.messaging.config.RabbitMQConfig;
import com.delivery.farmacia.infrastructure.messaging.model.PedidoCreadoEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Consumer de RabbitMQ.
 * Escucha la cola de notificaciones y envía el email de confirmación
 * cuando llega un evento de pedido creado.
 */
@Component
public class PedidoNotificacionConsumer {

    private static final Logger log = LoggerFactory.getLogger(PedidoNotificacionConsumer.class);

    private final EmailService emailService;

    public PedidoNotificacionConsumer(EmailService emailService) {
        this.emailService = emailService;
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_NOTIFICACION)
    public void recibirNotificacion(PedidoCreadoEvent event) {
        log.info("Mensaje recibido de RabbitMQ — pedido: {} cliente: {}",
                event.getPedidoId(), event.getNombreCliente());
        try {
            emailService.enviarConfirmacionPedido(event);
            log.info("Email enviado exitosamente a: {}", event.getEmailCliente());
        } catch (Exception e) {
            log.error("Error procesando notificación de pedido {}: {}",
                    event.getPedidoId(), e.getMessage(), e);
        }
    }
}
