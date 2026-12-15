package com.oussama.rabbitmicro;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entree du Consumer (mini-projet 1), port 8223.
 */
@SpringBootApplication
public class SpringRabbitmqConsumerApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringRabbitmqConsumerApplication.class, args);
    }
}
