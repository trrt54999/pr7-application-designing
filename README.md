# Практична робота № 7. Створення проєкту за архітектурою «Порти та адаптери»

## Мета роботи
- Розкласти застосунок на шари та зафіксувати напрямок залежностей.
- Виділити порти в ядрі застосунку та реалізувати адаптери.
- Зібрати застосунок у корені композиції.
- Тестувати сценарії двійниками портів без бази даних та мережі.
- Довести, що ядро не залежить від інфраструктури, автоматичною перевіркою (`ArchUnit`).

---

## Варіант
- **Варіант № 1 — BookPoint:** онлайн-магазин з продажу друкованих та електронних книг.

---

## Хід виконання

### 1
1. Створено структуру з чотирьох пакетів у модулі Maven:
   - `org.application.designing.domain` — доменна модель (`Order`, `OrderItem`, `Money`, `OrderStatus`);
   - `org.application.designing.application` — прикладний шар (`OrderService`);
   - `org.application.designing.data` — доступ до даних (`OrderRepository`, `MemoryOrderRepositoryImpl`);
   - `org.application.designing.presentation` — точка входу (`Main`).
2. Реалізовано наскрізний сценарій оформлення замовлення: `Main` викликає `OrderService.placeOrder(...)`, який створює `Order` та зберігає його через `OrderRepository`.
3. Написано модульні тести домену (`OrderTest`) та сервісу (`OrderServiceTest`).

### 2
1. **Інверсія залежностей:** інтерфейс `OrderRepository` перенесено з `data` в `application`, а також оголошено два зовнішні порти з варіанта в `application`:
   - `PaymentGateway` (`boolean chargeMoney(UUID orderId, Money amount)`);
   - `Notifier` (`void sendMessage(UUID orderId, String message)`).
2. **Адаптери в `data`:**
   - `MemoryOrderRepositoryImpl` реалізує `OrderRepository`;
   - `PaymentGatewayImpl` — емуляція платіжного шлюзу;
   - `NotifierImpl` — емуляція сповіщення клієнта в консоль.

### 3
1. **Другий адаптер сховища:** реалізовано `JsonOrderRepositoryImpl`, який зберігає й відновлює замовлення у файлі `orders.json` через Jackson (`ObjectMapper`) та внутрішній `OrderRecord`, використовуючи `Order.rehydrate(...)`. У `Main` виконано заміну `MemoryOrderRepositoryImpl` на `JsonOrderRepositoryImpl` без змін у `domain` та `application`.
2. **Архітектурний тест (`ArchitectureTest`):** за допомогою `ArchUnit` додано автоматичну перевірку, що:
   - `domain` не залежить від `application`, `data` та `presentation`;
   - `application` не залежить від `data` та `presentation`.
3. **Запит читання (CQRS-lite):** додано пласку модель `OrderSummary` (`id`, `status`, `totalAmount`, `itemCount`) і порт `OrderQueries` із методом `findAll()`. `JsonOrderRepositoryImpl` реалізує `OrderQueries`, читаючи записи напряму в `OrderSummary` без створення агрегатів `Order`.

---

## Результати

### 1. Діаграми залежностей (Mermaid)

<img width="532" height="380" alt="image" src="https://github.com/user-attachments/assets/a813c82c-80a2-44b2-a832-9459ce0ad90f" />

### 2–3 — «Порти та адаптери» (після інверсії залежностей):

<img width="1141" height="531" alt="image" src="https://github.com/user-attachments/assets/ff134e17-5519-42a5-a4da-295317a9311c" />


### Результати запуску тестів та програми

Усі 9 модульних та архітектурних тестів проходять успішно:

<img width="2058" height="1060" alt="image" src="https://github.com/user-attachments/assets/02aad653-d4b6-4c3b-8f57-4b4fe02b5e62" />

---

## Порівняння з шаруватою версією та ціна додаткової абстракції

Порівняно з шаруватою версією змінився напрямок залежностей. Раніше OrderService з пакета application напряму залежав від пакета data, а тепер усі порти (OrderRepository, PaymentGateway, Notifier, OrderQueries) оголошені в application, і вже data залежить від нього,
реалізуючи ці інтерфейси. Завдяки цьому бізнес-логіка не знає, де зберігаються дані (у пам'яті чи в JSON-файлі) і які зовнішні сервіси використовуються, 
а ArchitectureTest автоматично це перевіряє. Сховище вдалося замінити з MemoryOrderRepositoryImpl на JsonOrderRepositoryImpl лише в Main, а сценарії оплати протестувати простими двійниками без мережі та файлів.

За це довелося заплатити більшою кількістю класів та інтерфейсів і додатковим перетворенням даних між Order та OrderRecord. Для простого CRUD-застосунку це було б надлишковим.
---

## Висновки
Під час виконання роботи застосунок було переведено з класичної шаруватої архітектури на архітектуру **«Порти та адаптери»**. Винесено порти в прикладний шар, реалізовано адаптери в шарі даних ( зібрано залежності в корені композиції, додано запит читання за підходом CQRS-lite.

---
