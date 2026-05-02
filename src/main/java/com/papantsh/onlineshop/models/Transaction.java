package com.papantsh.onlineshop.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {
    private int id;
    private int paymentId;
    private String action; // charge, refund, capture
    private BigDecimal amount;
    private String status;
    private String gatewayTransactionId;
    private String responseData;
    private LocalDateTime createdAt;
    
    // Constructor, getters, and setters
    public Transaction() {}
    
    public Transaction(int paymentId, String action, BigDecimal amount) {
        this.paymentId = paymentId;
        this.action = action;
        this.amount = amount;
        this.createdAt = LocalDateTime.now();
        this.status = "pending";
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getPaymentId() { return paymentId; }
    public void setPaymentId(int paymentId) { this.paymentId = paymentId; }
    
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getGatewayTransactionId() { return gatewayTransactionId; }
    public void setGatewayTransactionId(String gatewayTransactionId) { this.gatewayTransactionId = gatewayTransactionId; }
    
    public String getResponseData() { return responseData; }
    public void setResponseData(String responseData) { this.responseData = responseData; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}