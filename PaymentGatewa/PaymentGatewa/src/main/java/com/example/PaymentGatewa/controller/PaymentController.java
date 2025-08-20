package com.example.PaymentGatewa.controller;

import com.example.PaymentGatewa.model.*;
import com.example.PaymentGatewa.Repository.PaymentRepository;
import com.example.PaymentGatewa.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/transaction")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private RestTemplate restTemplate;

    @PostMapping
    public PaymentResponse makePayment(@RequestBody PaymentRequest request) {
        return paymentService.processPayment(request);
    }

    @GetMapping
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {
        List<Payment> payments = paymentRepository.findAll();
        List<PaymentResponse> responses = payments.stream().map(payment -> {
            PaymentResponse response = new PaymentResponse();
            response.setStatus(payment.getStatus());
            response.setMessage(payment.getMessage());
            response.setCustomerId(payment.getCustomerId());
            response.setTransactionId(payment.getTransactionId());
            response.setAction(payment.getAction());
            return response;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/{transactionId}")
    public ResponseEntity<PaymentResponse> updatePayment(@PathVariable Long transactionId, @RequestBody PaymentRequest request) {
        Optional<Payment> optionalPayment = paymentRepository.findById(transactionId);
        if (!optionalPayment.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

        // Validate action
        if (request.getAction() == null ||
                (!"credit".equalsIgnoreCase(request.getAction()) && !"debit".equalsIgnoreCase(request.getAction()))) {
            PaymentResponse response = new PaymentResponse();
            response.setCustomerId(request.getCustomerId());
            response.setStatus("FAILED");
            response.setMessage("Invalid action type. Must be 'credit' or 'debit'.");
            response.setAction(request.getAction());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Call PaymentProvider for update
        HttpHeaders headers = new HttpHeaders();
        headers.set("Content-Type", "application/json");
        HttpEntity<PaymentRequest> entity = new HttpEntity<>(request, headers);
        String providerUrl = "http://localhost:6060/transaction/" + request.getCustomerId();
        ResponseEntity<PaymentResponse> providerResponse;
        try {
            providerResponse = restTemplate.exchange(providerUrl, HttpMethod.PUT, entity, PaymentResponse.class);
        } catch (Exception e) {
            PaymentResponse response = new PaymentResponse();
            response.setCustomerId(request.getCustomerId());
            response.setStatus("FAILED");
            response.setMessage("Failed to connect to payment provider: " + e.getMessage());
            response.setAction(request.getAction());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }

        // Update local database
        Payment payment = optionalPayment.get();
        PaymentResponse providerResult = providerResponse.getBody();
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
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{transactionId}")
    public ResponseEntity<String> deletePayment(@PathVariable Long transactionId) {
        Optional<Payment> optionalPayment = paymentRepository.findById(transactionId);
        if (optionalPayment.isPresent()) {
            paymentRepository.delete(optionalPayment.get());
            return ResponseEntity.ok("Payment with transaction ID " + transactionId + " deleted successfully.");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Payment not found.");
    }
}