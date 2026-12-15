package oussama.microservices.messagingconsumer.service;

import oussama.microservices.messagingconsumer.domain.User;
import oussama.microservices.messagingconsumer.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

/**
 * Consomme un User depuis user.queue, le persiste dans MySQL et trace l'operation.
 *
 * Le Producer envoie un oussama.microservices.messaging.domain.User alors que le
 * Consumer attend oussama.microservices.messagingconsumer.domain.User (package
 * different). Ca fonctionne car Jackson2JsonMessageConverter utilise en priorite
 * le type du parametre de la methode @RabbitListener (type "infere").
 */
@Service
public class ConsumerService {

    private static final Logger logger = LoggerFactory.getLogger(ConsumerService.class);

    private final UserRepository userRepository;

    public ConsumerService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @RabbitListener(queues = "${spring.rabbitmq.queue}")
    public void receivedMessage(User user) {
        logger.info("User received: {}", user);
        User saved = userRepository.save(user);
        logger.info("persisted {}", saved);
    }
}
