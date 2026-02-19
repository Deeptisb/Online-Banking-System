package com.netbanking.account_service.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.netbanking.account_service.dto.DepositRequest;
import com.netbanking.account_service.dto.TransferRequest;
import com.netbanking.account_service.dto.WithdrawRequest;
import com.netbanking.account_service.dto.TransactionEvent;
import com.netbanking.account_service.model.Account;
import com.netbanking.account_service.model.Transaction;
import com.netbanking.account_service.repository.AccountRepository;
import com.netbanking.account_service.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TransactionService {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private UserServiceClient userServiceClient;

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    public TransactionService(TransactionRepository transactionRepository, AccountRepository accountRepository) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
    }

    @Transactional
    public Transaction deposit(DepositRequest depositRequest) {
        Transaction transaction = new Transaction();
        transaction.setUserId(depositRequest.getUserId());
        transaction.setTimestamp(LocalDateTime.now());
        transaction.setStatus("SUCCESS");
        transaction.setAmount(depositRequest.getAmount());
        transaction.setAccountNo(depositRequest.getAccountNo());
        transaction.setType("DEPOSIT");

        Account account = accountRepository.findByAccountNo(depositRequest.getAccountNo())
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));

        account.setBalance(account.getBalance().add(depositRequest.getAmount()));
        accountRepository.save(account);

        transactionRepository.save(transaction);
        publishNotification(transaction);

        return transaction;
    }

    @Transactional
    public Transaction withdraw(WithdrawRequest withdrawRequest) {
        Transaction transaction = new Transaction();
        transaction.setUserId(withdrawRequest.getUserId());
        transaction.setTimestamp(LocalDateTime.now());
        transaction.setAmount(withdrawRequest.getAmount());
        transaction.setAccountNo(withdrawRequest.getAccountNo());
        transaction.setType("WITHDRAW");

        Account account = accountRepository.findByAccountNo(withdrawRequest.getAccountNo())
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));

        if (account.getBalance().compareTo(withdrawRequest.getAmount()) < 0) {
            transaction.setStatus("FAILED");
            transactionRepository.save(transaction);
            publishNotification(transaction);
            throw new RuntimeException("Insufficient balance");
        }

        account.setBalance(account.getBalance().subtract(withdrawRequest.getAmount()));
        accountRepository.save(account);

        transaction.setStatus("SUCCESS");
        transactionRepository.save(transaction);
        publishNotification(transaction);

        return transaction;
    }

    @Transactional
    public Transaction transfer(TransferRequest transferRequest) {
        Transaction transaction = new Transaction();
        transaction.setUserId(transferRequest.getUserId());
        transaction.setTimestamp(LocalDateTime.now());
        transaction.setAmount(transferRequest.getAmount());
        transaction.setAccountNo(transferRequest.getFromAccount());
        transaction.setType("TRANSFER");

        if (transferRequest.getAmount() == null || transferRequest.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            transaction.setStatus("FAILED");
            transactionRepository.save(transaction);
            publishNotification(transaction);
            throw new IllegalArgumentException("Transfer amount must be greater than zero");
        }

        Account from = accountRepository.findByAccountNo(transferRequest.getFromAccount())
                .orElseThrow(() -> {
                    transaction.setStatus("FAILED");
                    transactionRepository.save(transaction);
                    publishNotification(transaction);
                    return new IllegalArgumentException("Source account not found");
                });

        Account to = accountRepository.findByAccountNo(transferRequest.getToAccount())
                .orElseThrow(() -> {
                    transaction.setStatus("FAILED");
                    transactionRepository.save(transaction);
                    publishNotification(transaction);
                    return new RuntimeException("Destination account not found");
                });

        if (from.getBalance().compareTo(transferRequest.getAmount()) < 0) {
            transaction.setStatus("FAILED");
            transactionRepository.save(transaction);
            publishNotification(transaction);
            throw new RuntimeException("Insufficient balance in source account");
        }

        from.setBalance(from.getBalance().subtract(transferRequest.getAmount()));
        to.setBalance(to.getBalance().add(transferRequest.getAmount()));

        accountRepository.save(from);
        accountRepository.save(to);

        transaction.setStatus("SUCCESS");
        transactionRepository.save(transaction);
        publishNotification(transaction);

        return transaction;
    }
    public List<Transaction> getTransactionsByAccount(Long accountNo) {
        return transactionRepository.findByAccountNoOrderByTimestampDesc(accountNo);
    }


    private void publishNotification(Transaction transaction) {
        try {
            String email = userServiceClient.getEmailByUserId(transaction.getUserId());

            TransactionEvent event = new TransactionEvent();
            event.setTransactionId(transaction.getTransactionId());
            event.setUserId(transaction.getUserId());
            event.setAccountNo(transaction.getAccountNo());
            event.setAmount(transaction.getAmount());
            event.setType(transaction.getType());
            event.setStatus(transaction.getStatus());
            event.setEmail(email);

            String message = new ObjectMapper().writeValueAsString(event);
            kafkaTemplate.send("notification-events", message);
            System.out.println("Kafka notification sent: " + message);
        } catch (Exception e) {
            System.err.println("Failed to send Kafka notification: " + e.getMessage());
        }
    }
}
