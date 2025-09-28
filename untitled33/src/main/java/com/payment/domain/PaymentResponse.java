package com.payment.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentResponse {
    private final String transactionId;
    private final String paymentId;
    private final BigDecimal amount;
    private final PaymentStatus status;
    private final String message;
    private final LocalDateTime timestamp;

    public PaymentResponse(String transactionId, String paymentId, BigDecimal amount,
                           PaymentStatus status, String message, LocalDateTime timestamp) {
        this.transactionId = transactionId;
        this.paymentId = paymentId;
        this.amount = amount;
        this.status = status;
        this.message = message;
        this.timestamp = timestamp;
    }


    public String getTransactionId() { return transactionId; }
    public String getPaymentId() { return paymentId; }
    public BigDecimal getAmount() { return amount; }
    public PaymentStatus getStatus() { return status; }
    public String getMessage() { return message; }
    public LocalDateTime getTimestamp() { return timestamp; }

    public boolean isSuccess() {
        return status == PaymentStatus.SUCCESS;
    }
}