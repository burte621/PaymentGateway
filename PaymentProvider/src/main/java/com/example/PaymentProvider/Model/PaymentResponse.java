package com.example.PaymentProvider.Model;

public class PaymentResponse {
    private String status;
    private String message;
    private String customerId;
    private Long transactionId;
    private String action;

    // Getters and Setters
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }
    public String getCustomerId() {
        return customerId;
    }
    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }
    public Long getTransactionId()
    {
        return transactionId; }
    public void setTransactionId(Long transactionId) {
        this.transactionId = transactionId;
    }
    public String getAction() {
        return action; }
    public void setAction(String action) {
        this.action = action;
    }
}