package com.TransactionSave.Transaction.entity;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String razorpayPaymentId;

    @Column(nullable = false)
    private String razorpayOrderId;
    @Column(nullable = false)
    private Double amount;
    @Column(nullable = false)
    private String currency;

    @Column(nullable = false)
    private String status;


    @Column(nullable = false)
    private String customerEmail;

    @Column(nullable = false)
    private String customerName;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private Long createdAt;
}
