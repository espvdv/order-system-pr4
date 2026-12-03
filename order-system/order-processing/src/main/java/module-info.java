/**
 * Модуль обробки замовлень. Експортується лише публічний API (com.shop.processing);
 * перевірка замовлень (com.shop.processing.internal) прихована від інших модулів.
 */
module order.processing {
    requires transitive order.products;
    requires transitive order.threads;

    exports com.shop.processing;
}
