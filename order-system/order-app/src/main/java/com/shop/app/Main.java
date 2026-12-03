package com.shop.app;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Future;

import com.github.javafaker.Faker;
import com.shop.processing.OrderProcessor;
import com.shop.products.Clothing;
import com.shop.products.Electronics;
import com.shop.products.Product;
import com.shop.storage.OrderRepository;
import com.shop.storage.OrderStorageException;
import com.shop.threads.ThreadManager;

public class Main {
    private static final String[] SIZES = {"XS", "S", "M", "L", "XL"};

    public static void main(String[] args) throws InterruptedException {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        int threads = args.length > 0 ? Integer.parseInt(args[0]) : 3;
        Faker faker = new Faker(new Locale("uk"));

        // ===== 1. Створення замовлень: Lombok Builder + JavaFaker =====
        OrderRepository<Product> repository = new OrderRepository<>();
        for (int i = 0; i < 4; i++) {
            repository.add(Electronics.builder()
                    .name(faker.commerce().productName())
                    .model(faker.app().name() + " " + faker.number().numberBetween(100, 999))
                    .warrantyMonths(faker.number().numberBetween(6, 36))
                    .price(faker.number().randomDouble(2, 1500, 40000))
                    .build());
            repository.add(Clothing.builder()
                    .name(faker.commerce().productName())
                    .size(SIZES[faker.number().numberBetween(0, SIZES.length)])
                    .color(faker.color().name())
                    .price(faker.number().randomDouble(2, 200, 3000))
                    .build());
        }
        // некоректне замовлення — буде відхилене під час обробки
        repository.add(Electronics.builder().name("Брак").model("X-0").price(-10).build());

        System.out.println("Замовлень у сховищі: " + repository.size());
        System.out.println("Приклад замовлення: " + repository.getAll().get(0));

        // ===== 2. Лямбда-вирази: фільтрація замовлень за типом =====
        List<Electronics> electronics = repository.findByType(Electronics.class);
        List<Clothing> clothing = repository.findByType(Clothing.class);
        System.out.println("Електроніка: " + electronics.size() + ", одяг: " + clothing.size());
        List<Product> expensive = repository.find(p -> p.getPrice() > 10_000);
        System.out.println("Дорожче 10 000: " + expensive.size());

        // ===== 3. Обробка виключень при роботі з узагальненими типами =====
        try {
            Clothing wrong = repository.get(0, Clothing.class); // перше замовлення — електроніка
            System.out.println(wrong);
        } catch (OrderStorageException e) {
            System.out.println("Очікувана помилка типу: " + e.getMessage());
        }

        // ===== 4. Лямбда Runnable в окремому потоці + посилання на метод у forEach =====
        List<Electronics> firstOrders = electronics.subList(0, 2);
        Runnable orderTask = () -> firstOrders.forEach(OrderProcessor::processOrder);
        Thread orderThread = new Thread(orderTask, "order-thread");
        System.out.println();
        orderThread.start();
        orderThread.join();

        // ===== 5. Багатопотокова обробка через пул: посилання на методи =====
        System.out.println("\nОбробка у " + threads + " потоках (знижка 10% на електроніку):");
        try (ThreadManager threadManager = new ThreadManager(threads)) {
            OrderProcessor<Product> processor = new OrderProcessor<>(threadManager);

            List<Future<Double>> electronicsTasks = processor.processAll(
                    repository.getAll(),
                    Electronics.class::isInstance,      // посилання на метод як фільтр
                    OrderProcessor::applyDiscount);     // посилання на статичний метод
            List<Future<Double>> clothingTasks = processor.processAll(
                    repository.getAll(),
                    p -> p instanceof Clothing,          // лямбда як фільтр
                    OrderProcessor::noDiscount);

            double total = processor.awaitTotal(electronicsTasks) + processor.awaitTotal(clothingTasks);
            System.out.printf("%nОброблено: %d, відхилено: %d, сума до сплати: %.2f грн%n",
                    processor.getProcessedCount(), processor.getFailedCount(), total);
        }

        // ===== 6. Контроль доступу між модулями =====
        printModuleInfo(OrderProcessor.class.getModule(), "com.shop.processing.internal");
        printModuleInfo(ThreadManager.class.getModule(), "com.shop.threads.internal");
    }

    private static void printModuleInfo(Module module, String hiddenPackage) {
        System.out.println("\nМодуль " + module.getName()
                + ": пакети " + module.getPackages()
                + ", експортує " + module.getDescriptor().exports());
        System.out.println("  " + hiddenPackage + " доступний для order.app? "
                + module.isExported(hiddenPackage, Main.class.getModule()));
    }
}
