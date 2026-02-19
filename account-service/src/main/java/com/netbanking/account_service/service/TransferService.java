//package com.netbanking.account_service.service;
//
//import com.netbanking.account_service.model.Account;
//import com.netbanking.account_service.repository.AccountRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.math.BigDecimal;
//
//@Service
//public class TransferService {
//
//    @Autowired
//    private AccountRepository accountRepo;
//
//    @Transactional
//    public void transfer(Long fromAccountNo, Long toAccountNo, BigDecimal amount) {
//        Account from = accountRepo.findById(fromAccountNo)
//                .orElseThrow(() -> new RuntimeException("Source account not found"));
//
//        Account to = accountRepo.findById(toAccountNo)
//                .orElseThrow(() -> new RuntimeException("Destination account not found"));
//
//        if (from.getBalance().compareTo(amount) < 0) {
//            throw new RuntimeException("Insufficient balance");
//        }
//
//        from.setBalance(from.getBalance().subtract(amount));
//        to.setBalance(to.getBalance().add(amount));
//
//        accountRepo.saveAndFlush(from);
//        accountRepo.saveAndFlush(to);
//    }
//}
