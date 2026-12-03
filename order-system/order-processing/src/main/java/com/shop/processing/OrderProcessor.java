package com.shop.processing;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

import com.shop.processing.internal.OrderValidator;
import com.shop.products.Product;
import com.shop.threads.ThreadManager;

/**
 * Багатопотокова обробка замовлень. T extends Product — процесор працює лише з товарами.
 */
public class OrderProcessor<T extends Product> {
    private final ThreadManager threadManager;
    private final AtomicInteger processed = new AtomicInteger();
    private final AtomicInteger failed = new AtomicInteger();

    public OrderProcessor(ThreadManager threadManager) {
        this.threadManager = threadManager;
    }

    /**
     * Відбирає замовлення умовою {@code filter} (лямбда) і обробляє кожне в окремій задачі пулу,
     * рахуючи підсумкову ціну функцією {@code pricing} (зручно передавати посилання на метод).
     */
    public List<Future<Double>> processAll(List<? extends T> orders,
                                           Predicate<? super T> filter,
                                           ToDoubleFunction<? super T> pricing) {
        return orders.stream()
                .filter(filter)
                .map(order -> threadManager.submit(() -> processSingle(order, pricing)))
                .toList();
    }

    /** Чекає всі задачі й повертає суму успішно оброблених замовлень. */
    public double awaitTotal(List<Future<Double>> futures) throws InterruptedException {
        double total = 0;
        for (Future<Double> future : futures) {
            try {
                total += future.get();
            } catch (ExecutionException e) {
                // помилка всередині потоку приходить загорнутою в ExecutionException
                System.err.println("Задача завершилась з помилкою: " + e.getCause().getMessage());
            }
        }
        return total;
    }

    private double processSingle(T order, ToDoubleFunction<? super T> pricing) {
        String thread = Thread.currentThread().getName();
        try {
            OrderValidator.validate(order);
            double finalPrice = pricing.applyAsDouble(order);
            processed.incrementAndGet();
            log(String.format("[%s] %-11s | %-36s | %9.2f -> %9.2f",
                    thread, order.getCategory(), order.getName(), order.getPrice(), finalPrice));
            return finalPrice;
        } catch (OrderProcessingException e) {
            failed.incrementAndGet();
            log(String.format("[%s] ПОМИЛКА: %s", thread, e.getMessage()));
            return 0;
        }
    }

    /** synchronized — щоб рядки з різних потоків не перемішувались у консолі. */
    private static synchronized void log(String line) {
        System.out.println(line);
    }

    public int getProcessedCount() {
        return processed.get();
    }

    public int getFailedCount() {
        return failed.get();
    }

    /**
     * Обробка одного замовлення в поточному потоці. Узагальнений метод (T extends Product),
     * зручний для передачі як посилання на метод: orders.forEach(OrderProcessor::processOrder).
     */
    public static <T extends Product> void processOrder(T order) {
        log(String.format("[%s] Обробка замовлення: %s (%s)",
                Thread.currentThread().getName(), order.getName(), order.getCategory()));
    }

    // ===== Стратегії ціноутворення для передачі як посилання на методи =====

    public static double applyDiscount(Product product) {
        return product.getPrice() * 0.9;
    }

    public static double noDiscount(Product product) {
        return product.getPrice();
    }
}
