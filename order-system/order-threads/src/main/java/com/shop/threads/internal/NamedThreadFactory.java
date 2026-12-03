package com.shop.threads.internal;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Внутрішній клас модуля order.threads: дає потокам зрозумілі імена.
 * Пакет не експортується в module-info.java, тому з інших модулів цей клас не видно.
 */
public class NamedThreadFactory implements ThreadFactory {
    private final String prefix;
    private final AtomicInteger counter = new AtomicInteger();

    public NamedThreadFactory(String prefix) {
        this.prefix = prefix;
    }

    @Override
    public Thread newThread(Runnable task) {
        return new Thread(task, prefix + "-" + counter.incrementAndGet());
    }
}
