package oussama.microservices.messagingconsumer.controller;

import oussama.microservices.messagingconsumer.domain.User;
import oussama.microservices.messagingconsumer.repository.UserRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Ajout (hors enonce) : endpoint de lecture pour verifier rapidement
 * les utilisateurs persistes, sans passer par phpMyAdmin.
 * GET http://localhost:8080/api/users
 */
@RestController
@RequestMapping("/api")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/users")
    public List<User> findAll() {
        return userRepository.findAll();
    }
}
