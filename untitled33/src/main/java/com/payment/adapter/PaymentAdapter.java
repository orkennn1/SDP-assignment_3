package com.payment.adapter;

import com.payment.domain.PaymentRequest;
import com.payment.domain.PaymentResponse;

/**
 * Единый интерфейс для всех платежных адаптеров
 * Принцип: зависимость от абстракций, а не от реализаций
 */
public interface PaymentAdapter {

    /**
     * Обработать платеж
     * @param request данные платежа
     * @return результат обработки
     */
    PaymentResponse processPayment(PaymentRequest request);

    /**
     * Поддерживает ли адаптер указанную валюту
     * @param currency код валюты
     * @return true если поддерживается
     */
    boolean supportsCurrency(String currency);

    /**
     * Получить название платежной системы
     * @return название системы
     */
    String getProviderName();
}