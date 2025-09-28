package com.payment;

import com.payment.adapter.HalykBankAdapter;
import com.payment.adapter.KaspiBankAdapter;
import com.payment.adapter.PaymentAdapter;
import com.payment.domain.PaymentRequest;
import com.payment.external.HalykBankProcessor;
import com.payment.external.KaspiBankProcessor;
import com.payment.service.PaymentService;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * Демонстрация работы паттерна Адаптер с казахстанскими банками
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("=== Демонстрация платежной системы с адаптерами ===\n");

        // Создаем процессоры (имитация внешних библиотек)
        KaspiBankProcessor kaspiProcessor = new KaspiBankProcessor();
        HalykBankProcessor halykProcessor = new HalykBankProcessor();

        // Создаем адаптеры
        PaymentAdapter kaspiAdapter = new KaspiBankAdapter(kaspiProcessor, "MERCHANT_KZ_001");
        PaymentAdapter halykAdapter = new HalykBankAdapter(halykProcessor);

        // Создаем сервис платежей
        PaymentService paymentService = new PaymentService(Arrays.asList(kaspiAdapter, halykAdapter));

        // Демонстрация доступных провайдеров
        System.out.println("Доступные платежные системы: " + paymentService.getAvailableProviders());
        System.out.println();

        // Тестовые платежи
        demonstratePayment(paymentService, "ORD_001", new BigDecimal("5000.00"), "KZT", "client@example.kz", "Оплата товара");
        demonstratePayment(paymentService, "ORD_002", new BigDecimal("150.00"), "KZT", "user@test.kz", "Оплата услуги");
        demonstratePayment(paymentService, "ORD_003", new BigDecimal("100.00"), "USD", "international@client.com", "Международный платеж");
        demonstratePayment(paymentService, "ORD_004", new BigDecimal("50.00"), "KZT", "invalid-email", "Неверный email");
        demonstratePayment(paymentService, "ORD_005", new BigDecimal("10000.00"), "EUR", "europe@client.com", "Платеж в евро");
    }

    private static void demonstratePayment(PaymentService service, String paymentId,
                                           BigDecimal amount, String currency,
                                           String email, String description) {
        System.out.println("--- Обработка платежа " + paymentId + " ---");

        PaymentRequest request = new PaymentRequest(paymentId, amount, currency, email, description);
        System.out.println("Данные платежа: " + amount + " " + currency + " для " + email);

        var response = service.processPayment(request);

        System.out.println("Результат: " + response.getStatus());
        System.out.println("Транзакция: " + response.getTransactionId());
        System.out.println("Сообщение: " + response.getMessage());
        System.out.println("Время: " + response.getTimestamp());
        System.out.println();
    }
}