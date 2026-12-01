package com.banking.app.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Transaction {
    private UUID transactionId;
    private String transactionType;
    private BigDecimal amount;
    private UUID srcAccountId;
    private UUID destAccountId;
    private BigDecimal srcBalanceAfter;   
    private BigDecimal destBalanceAfter; 
    private UUID initiatedByCustomerId;
    private UUID initiatedByEmployeeId;
    private LocalDateTime createdAt;
    
    public UUID getTransactionId() {
        return transactionId;
    }
    public void setTransactionId(UUID transactionId) {
        this.transactionId = transactionId;
    }
    public String getTransactionType() {
        return transactionType;
    }
    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }
    public BigDecimal getAmount() {
        return amount;
    }
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    public UUID getSrcAccountId() {
        return srcAccountId;
    }
    public void setSrcAccountId(UUID srcAccountId) {
        this.srcAccountId = srcAccountId;
    }
    public UUID getDestAccountId() {
        return destAccountId;
    }
    public void setDestAccountId(UUID destAccountId) {
        this.destAccountId = destAccountId;
    }
    public BigDecimal getSrcBalanceAfter() {
        return srcBalanceAfter;
    }
    public void setSrcBalanceAfter(BigDecimal srcBalanceAfter) {
        this.srcBalanceAfter = srcBalanceAfter;
    }
    public BigDecimal getDestBalanceAfter() {
        return destBalanceAfter;
    }
    public void setDestBalanceAfter(BigDecimal destBalanceAfter) {
        this.destBalanceAfter = destBalanceAfter;
    }
    public UUID getInitiatedByCustomerId() {
        return initiatedByCustomerId;
    }
    public void setInitiatedByCustomerId(UUID initiatedByCustomerId) {
        this.initiatedByCustomerId = initiatedByCustomerId;
    }
    public UUID getInitiatedByEmployeeId() {
        return initiatedByEmployeeId;
    }
    public void setInitiatedByEmployeeId(UUID initiatedByEmployeeId) {
        this.initiatedByEmployeeId = initiatedByEmployeeId;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }


}
