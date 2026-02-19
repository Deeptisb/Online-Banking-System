package com.netbanking.account_service.model;


import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;


@Table(name = "account")
@Entity
//@AllArgsConstructor
//@NoArgsConstructor
@Getter
@Setter

public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long accountNo;
    private BigDecimal balance;
    private String accountType;
    @Column(name = "user_id")
    private Long userId;
    @Version
    @Column(nullable = false)
    private Long version;

    public Account() {
    }

    public Account(Long accountNo, BigDecimal balance, String accountType, Long userId, Long version) {
        this.accountNo = accountNo;
        this.balance = balance;
        this.accountType = accountType;

        this.userId = userId;
        this.version = version;
    }

    public Long getAccountNo() {
        return accountNo;
    }

    public void setAccountNo(Long accountNo) {
        this.accountNo = accountNo;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
