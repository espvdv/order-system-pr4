# order-system — багатопотокова система замовлень (модулі Java)

| Maven-підпроект | Модуль Java | Що експортує | Що приховано |
|---|---|---|---|
| order-products | `order.products` | `com.shop.products` | — |
| order-threads | `order.threads` | `com.shop.threads` | `com.shop.threads.internal` |
| order-storage | `order.storage` | `com.shop.storage` | — |
| order-processing | `order.processing` | `com.shop.processing` | `com.shop.processing.internal` |
| order-app | `order.app` | — (точка входу) | — |

Запуск (з папки `order-system`):

```powershell
mvn install
mvn -f order-app exec:exec
```

Програма запускається на module path (`java --module-path ... --module order.app/com.shop.app.Main`),
тому обмеження `exports`/`requires` перевіряються і під час компіляції, і під час виконання.
