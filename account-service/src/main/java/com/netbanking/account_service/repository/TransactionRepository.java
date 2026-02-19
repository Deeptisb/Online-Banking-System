package com.netbanking.account_service.repository;

import com.netbanking.account_service.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction,Long> {
    List<Transaction> findByAccountNoOrderByTimestampDesc(Long accountNo);
}

