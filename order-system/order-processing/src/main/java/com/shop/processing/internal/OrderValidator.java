package com.shop.processing.internal;

import com.shop.processing.OrderProcessingException;
import com.shop.products.Product;

/**
 * Внутрішня перевірка замовлення. Пакет не експортується з модуля order.processing,
 * тому інші модулі не можуть викликати цей клас напряму — лише через OrderProcessor.
 */
public final class OrderValidator {
    private OrderValidator() {
    }

    public static void validate(Product product) throws OrderProcessingException {
        if (product.getName() == null || product.getName().isBlank()) {
            throw new OrderProcessingException("Замовлення без назви товару");
        }
        if (product.getPrice() <= 0) {
            throw new OrderProcessingException("Некоректна ціна " + product.getPrice() + " для \"" + product.getName() + "\"");
        }
    }
}
