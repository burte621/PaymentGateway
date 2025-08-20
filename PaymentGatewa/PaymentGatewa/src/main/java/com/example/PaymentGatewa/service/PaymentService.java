package com.example.PaymentGatewa.service;

import com.example.PaymentGatewa.model.*;
import com.example.PaymentGatewa.Repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private RestTemplate restTemplate;

    public PaymentResponse processPayment(PaymentRequest request) {
        if (request.getAction() == null ||
                (!"credit".equalsIgnoreCase(request.getAction()) && !"debit".equalsIgnoreCase(request.getAction()))) {
            PaymentResponse response = new PaymentResponse();
            response.setCustomerId(request.getCustomerId());
            response.setStatus("FAILED");
            response.setMessage("Invalid action type. Must be 'credit' or 'debit'.");
            response.setAction(request.getAction());
            return response;
        }

        HttpHeaders headers = new HttpHeaders();
        headers.set("Content-Type", "application/json");
        HttpEntity<PaymentRequest> entity = new HttpEntity<>(request, headers);
        String providerUrl = "http://localhost:6060/transaction";
        ResponseEntity<PaymentResponse> providerResponse;
        try {
            providerResponse = restTemplate.exchange(providerUrl, HttpMethod.POST, entity, PaymentResponse.class);
        } catch (Exception e) {
            PaymentResponse response = new PaymentResponse();
            response.setCustomerId(request.getCustomerId());
            response.setStatus("FAILED");
            response.setMessage("Failed to connect to payment provider: " + e.getMessage());
            response.setAction(request.getAction());
            return response;
        }

        PaymentResponse providerResult = providerResponse.getBody();
        Payment payment = new Payment();
        payment.setCustomerId(request.getCustomerId());
        payment.setAmount(request.getAmount());
        payment.setStatus(providerResult.getStatus());
        payment.setMessage(providerResult.getMessage());
        payment.setAction(request.getAction());

        Payment savedPayment = paymentRepository.save(payment);

        PaymentResponse response = new PaymentResponse();
        response.setCustomerId(savedPayment.getCustomerId());
        response.setStatus(savedPayment.getStatus());
        response.setMessage(savedPayment.getMessage());
        response.setTransactionId(savedPayment.getTransactionId());
        response.setAction(savedPayment.getAction());
        return response;
    }
}