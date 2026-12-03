/**
 * Модуль моделей товарів. Lombok потрібен лише під час компіляції (requires static).
 */
module order.products {
    requires static lombok;

    exports com.shop.products;
}
