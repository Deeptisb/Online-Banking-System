package com.netbanking.user_service.controller;

import com.netbanking.user_service.model.User;
import com.netbanking.user_service.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    // 🔹 Create user and trigger account creation
    @PostMapping
    public User createUser(@RequestBody User user) {
        User saved = userService.createUser(user);
        kafkaTemplate.send("user-events", "User created: " + saved.getUsername());
        return saved;
    }

    // 🔹 Get user by ID
    @GetMapping("/{id}")
    public User getUser(@PathVariable Long id) {
        return userService.getUserById(id).orElse(null);
    }

    // ✅ Get user email by ID (used by account-service)
    @GetMapping("/{userId}/email")
    public ResponseEntity<String> getEmail(@PathVariable Long userId) {
        User user = userService.getUserById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(user.getEmail());
    }
}

