package com.delivery.farmacia.infrastructure.messaging.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@Configuration
public class RabbitMQConfig {

    // ── Nombres de exchange, queue y routing key ───────────────────────────
    public static final String EXCHANGE_PEDIDOS    = "pedidos.exchange";
    public static final String QUEUE_NOTIFICACION  = "pedidos.notificacion.queue";
    public static final String ROUTING_KEY_PEDIDO  = "pedido.creado";

    // ── Exchange ───────────────────────────────────────────────────────────
    @Bean
    public TopicExchange pedidosExchange() {
        return new TopicExchange(EXCHANGE_PEDIDOS);
    }

    // ── Queue ──────────────────────────────────────────────────────────────
    @Bean
    public Queue notificacionQueue() {
        return QueueBuilder.durable(QUEUE_NOTIFICACION).build();
    }

    // ── Binding ────────────────────────────────────────────────────────────
    @Bean
    public Binding bindingNotificacion(Queue notificacionQueue,
                                        TopicExchange pedidosExchange) {
        return BindingBuilder
                .bind(notificacionQueue)
                .to(pedidosExchange)
                .with(ROUTING_KEY_PEDIDO);
    }

    // ── Serialización JSON ─────────────────────────────────────────────────
    @Bean
    public MessageConverter messageConverter() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        return new Jackson2JsonMessageConverter(objectMapper);
//        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
}
