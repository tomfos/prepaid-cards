package com.afriland.cartes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CartesApplication {

    public static void main(String[] args) {
        SpringApplication.run(CartesApplication.class, args);
    }
}
