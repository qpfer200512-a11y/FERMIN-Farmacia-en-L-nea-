package com.delivery.farmacia.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI farmaciaDeliveryOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Farmacia Delivery API")
                        .description("Sistema de ventas de productos farmacéuticos por delivery. " +
                                "Arquitectura Clean Architecture con Spring Boot 3.x")
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("Farmacia Delivery")
                                .email("dev@farmaciadelivery.com"))
                        .license(new License()
                                .name("MIT License")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Servidor Local"),
                        new Server().url("https://api.farmaciadelivery.com").description("Producción")
                ));
    }
}
