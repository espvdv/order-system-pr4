/**
 * Модуль зберігання замовлень. requires transitive: хто використовує order.storage,
 * автоматично бачить і типи товарів з order.products (вони є в його API).
 */
module order.storage {
    requires transitive order.products;

    exports com.shop.storage;
}
