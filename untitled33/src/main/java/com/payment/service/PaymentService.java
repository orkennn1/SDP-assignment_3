package com.payment.service;

import com.payment.adapter.PaymentAdapter;
import com.payment.domain.PaymentRequest;
import com.payment.domain.PaymentResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * Сервис для обработки платежей через различные адаптеры
 * Принципы Clean Code:
 * - Инкапсуляция логики выбора адаптера
 * - Легкость тестирования
 * - Отсутствие дублирования кода
 */
public class PaymentService {

    private final List<PaymentAdapter> paymentAdapters;

    public PaymentService(List<PaymentAdapter> adapters) {
        this.paymentAdapters = new ArrayList<>(adapters);
    }

    /**
     * Обработать платеж через подходящий адаптер
     */
    public PaymentResponse processPayment(PaymentRequest request) {
        PaymentAdapter adapter = findSuitableAdapter(request);

        if (adapter == null) {
            return createNoAdapterResponse(request);
        }

        System.out.println("Используем платежную систему: " + adapter.getProviderName());
        return adapter.processPayment(request);
    }

    private PaymentAdapter findSuitableAdapter(PaymentRequest request) {
        return paymentAdapters.stream()
                .filter(adapter -> adapter.supportsCurrency(request.getCurrency()))
                .findFirst()
                .orElse(null);
    }

    private PaymentResponse createNoAdapterResponse(PaymentRequest request) {
        return new PaymentResponse(
                null,
                request.getPaymentId(),
                request.getAmount(),
                com.payment.domain.PaymentStatus.FAILED,
                "Не найдена платежная система для валюты: " + request.getCurrency(),
                java.time.LocalDateTime.now()
        );
    }

    /**
     * Получить список доступных платежных систем
     */
    public List<String> getAvailableProviders() {
        return paymentAdapters.stream()
                .map(PaymentAdapter::getProviderName)
                .toList();
    }
}