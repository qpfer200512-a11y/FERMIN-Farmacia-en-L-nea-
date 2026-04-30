package com.delivery.farmacia.infrastructure.email;

import com.delivery.farmacia.infrastructure.messaging.model.PedidoCreadoEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Servicio de envío de emails via Mailtrap.
 * Se invoca desde el consumer de RabbitMQ.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    //@Value("${spring.mail.username:noreply@farmacia.com}")
    @Value("${spring.mail.username:noreply@gingtec.com}")
    private String fromAddress;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void enviarConfirmacionPedido(PedidoCreadoEvent event) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(event.getEmailCliente());
            message.setSubject("✅ Pedido #" + event.getPedidoId()
                    .toString().substring(0, 8).toUpperCase() + " recibido — Farmacia Delivery");
            message.setText(construirCuerpoEmail(event));

            mailSender.send(message);
            log.info("Email de confirmación enviado a: {}", event.getEmailCliente());

        } catch (Exception e) {
            log.error("Error al enviar email a {}: {}", event.getEmailCliente(), e.getMessage(), e);
            throw new RuntimeException("Error al enviar email de confirmación", e);
        }
    }

    private String construirCuerpoEmail(PedidoCreadoEvent event) {
        return """
                Hola %s,
                
                ¡Tu pedido ha sido recibido exitosamente! 🎉
                
                ──────────────────────────────────────
                DETALLE DE TU PEDIDO
                ──────────────────────────────────────
                Número de pedido : #%s
                Productos        : %d producto(s)
                Total            : S/. %s
                Dirección        : %s
                Entrega estimada : %s
                ──────────────────────────────────────
                
                Nuestro equipo está preparando tu pedido.
                Te notificaremos cuando esté en camino.
                
                ¿Alguna pregunta? Escríbenos a soporte@farmacia.com
                
                Gracias por confiar en Farmacia Delivery 💊
                """.formatted(
                event.getNombreCliente(),
                event.getPedidoId().toString().substring(0, 8).toUpperCase(),
                event.getCantidadProductos(),
                event.getTotal(),
                event.getDireccionEntrega(),
                event.getFechaEntregaEstimada() != null
                        ? event.getFechaEntregaEstimada()
                                .toString().replace("T", " ").substring(0, 16)
                        : "En breve"
        );
    }
}
