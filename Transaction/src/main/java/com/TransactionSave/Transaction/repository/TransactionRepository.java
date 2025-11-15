package com.TransactionSave.Transaction.repository;

import com.TransactionSave.Transaction.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Transaction findByRazorpayPaymentId(String paymentId);
    Transaction findByRazorpayOrderId(String orderId);
}