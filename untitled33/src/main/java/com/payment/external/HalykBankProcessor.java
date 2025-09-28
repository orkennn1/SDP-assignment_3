package com.payment.external;

import java.math.BigDecimal;

/**
 * Имитация реального API Halyk Bank
 * Другой несовместимый интерфейс
 */
public class HalykBankProcessor {

    // Другой метод для обработки платежа в Halyk Bank
    public HalykPaymentResponse processHalykPayment(HalykPaymentRequest request) {
        // Имитация обработки платежа
        System.out.println("Обработка платежа через Halyk Bank...");
        System.out.println("Клиент: " + request.getClientEmail() + ", Сумма: " + request.getPaymentValue());

        // Случайный результат для демонстрации
        boolean isSuccess = Math.random() > 0.4;
        String halykReference = "HALYK_REF_" + System.currentTimeMillis();

        return new HalykPaymentResponse(
                halykReference,
                request.getInvoiceNumber(),
                isSuccess ? "APPROVED" : "REJECTED",
                isSuccess ? "OK" : "Transaction failed",
                isSuccess ? 0 : 101
        );
    }

    // Класс запроса для Halyk Bank
    public static class HalykPaymentRequest {
        private final String invoiceNumber;
        private final BigDecimal paymentValue;
        private final String clientEmail;
        private final String paymentDescription;

        public HalykPaymentRequest(String invoiceNumber, BigDecimal paymentValue,
                                   String clientEmail, String paymentDescription) {
            this.invoiceNumber = invoiceNumber;
            this.paymentValue = paymentValue;
            this.clientEmail = clientEmail;
            this.paymentDescription = paymentDescription;
        }

        // Геттеры
        public String getInvoiceNumber() { return invoiceNumber; }
        public BigDecimal getPaymentValue() { return paymentValue; }
        public String getClientEmail() { return clientEmail; }
        public String getPaymentDescription() { return paymentDescription; }
    }

    // Класс ответа для Halyk Bank
    public static class HalykPaymentResponse {
        private final String referenceNumber;
        private final String originalInvoice;
        private final String transactionStatus;
        private final String responseMessage;
        private final int errorCode;

        public HalykPaymentResponse(String referenceNumber, String originalInvoice,
                                    String transactionStatus, String responseMessage, int errorCode) {
            this.referenceNumber = referenceNumber;
            this.originalInvoice = originalInvoice;
            this.transactionStatus = transactionStatus;
            this.responseMessage = responseMessage;
            this.errorCode = errorCode;
        }

        // Геттеры
        public String getReferenceNumber() { return referenceNumber; }
        public String getOriginalInvoice() { return originalInvoice; }
        public String getTransactionStatus() { return transactionStatus; }
        public String getResponseMessage() { return responseMessage; }
        public int getErrorCode() { return errorCode; }

        public boolean isApproved() {
            return "APPROVED".equals(transactionStatus);
        }
    }
}