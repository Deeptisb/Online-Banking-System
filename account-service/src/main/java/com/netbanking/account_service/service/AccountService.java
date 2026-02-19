package com.netbanking.account_service.service;

import com.netbanking.account_service.model.Account;
import com.netbanking.account_service.model.User;
import com.netbanking.account_service.repository.AccountRepository;
import com.netbanking.account_service.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    public AccountService(AccountRepository accountRepository, UserRepository userRepository) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    public Account createAccount(Account account) {
        account.setVersion(0L); // Ensure version is initialized
        return accountRepository.save(account);
    }

    public Account getAccountByNumber(Long accountNo) {
        return accountRepository.findByAccountNo(accountNo)
                .orElseThrow(() -> new NoSuchElementException("Account not found"));
    }

    public Account getAccountByUserId(Long userId) {
        return accountRepository.findByUserId(userId).orElse(null);
    }


    public Account getAccountByUsername(String username) {
        Optional<User> userOpt = userRepository.findByUsername(username);

        if (userOpt.isEmpty()) return null;

        return accountRepository.findByUserId(userOpt.get().getUserId()).orElse(null);
    }

    public Account updateBalance(Long accountNo, BigDecimal amount) {
        Account account = getAccountByNumber(accountNo);
        account.setBalance(account.getBalance().add(amount));
        return accountRepository.save(account);
    }
}


//package com.netbanking.account_service.service;
//
//
//import com.netbanking.account_service.model.Account;
//import com.netbanking.account_service.repository.AccountRepository;
//import com.netbanking.account_service.repository.UserRepository;
//import org.apache.catalina.User;
//import org.springframework.stereotype.Service;
//
//import java.math.BigDecimal;
//import java.util.NoSuchElementException;
//
//@Service
//public class AccountService {
//
//    private final AccountRepository accountRepository;
//
//    public AccountService(AccountRepository accountRepository) {
//        this.accountRepository = accountRepository;
//    }
//
//    public Account createAccount(Account account) {
//        account.setVersion(0L); // Ensure version is initialized
//        return accountRepository.save(account);
//    }
//
//    public Account getAccountByNumber(Long accountNo) {
//        return accountRepository.findByAccountNo(accountNo)
//                .orElseThrow(() -> new NoSuchElementException("Account not found"));
//    }
//
//    public Account getAccountByUsername(String username) {
//        User user = UserRepository.findByusername(username);
//        if (user == null) return null;
//
//        return accountRepository.findByUserId(user.getId());
//    }
//
//
//    public Account updateBalance(Long accountNo, BigDecimal amount) {
//        Account account = getAccountByNumber(accountNo);
//        account.setBalance(account.getBalance().add(amount));
//        return accountRepository.save(account);
//    }
//}
//
////
////import com.netbanking.account_service.model.Account;
////import com.netbanking.account_service.repository.AccountRepository;
////import org.springframework.beans.factory.annotation.Autowired;
////import org.springframework.stereotype.Service;
////
////import java.math.BigDecimal;
////import java.util.Optional;
////
////@Service
////public class AccountService {
////
////    @Autowired
////    private AccountRepository accountRepo;
////
////    public Account createAccount(Account account) {
////        Optional<Account> existing = accountRepo.findByUserId(account.getUserId());
////
////        if (existing.isPresent()) {
////            throw new RuntimeException("Account already exists for userId: " + account.getUserId());
////        }
////
////        account.setBalance(BigDecimal.ZERO); // Start with ₹0
////        return accountRepo.save(account);
////    }
////
////
////
////    public Optional<Account> getAccount(Long accountNo) {
////        return accountRepo.findById(accountNo);
////    }
////
////    public Account updateBalance(Long accountNo, BigDecimal amount, String type) {
////        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
////            throw new IllegalArgumentException("Invalid amount");
////        }
////
////        Account account = accountRepo.findById(accountNo)
////                .orElseThrow(() -> new RuntimeException("Account not found"));
////
////        switch (type.toUpperCase()) {
////            case "CREDIT":
////                account.setBalance(account.getBalance().add(amount));
////                break;
////            case "DEBIT":
////                if (account.getBalance().compareTo(amount) < 0) {
////                    throw new RuntimeException("Insufficient balance");
////                }
////                account.setBalance(account.getBalance().subtract(amount));
////
////                break;
////            default:
////                throw new RuntimeException("Invalid transaction type");
////        }
////
////        return accountRepo.saveAndFlush(account);
////    }
////
////}
