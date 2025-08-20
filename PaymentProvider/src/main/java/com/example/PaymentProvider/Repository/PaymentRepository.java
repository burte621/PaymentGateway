package com.example.PaymentProvider.Repository;

import com.example.PaymentProvider.Model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByCustomerId(String customerId);
}