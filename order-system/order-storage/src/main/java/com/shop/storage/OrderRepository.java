package com.shop.storage;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

import com.shop.products.Product;

/**
 * Потокобезпечне сховище замовлень. Узагальнення обмежене: T extends Product,
 * тому зберігати можна лише товари (Product або його підтипи).
 */
public class OrderRepository<T extends Product> {
    private final List<T> orders = new CopyOnWriteArrayList<>();

    public void add(T order) {
        if (order == null) {
            throw new OrderStorageException("Не можна зберегти порожнє замовлення (null)");
        }
        orders.add(order);
    }

    public List<T> getAll() {
        return List.copyOf(orders);
    }

    public int size() {
        return orders.size();
    }

    /** Фільтрація замовлень довільною умовою (лямбда-вираз). */
    public List<T> find(Predicate<? super T> condition) {
        return orders.stream().filter(condition).toList();
    }

    /** Усі замовлення заданого підтипу, наприклад findByType(Electronics.class). */
    public <E extends T> List<E> findByType(Class<E> type) {
        return orders.stream()
                .filter(type::isInstance)
                .map(type::cast)
                .toList();
    }

    /**
     * Замовлення за індексом з перевіркою типу. Через стирання типів (type erasure)
     * неправильне приведення узагальненого типу виявиться лише під час виконання,
     * тому ClassCastException перехоплюється і перетворюється на зрозуміле виключення.
     */
    public <E extends T> E get(int index, Class<E> type) {
        if (index < 0 || index >= orders.size()) {
            throw new OrderStorageException("Немає замовлення з індексом " + index + " (усього " + orders.size() + ")");
        }
        T order = orders.get(index);
        try {
            return type.cast(order);
        } catch (ClassCastException e) {
            throw new OrderStorageException("Замовлення #" + index + " має тип "
                    + order.getClass().getSimpleName() + ", а не " + type.getSimpleName(), e);
        }
    }
}
