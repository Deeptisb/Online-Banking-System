package com.netbanking.user_service.service;

import com.netbanking.user_service.model.User;
import com.netbanking.user_service.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private RestTemplate restTemplate;

    public User createUser(User user) {
        // Step 1: Save user to DB
        User savedUser = userRepo.save(user);

        // Step 2: Prepare account payload
        Map<String, Object> accountPayload = Map.of(
                "accountNo", generateAccountNumber(savedUser.getUserId()),
                "userId", savedUser.getUserId(),
                "balance", BigDecimal.ZERO,
                "branchId", 1 // Optional: set default or derive from user
        );

        // Step 3: Send POST request to account-service
        String accountServiceUrl = "http://localhost:8082/api/accounts";
        try {
            restTemplate.postForEntity(accountServiceUrl, accountPayload, String.class);
            System.out.println("Account created for user " + savedUser.getUserId());
        } catch (Exception e) {
            System.err.println("Failed to create account: " + e.getMessage());
        }

        return savedUser;
    }

    // Utility method to generate account number
    private Long generateAccountNumber(Long userId) {
        return 1000000000L + userId; // Simple logic for demo purposes
    }
    public Optional<User> getUserById(Long userId) {
        return userRepo.findById(userId);
    }

}
