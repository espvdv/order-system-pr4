package com.shop.processing;

/** Помилка обробки замовлення (некоректні дані товару). */
public class OrderProcessingException extends Exception {
    public OrderProcessingException(String message) {
        super(message);
    }
}
