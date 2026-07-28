package com.homeservices.payment.entity;

import java.math.BigDecimal;

public class Wallet {
    private Integer id;
    private Integer userId;
    private BigDecimal balance;

    public Wallet() {
    }

    public Wallet(Integer id, Integer userId, BigDecimal balance) {
        this.id = id;
        this.userId = userId;
        this.balance = balance;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
