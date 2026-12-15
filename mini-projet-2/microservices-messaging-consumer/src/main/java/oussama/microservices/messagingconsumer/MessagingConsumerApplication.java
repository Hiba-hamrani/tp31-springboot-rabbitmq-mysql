package oussama.microservices.messagingconsumer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entree du Consumer (mini-projet 2) : ecoute user.queue et persiste dans MySQL.
 */
@SpringBootApplication
public class MessagingConsumerApplication {

    public static void main(String[] args) {
        SpringApplication.run(MessagingConsumerApplication.class, args);
    }
}
