package com.example.PaymentProvider.Model;

public class PaymentRequest {
    private String customerId;
    private Double amount;
    private String action;

    // Getters and Setters
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
}