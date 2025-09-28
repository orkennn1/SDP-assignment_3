package com.payment.adapter;

import com.payment.domain.PaymentRequest;
import com.payment.domain.PaymentResponse;
import com.payment.domain.PaymentStatus;
import com.payment.external.HalykBankProcessor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Адаптер для Halyk Bank
 * Принципы Clean Code:
 * - Разделение ответственности
 * - Понятные названия переменных
 * - Последовательность операций
 */
public class HalykBankAdapter implements PaymentAdapter {

    private final HalykBankProcessor halykProcessor;

    public HalykBankAdapter(HalykBankProcessor halykProcessor) {
        this.halykProcessor = halykProcessor;
    }

    @Override
    public PaymentResponse processPayment(PaymentRequest request) {
        try {
            validateRequestForHalyk(request);

            HalykBankProcessor.HalykPaymentRequest halykRequest = createHalykRequest(request);
            HalykBankProcessor.HalykPaymentResponse result = halykProcessor.processHalykPayment(halykRequest);

            return convertToStandardResponse(result, request.getAmount());

        } catch (IllegalArgumentException e) {
            return createFailedResponse(request.getPaymentId(), request.getAmount(),
                    "Ошибка валидации: " + e.getMessage());
        } catch (Exception e) {
            return createFailedResponse(request.getPaymentId(), request.getAmount(),
                    "Системная ошибка Halyk Bank: " + e.getMessage());
        }
    }

    private void validateRequestForHalyk(PaymentRequest request) {
        if (request.getAmount().compareTo(new BigDecimal("100")) < 0) {
            throw new IllegalArgumentException("Минимальная сумма платежа 100 KZT");
        }
        if (request.getCustomerEmail() == null || !request.getCustomerEmail().contains("@")) {
            throw new IllegalArgumentException("Требуется валидный email адрес");
        }
    }

    private HalykBankProcessor.HalykPaymentRequest createHalykRequest(PaymentRequest request) {
        return new HalykBankProcessor.HalykPaymentRequest(
                request.getPaymentId(),
                request.getAmount(),
                request.getCustomerEmail(),
                request.getDescription()
        );
    }

    private PaymentResponse convertToStandardResponse(HalykBankProcessor.HalykPaymentResponse result,
                                                      BigDecimal amount) {
        PaymentStatus status = result.isApproved() ? PaymentStatus.SUCCESS : PaymentStatus.FAILED;
        String message = buildResponseMessage(result);

        return new PaymentResponse(
                result.getReferenceNumber(),
                result.getOriginalInvoice(),
                amount,
                status,
                message,
                LocalDateTime.now()
        );
    }

    private String buildResponseMessage(HalykBankProcessor.HalykPaymentResponse result) {
        if (result.isApproved()) {
            return "Платеж одобрен Halyk Bank";
        } else {
            return String.format("Отклонено Halyk Bank: %s (код ошибки: %d)",
                    result.getResponseMessage(), result.getErrorCode());
        }
    }

    private PaymentResponse createFailedResponse(String paymentId, BigDecimal amount, String errorMessage) {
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
        return "KZT".equalsIgnoreCase(currency);
    }

    @Override
    public String getProviderName() {
        return "Halyk Bank";
    }
}