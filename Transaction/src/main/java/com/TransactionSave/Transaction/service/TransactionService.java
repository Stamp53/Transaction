package com.TransactionSave.Transaction.service;

import com.TransactionSave.Transaction.entity.Transaction;
import com.TransactionSave.Transaction.repository.TransactionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import java.util.Base64;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
@Slf4j
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Value("${razorpay.key.id}")
    private String razorpayKeyId;

    @Value("${razorpay.key.secret}")
    private String razorpayKeySecret;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Transaction saveTransaction(Transaction transaction) {
        return transactionRepository.save(transaction);
    }

    public Transaction getTransactionByPaymentId(String paymentId) {
        return transactionRepository.findByRazorpayPaymentId(paymentId);
    }

    public void verifyAndSaveTransaction(String orderId, String paymentId, String signature) throws Exception {
        // Create basic auth header
        String auth = razorpayKeyId + ":" + razorpayKeySecret;
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Basic " + encodedAuth);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        // Fetch payment details from Razorpay API
        String url = "https://api.razorpay.com/v1/payments/" + paymentId;
        var response = restTemplate.exchange(url, HttpMethod.GET, entity, java.util.Map.class);

        if (response.getBody() != null) {
            var paymentData = response.getBody();

            Transaction transaction = new Transaction();
            transaction.setRazorpayPaymentId(paymentId);
            transaction.setRazorpayOrderId(orderId);
            transaction.setAmount(((Number) paymentData.get("amount")).doubleValue() / 100);
            transaction.setCurrency((String) paymentData.get("currency"));
            transaction.setStatus((String) paymentData.get("status"));
            transaction.setCustomerEmail((String) paymentData.getOrDefault("email", ""));
            transaction.setCustomerName((String) paymentData.getOrDefault("description", ""));
            transaction.setDescription((String) paymentData.getOrDefault("notes", ""));
            transaction.setCreatedAt(System.currentTimeMillis());

            saveTransaction(transaction);
            log.info("Transaction saved: {}", paymentId);
        }
    }
}
