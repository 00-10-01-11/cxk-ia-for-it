package com.assurdirect.habitation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class HabitationApplication {

    private static final Logger log = LoggerFactory.getLogger(HabitationApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(HabitationApplication.class, args);
        log.info("=== AssuRDirect Habitation Service démarré ===");
        log.info("Console H2 : http://localhost:8080/h2-console");
        log.info("API Swagger : http://localhost:8080/api/contrats");
    }
}
