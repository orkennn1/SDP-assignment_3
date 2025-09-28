package com.payment.domain;

import java.math.BigDecimal;

public class PaymentRequest {
    private final String paymentId;
    private final BigDecimal amount;
    private final String currency;
    private final String customerEmail;
    private final String description;

    public PaymentRequest(String paymentId, BigDecimal amount, String currency,
                          String customerEmail, String description) {
        this.paymentId = paymentId;
        this.amount = amount;
        this.currency = currency;
        this.customerEmail = customerEmail;
        this.description = description;
    }

    // Геттеры
    public String getPaymentId() { return paymentId; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getCustomerEmail() { return customerEmail; }
    public String getDescription() { return description; }
}