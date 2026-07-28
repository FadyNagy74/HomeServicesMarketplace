package com.homeservices.payment.controller;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import com.homeservices.payment.service.PaymentService;
import com.homeservices.payment.Results.Result;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/funds")
    public ResponseEntity<String> addFunds(@RequestParam("userId") int userId,
            @RequestBody Map<String, Double> requestBody) {
        Double balance = requestBody.get("balance");
        if (balance == null) {
            return ResponseEntity.badRequest().body("Balance is required");
        }

        Result result = paymentService.addFunds(userId, balance);
        if (result.isSuccess()) {
            return ResponseEntity.ok(result.getMessage());
        }
        return ResponseEntity.badRequest().body(result.getMessage());
    }

    @GetMapping("/balance")
    public ResponseEntity<String> viewBalance(@RequestHeader(value = "X-User-Id", required = false) Integer userId) {
        if (userId == null) {
            return ResponseEntity.status(403).body("Unauthorized only authenticated users can view balance");
        }
        Result result = paymentService.viewBalance(userId);
        if (result.isSuccess()) {
            return ResponseEntity.ok(result.getMessage());
        }
        return ResponseEntity.badRequest().body(result.getMessage());
    }

    @PostMapping("/balance")
    public ResponseEntity<String> addAmount(@RequestHeader(value = "X-User-Id", required = false) Integer userId,
            @RequestBody Map<String, Double> requestBody) {
        if (userId == null) {
            return ResponseEntity.status(403).body("Unauthorized only authenticated users can view balance");
        }
        Double balance = requestBody.get("balance");
        if (balance == null) {
            return ResponseEntity.badRequest().body("Balance is required");
        }
        Result result = paymentService.addAmount(userId, balance);
        if (result.isSuccess()) {
            return ResponseEntity.ok(result.getMessage());
        }
        return ResponseEntity.badRequest().body(result.getMessage());
    }

    // @PutMapping("/pay")
    // public ResponseEntity<String> makePayment(@RequestParam("userId") int userId,
    // @RequestBody Map<String, Double> requestBody) {
    // Double amount = requestBody.get("amount");
    // if (amount == null) {
    // return ResponseEntity.badRequest().body("Amount is required");
    // }
    // Result result = paymentService.userPayAmount(userId, amount);
    // if (result.isSuccess()) {
    // return ResponseEntity.ok(result.getMessage());
    // }
    // return ResponseEntity.badRequest().body(result.getMessage());
    // }
}