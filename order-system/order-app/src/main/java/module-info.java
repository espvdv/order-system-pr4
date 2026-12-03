/**
 * Головний модуль програми. order.products і order.threads приходять транзитивно
 * через order.storage / order.processing. javafaker — автоматичний модуль (jar без module-info).
 */
module order.app {
    requires order.storage;
    requires order.processing;
    requires javafaker;
    // snakeyaml (залежність javafaker, автоматичний модуль) використовує java.sql.Date,
    // але сам не оголошує цю залежність — додаємо модуль java.sql у граф явно
    requires java.sql;
}
