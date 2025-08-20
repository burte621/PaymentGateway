package com.example.PaymentProvider.Controller;

import com.example.PaymentProvider.Model.Payment;
import com.example.PaymentProvider.Model.PaymentRequest;
import com.example.PaymentProvider.Model.PaymentResponse;
import com.example.PaymentProvider.Repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/transaction")
public class PaymentController {

    private final Random random = new Random();

    @Autowired
    private PaymentRepository paymentRepository;

    @PostMapping
    public ResponseEntity<PaymentResponse> processPayment(@RequestBody PaymentRequest request) {
        // Simulate random connection failure (30% chance)
        if (random.nextInt(10) < 3) {
            PaymentResponse response = new PaymentResponse();
            response.setStatus("FAILED");
            response.setMessage("Error connecting to payment provider.");
            response.setCustomerId(request.getCustomerId());
            response.setAction(request.getAction());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }

        // Create Payment entity
        Payment payment = new Payment();
        payment.setCustomerId(request.getCustomerId());
        payment.setAmount(request.getAmount());
        payment.setAction(request.getAction());

        // Process payment
        if (request.getAmount() != null && request.getAmount() > 0) {
            if ("credit".equalsIgnoreCase(request.getAction()) || "debit".equalsIgnoreCase(request.getAction())) {
                payment.setStatus("SUCCESS");
                payment.setMessage("Transaction of customer approved for " + request.getAction().toLowerCase());
            } else {
                payment.setStatus("FAILED");
                payment.setMessage("Invalid action type. Must be 'credit' or 'debit'.");
            }
        } else {
            payment.setStatus("FAILED");
            payment.setMessage("Transaction declined due to invalid amount");
        }

        // Save to database
        Payment savedPayment = paymentRepository.save(payment);

        // Map to PaymentResponse
        PaymentResponse response = new PaymentResponse();
        response.setStatus(savedPayment.getStatus());
        response.setMessage(savedPayment.getMessage());
        response.setCustomerId(savedPayment.getCustomerId());
        response.setTransactionId(savedPayment.getTransactionId());
        response.setAction(savedPayment.getAction());

        return ResponseEntity.ok(response);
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

    @GetMapping("/{customerId}")
    public ResponseEntity<PaymentResponse> getPayment(@PathVariable String customerId) {
        Optional<Payment> payment = paymentRepository.findByCustomerId(customerId);
        if (payment.isPresent()) {
            PaymentResponse response = new PaymentResponse();
            response.setStatus(payment.get().getStatus());
            response.setMessage(payment.get().getMessage());
            response.setCustomerId(payment.get().getCustomerId());
            response.setTransactionId(payment.get().getTransactionId());
            response.setAction(payment.get().getAction());
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
    }

    @PutMapping("/{customerId}")
    public ResponseEntity<PaymentResponse> updatePayment(@PathVariable String customerId, @RequestBody PaymentRequest request) {
        Optional<Payment> optionalPayment = paymentRepository.findByCustomerId(customerId);
        if (optionalPayment.isPresent()) {
            Payment payment = optionalPayment.get();
            payment.setAmount(request.getAmount());
            payment.setAction(request.getAction());
            if (request.getAmount() != null && request.getAmount() > 0) {
                if ("credit".equalsIgnoreCase(request.getAction()) || "debit".equalsIgnoreCase(request.getAction())) {
                    payment.setStatus("SUCCESS");
                    payment.setMessage("Transaction updated for " + request.getAction().toLowerCase());
                } else {
                    payment.setStatus("FAILED");
                    payment.setMessage("Invalid action type. Must be 'credit' or 'debit'.");
                }
            } else {
                payment.setStatus("FAILED");
                payment.setMessage("Invalid payment amount");
            }
            Payment savedPayment = paymentRepository.save(payment);

            PaymentResponse response = new PaymentResponse();
            response.setStatus(savedPayment.getStatus());
            response.setMessage(savedPayment.getMessage());
            response.setCustomerId(savedPayment.getCustomerId());
            response.setTransactionId(savedPayment.getTransactionId());
            response.setAction(savedPayment.getAction());
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
    }

    @DeleteMapping("/{customerId}")
    public ResponseEntity<String> deletePayment(@PathVariable String customerId) {
        Optional<Payment> optionalPayment = paymentRepository.findByCustomerId(customerId);
        if (optionalPayment.isPresent()) {
            paymentRepository.delete(optionalPayment.get());
            return ResponseEntity.ok("Payment with customer ID " + customerId + " deleted successfully.");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Payment not found.");
    }
}