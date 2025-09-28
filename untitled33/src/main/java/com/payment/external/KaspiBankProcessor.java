package com.payment.external;

import java.math.BigDecimal;

/**
 * Имитация реального API Kaspi Bank
 * Предполагаем, что этот код мы не можем менять (внешняя библиотека)
 */
public class KaspiBankProcessor {

    // Метод для создания платежа в системе Kaspi (несовместимый интерфейс)
    public KaspiPaymentResult createKaspiPayment(String merchantId,
                                                 String orderId,
                                                 BigDecimal totalAmount,
                                                 String customerEmail) {
        // Имитация обработки платежа
        System.out.println("Обработка платежа через Kaspi Bank...");
        System.out.println("Мерчант: " + merchantId + ", Сумма: " + totalAmount);

        // Случайный результат для демонстрации
        boolean isSuccess = Math.random() > 0.3;
        String kaspiTransactionId = "KASPI_" + System.currentTimeMillis();

        return new KaspiPaymentResult(
                kaspiTransactionId,
                orderId,
                isSuccess ? "COMPLETED" : "DECLINED",
                isSuccess ? "Платеж успешно обработан" : "Недостаточно средств"
        );
    }

    // Внутренний класс результата для Kaspi
    public static class KaspiPaymentResult {
        private final String transactionId;
        private final String orderId;
        private final String status;
        private final String reason;

        public KaspiPaymentResult(String transactionId, String orderId, String status, String reason) {
            this.transactionId = transactionId;
            this.orderId = orderId;
            this.status = status;
            this.reason = reason;
        }

        public String getTransactionId() { return transactionId; }
        public String getOrderId() { return orderId; }
        public String getStatus() { return status; }
        public String getReason() { return reason; }

        public boolean isSuccessful() {
            return "COMPLETED".equals(status);
        }
    }
}