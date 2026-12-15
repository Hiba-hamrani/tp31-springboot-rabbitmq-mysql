package com.oussama.rabbitmicro;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entree du Producer (mini-projet 1).
 * Expose l'endpoint REST POST /publish sur le port 8123.
 */
@SpringBootApplication
public class SpringRabbitmqProducerApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringRabbitmqProducerApplication.class, args);
    }
}
