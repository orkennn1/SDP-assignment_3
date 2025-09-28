package com.payment.adapter;

import com.payment.domain.PaymentRequest;
import com.payment.domain.PaymentResponse;
import com.payment.domain.PaymentStatus;
import com.payment.external.KaspiBankProcessor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Адаптер для Kaspi Bank
 * Принципы Clean Code:
 * - Маленькие методы с одной ответственностью
 * - Понятные названия методов
 * - Обработка ошибок
 */
public class KaspiBankAdapter implements PaymentAdapter {

    private final KaspiBankProcessor kaspiProcessor;
    private final String merchantId;

    public KaspiBankAdapter(KaspiBankProcessor kaspiProcessor, String merchantId) {
        this.kaspiProcessor = kaspiProcessor;
        this.merchantId = merchantId;
    }

    @Override
    public PaymentResponse processPayment(PaymentRequest request) {
        try {
            validatePaymentRequest(request);

            KaspiBankProcessor.KaspiPaymentResult result = kaspiProcessor.createKaspiPayment(
                    merchantId,
                    request.getPaymentId(),
                    request.getAmount(),
                    request.getCustomerEmail()
            );

            return mapToPaymentResponse(result, request.getAmount());

        } catch (IllegalArgumentException e) {
            return createErrorResponse(request.getPaymentId(), request.getAmount(),
                    "Неверные данные платежа: " + e.getMessage());
        } catch (Exception e) {
            return createErrorResponse(request.getPaymentId(), request.getAmount(),
                    "Ошибка соединения с Kaspi Bank: " + e.getMessage());
        }
    }

    private void validatePaymentRequest(PaymentRequest request) {
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма платежа должна быть положительной");
        }
        if (request.getPaymentId() == null || request.getPaymentId().trim().isEmpty()) {
            throw new IllegalArgumentException("ID платежа обязателен");
        }
    }

    private PaymentResponse mapToPaymentResponse(KaspiBankProcessor.KaspiPaymentResult result,
                                                 BigDecimal amount) {
        PaymentStatus status = result.isSuccessful() ? PaymentStatus.SUCCESS : PaymentStatus.FAILED;
        String message = result.getReason();

        return new PaymentResponse(
                result.getTransactionId(),
                result.getOrderId(),
                amount,
                status,
                message,
                LocalDateTime.now()
        );
    }

    private PaymentResponse createErrorResponse(String paymentId, BigDecimal amount, String errorMessage) {
        return new PaymentResponse(
                null,
                paymentId,
                amount,
                PaymentStatus.FAILED,
                errorMessage,
                LocalDateTime.now()
        );
    }

    @Override
    public boolean supportsCurrency(String currency) {
        return "KZT".equalsIgnoreCase(currency) || "USD".equalsIgnoreCase(currency);
    }

    @Override
    public String getProviderName() {
        return "Kaspi Bank";
    }
}