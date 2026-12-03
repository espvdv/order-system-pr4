package com.shop.threads;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import com.shop.threads.internal.NamedThreadFactory;

/**
 * Пул потоків для обробки замовлень. Сам ExecutorService назовні не віддається —
 * інші модулі можуть лише передати задачу та завершити роботу пулу.
 */
public class ThreadManager implements AutoCloseable {
    private final ExecutorService executor;
    private final int threads;

    public ThreadManager(int threads) {
        if (threads < 1) {
            throw new IllegalArgumentException("Кількість потоків має бути не менше 1, отримано: " + threads);
        }
        this.threads = threads;
        this.executor = Executors.newFixedThreadPool(threads, new NamedThreadFactory("order-worker"));
    }

    public <R> Future<R> submit(Callable<R> task) {
        return executor.submit(task);
    }

    public int getThreads() {
        return threads;
    }

    /** Чекає завершення всіх задач (до 10 с) і зупиняє пул. */
    @Override
    public void close() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
