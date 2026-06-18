package com.cs202.foodordering;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Application entry point.
 * Run with 'mvn spring-boot:run' or by running this class directly from the IDE.
 * Spring Boot starts an embedded Tomcat server and serves the app at http://localhost:8080.
 */
@SpringBootApplication
public class FoodOrderingApplication {
    public static void main(String[] args) {
        SpringApplication.run(FoodOrderingApplication.class, args);
    }
}
