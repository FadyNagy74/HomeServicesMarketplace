package com.homeservices.payment.service;

import org.springframework.stereotype.Service;
import com.homeservices.payment.repository.WalletRepository;
import com.homeservices.payment.Results.Result;

@Service
public class PaymentService {

    private final WalletRepository walletRepository;

    public PaymentService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    public Result addFunds(int userId, Double balance) {
        if (balance == null || balance < 0) {
            return new Result(false, "Balance cannot be negative or null");
        }

        return walletRepository.addToWallet(userId, balance);
    }

    public Result viewBalance(int userId) {
        if (userId < 0) {
            return new Result(false, "userId cannot be negative");
        }
        return walletRepository.viewWalletBalance(userId);
    }

    public Result userPayAmount(int userId, Double amount) {
        if (amount == null || amount < 0) {
            return new Result(false, "Amount cannot be negative or null");
        }
        return walletRepository.payAmount(userId, amount);
    }

    public Result addAmount(Integer userId, Double balance) {
        if (balance == null || balance < 0) {
            return new Result(false, "Balance cannot be negative or null");
        }
        return walletRepository.addToWallet(userId, balance);
    }
}
