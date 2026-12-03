package com.shop.storage;

/** Помилка роботи зі сховищем (некоректний індекс, невідповідний тип замовлення). */
public class OrderStorageException extends RuntimeException {
    public OrderStorageException(String message) {
        super(message);
    }

    public OrderStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
