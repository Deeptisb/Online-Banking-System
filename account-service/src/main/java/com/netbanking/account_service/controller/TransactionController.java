package com.netbanking.account_service.controller;

import com.netbanking.account_service.dto.DepositRequest;
import com.netbanking.account_service.dto.TransferRequest;
import com.netbanking.account_service.dto.WithdrawRequest;
import com.netbanking.account_service.model.Transaction;
import com.netbanking.account_service.service.TransactionService;
import jakarta.annotation.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transaction")
public class TransactionController {
    TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/deposit")
    public ResponseEntity<Transaction> deposit(@RequestBody DepositRequest depositRequest) {
        Transaction transaction=transactionService.deposit(depositRequest);
        return ResponseEntity.ok().body(transaction);
    }

    @PostMapping("/withdraw")
    public ResponseEntity<Transaction> withdraw(@RequestBody WithdrawRequest withdrawRequest) {Transaction transaction = transactionService.withdraw(withdrawRequest);
        return ResponseEntity.ok().body(transaction);
    }

    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@RequestBody TransferRequest transferRequest) {
        try {
            Transaction transaction = transactionService.transfer(transferRequest);
            return ResponseEntity.ok(transaction);
        } catch (IllegalArgumentException e) {
            // Handles known issues like missing accounts or invalid amounts
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            // Handles unexpected failures
            e.printStackTrace(); // Optional: log the full stack trace for debugging
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Transfer failed");
        }
    }
    @GetMapping("/{accountNo}")
    public ResponseEntity<List<Transaction>> getByAccount(@PathVariable Long accountNo){

        List<Transaction> txns = transactionService.getTransactionsByAccount(accountNo);
        return ResponseEntity.ok(txns);
    }


}





