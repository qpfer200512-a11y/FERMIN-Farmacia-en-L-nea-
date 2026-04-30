package com.delivery.farmacia;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableTransactionManagement
public class FarmaciaDeliveryApplication {

    public static void main(String[] args) {
        SpringApplication.run(FarmaciaDeliveryApplication.class, args);
    }
}
