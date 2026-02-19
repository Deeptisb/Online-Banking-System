package com.netbanking.account_service.controller;

import com.netbanking.account_service.model.Account;
import com.netbanking.account_service.repository.AccountRepository;
import com.netbanking.account_service.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.Optional;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<?> createAccount(@RequestBody Account account) {
        try {
            Account saved = accountService.createAccount(account);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to create account: " + e.getMessage());
        }
    }

    @GetMapping("/userid/{userId}")
    public ResponseEntity<?> getAccountByUserId(@PathVariable Long userId) {
        Account account = accountService.getAccountByUserId(userId);
        if (account == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Account not found for userId: " + userId);
        }
        return ResponseEntity.ok(account);
    }



    @GetMapping("/user/{username}")
    public ResponseEntity<?> getAccountByUsername(@PathVariable String username) {
        Account account = accountService.getAccountByUsername(username);
        if (account == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Account not found for username: " + username);
        }
        return ResponseEntity.ok(account);
    }

    @GetMapping("/{accountNo}")
    public ResponseEntity<?> getAccount(@PathVariable Long accountNo) {
        try {
            Account account = accountService.getAccountByNumber(accountNo);
            return ResponseEntity.ok(account);
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Account not found");
        }
    }

    @PutMapping("/{accountNo}/balance")
    public ResponseEntity<?> updateBalance(@PathVariable Long accountNo,
                                           @RequestParam BigDecimal amount) {
        try {
            Account updated = accountService.updateBalance(accountNo, amount);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Balance update failed: " + e.getMessage());
        }
    }
}
