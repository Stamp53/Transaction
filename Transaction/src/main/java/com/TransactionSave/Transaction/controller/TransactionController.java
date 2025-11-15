package com.TransactionSave.Transaction.controller;

import com.TransactionSave.Transaction.entity.Transaction;
import com.TransactionSave.Transaction.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @PostMapping("/save")
    public ResponseEntity<Transaction> saveTransaction(@RequestBody Transaction transaction) {
        return ResponseEntity.ok(transactionService.saveTransaction(transaction));
    }

    @PostMapping("/verify")
    public ResponseEntity<String> verifyTransaction(
            @RequestParam String orderId,
            @RequestParam String paymentId,
            @RequestParam String signature) {
        try {
            transactionService.verifyAndSaveTransaction(orderId, paymentId, signature);
            return ResponseEntity.ok("Transaction verified and saved");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Verification failed: " + e.getMessage());
        }
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<Transaction> getTransaction(@PathVariable String paymentId) {
        return ResponseEntity.ok(transactionService.getTransactionByPaymentId(paymentId));
    }
}