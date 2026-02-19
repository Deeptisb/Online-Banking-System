package com.netbanking.user_service.controller;

import com.netbanking.user_service.model.User;
import com.netbanking.user_service.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@CrossOrigin(origins = "http://localhost:8000", allowCredentials = "true")
@RestController
@RequestMapping("/api")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private RestTemplate restTemplate;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        String username = credentials.get("username");
        String password = credentials.get("password");

        Optional<User> optUser = authService.authenticate(username, password);
        if (optUser.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of(
                    "status", "error",
                    "message", "Invalid username or password"
            ));
        }

        User user = optUser.get();
        System.out.println("Login successful for userId: " + user.getUserId());

        // 🔹 Fetch account from account_service
        String acctUrl = "http://localhost:8082/api/accounts/userid/" + user.getUserId();
        Map<String, Object> account = restTemplate.getForObject(acctUrl, Map.class);

        // 🔹 Extract account number
        Long accountNumber = null;
        if (account != null && account.get("accountNo") != null) {
            Number acctNo = (Number) account.get("accountNo");
            accountNumber = acctNo.longValue();
            System.out.println("Selected account number: " + accountNumber);
        } else {
            System.out.println("No account found for userId: " + user.getUserId());
        }

        // 🔹 Build response payload
        Map<String, Object> userData = new HashMap<>();
        userData.put("userId", user.getUserId());
        userData.put("username", user.getUsername());
        userData.put("accountNumber", accountNumber);

        return ResponseEntity.ok(Map.of(
                "status", "success",
                "user", userData
        ));
    }

}
