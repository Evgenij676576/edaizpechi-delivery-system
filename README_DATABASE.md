# База данных "ЕДА ИЗ ПЕЧИ"

## Описание

Полная структура базы данных для системы автоматизации доставки готовой еды согласно техническому заданию.

## Структура базы данных (15 таблиц)

### 1. Clients (Клиенты)
Хранит информацию о зарегистрированных клиентах.

**Поля:**
- `client_id` (INT) - уникальный код клиента
- `family` (VARCHAR) - фамилия
- `name` (VARCHAR) - имя
- `phone` (VARCHAR) - телефон
- `address` (VARCHAR) - адрес доставки
- `email` (VARCHAR) - электронная почта
- `registration_date` (DATE) - дата регистрации

### 2. Menu (Меню)
Каталог доступных блюд.

**Поля:**
- `dish_id` (INT) - код блюда
- `dish_name` (VARCHAR) - название
- `category` (VARCHAR) - категория (пицца, напитки и т.д.)
- `price` (DECIMAL) - цена
- `description` (TEXT) - описание
- `available` (BOOLEAN) - доступность

### 3. Orders (Заказы)
Основная информация о заказах.

**Поля:**
- `order_id` (INT) - номер заказа
- `client_id` (INT) - ссылка на клиента
- `order_date` (DATETIME) - дата и время
- `total_amount` (DECIMAL) - общая сумма
- `status` (VARCHAR) - статус (принят, готовится, в доставке, выполнен, отменен)
- `delivery_address` (VARCHAR) - адрес доставки
- `payment_method` (VARCHAR) - способ оплаты
- `payment_status` (VARCHAR) - статус оплаты

### 4. Order_Details (Состав заказа)
Детализация заказа по блюдам.

**Поля:**
- `order_detail_id` (INT) - уникальный код
- `order_id` (INT) - ссылка на заказ
- `dish_id` (INT) - ссылка на блюдо
- `quantity` (INT) - количество
- `price_at_order` (DECIMAL) - цена на момент заказа

### 5. Couriers (Курьеры)
Информация о курьерах.

**Поля:**
- `courier_id` (INT) - код курьера
- `family` (VARCHAR) - фамилия
- `name` (VARCHAR) - имя
- `phone` (VARCHAR) - телефон
- `vehicle_type` (VARCHAR) - тип транспорта
- `status` (VARCHAR) - статус (свободен, занят, не в смене)

### 6. Delivery (Доставка)
Информация о доставке заказов.

**Поля:**
- `delivery_id` (INT) - код доставки
- `order_id` (INT) - ссылка на заказ
- `courier_id` (INT) - ссылка на курьера
- `delivery_start` (DATETIME) - время начала
- `delivery_end` (DATETIME) - время завершения
- `delivery_status` (VARCHAR) - статус доставки

### 7. Restaurants (Рестораны/Точки приготовления)
Точки приготовления еды.

**Поля:**
- `restaurant_id` (INT) - код
- `name` (VARCHAR) - название
- `address` (VARCHAR) - адрес
- `city` (VARCHAR) - город
- `phone` (VARCHAR) - телефон

### 8. Cooking (Приготовление)
Процесс приготовления заказов.

**Поля:**
- `cooking_id` (INT) - код
- `order_id` (INT) - ссылка на заказ
- `restaurant_id` (INT) - ссылка на ресторан
- `start_time` (DATETIME) - начало
- `end_time` (DATETIME) - окончание
- `cook_status` (VARCHAR) - статус готовки

### 9. Reviews (Отзывы)
Отзывы клиентов о заказах.

**Поля:**
- `review_id` (INT) - код
- `order_id` (INT) - ссылка на заказ
- `rating` (INT) - оценка (1-5)
- `comment` (TEXT) - комментарий
- `review_date` (DATE) - дата

### 10. Promotions (Акции)
Промокоды и акции.

**Поля:**
- `promo_id` (INT) - код
- `promo_code` (VARCHAR) - промокод
- `discount_percent` (INT) - процент скидки
- `valid_from` (DATE) - начало действия
- `valid_to` (DATE) - окончание
- `min_order_amount` (DECIMAL) - минимальная сумма заказа

### 11. Cart (Корзина)
Корзина покупок клиентов.

**Поля:**
- `cart_id` (INT) - код записи
- `client_id` (INT) - ссылка на клиента
- `dish_id` (INT) - ссылка на блюдо
- `quantity` (INT) - количество
- `added_at` (DATETIME) - время добавления

### 12. Favorites (Избранное)
Избранные блюда клиентов.

**Поля:**
- `favorite_id` (INT) - код
- `client_id` (INT) - ссылка на клиента
- `dish_id` (INT) - ссылка на блюдо
- `added_date` (DATE) - дата добавления

### 13. Notifications (Уведомления)
Уведомления для клиентов.

**Поля:**
- `notification_id` (INT) - код
- `client_id` (INT) - ссылка на клиента
- `type` (VARCHAR) - тип уведомления
- `message` (TEXT) - текст
- `sent_at` (DATETIME) - дата и время отправки
- `is_read` (BOOLEAN) - прочитано ли

### 14. User_Activity (Активность пользователя)
Логирование действий пользователей.

**Поля:**
- `activity_id` (INT) - код
- `client_id` (INT) - ссылка на клиента
- `action` (VARCHAR) - действие
- `details` (TEXT) - детали
- `timestamp` (DATETIME) - время

### 15. Order_Promotions (Промокоды в заказах)
Связь заказов с применёнными промокодами.

**Поля:**
- `order_promo_id` (INT) - код
- `order_id` (INT) - ссылка на заказ
- `promo_id` (INT) - ссылка на акцию
- `discount_applied` (DECIMAL) - сумма скидки

## Установка базы данных

### PostgreSQL

1. Создайте базу данных:
```sql
CREATE DATABASE edaizpechi;
```

2. Выполните скрипт создания таблиц:
```bash
psql -U postgres -d edaizpechi -f database/create_tables.sql
```

3. Загрузите тестовые данные:
```bash
psql -U postgres -d edaizpechi -f database/insert_test_data.sql
```

## Связи между таблицами

- `Orders.client_id` → `Clients.client_id`
- `Order_Details.order_id` → `Orders.order_id`
- `Order_Details.dish_id` → `Menu.dish_id`
- `Delivery.order_id` → `Orders.order_id`
- `Delivery.courier_id` → `Couriers.courier_id`
- `Cooking.order_id` → `Orders.order_id`
- `Cooking.restaurant_id` → `Restaurants.restaurant_id`
- `Reviews.order_id` → `Orders.order_id`
- `Cart.client_id` → `Clients.client_id`
- `Cart.dish_id` → `Menu.dish_id`
- `Favorites.client_id` → `Clients.client_id`
- `Favorites.dish_id` → `Menu.dish_id`
- `Notifications.client_id` → `Clients.client_id`
- `User_Activity.client_id` → `Clients.client_id`
- `Order_Promotions.order_id` → `Orders.order_id`
- `Order_Promotions.promo_id` → `Promotions.promo_id`

## Java-модели

Все таблицы имеют соответствующие Java-классы в пакете `com.edaizpechi.model`:

- `Client.java`
- `Dish.java`
- `Order.java`
- `OrderDetail.java`
- `Courier.java`
- `Delivery.java`
- `Restaurant.java`
- `Cooking.java`
- `Review.java`
- `Promotion.java`
- `Cart.java`
- `Favorite.java`
- `Notification.java`
- `UserActivity.java`
- `OrderPromotion.java`

## Сервисы

Для каждой модели реализован сервис в пакете `com.edaizpechi.service`:

- `ClientService` (в составе OrderService)
- `MenuService`
- `OrderService`
- `CourierService`
- `DeliveryService`
- `RestaurantService`
- `CookingService`
- `PromotionService`
- `CartService`
- `FavoriteService`
- `NotificationService`
- `UserActivityService`
- `OrderPromotionService`

## Примеры использования

### Создание нового клиента
```java
Client client = new Client(0, "Иванов", "Иван", "+79001234567", 
                          "г. Заречный, ул. Ленина, 1", "ivan@mail.ru");
clientService.addClient(client);
```

### Добавление блюда в корзину
```java
Cart cart = new Cart(0, clientId, dishId, 2);
cartService.addToCart(cart);
```

### Отправка уведомления
```java
notificationService.sendNotification(clientId, 
    Notification.NotificationType.ЗАКАЗ, 
    "Ваш заказ принят в обработку");
```

### Применение промокода к заказу
```java
orderPromotionService.applyPromotionToOrder(orderId, promoId, orderAmount);
```

## Резервное копирование

Система автоматически создаёт резервные копии при сохранении данных в папке `data/backups/`.

Формат имени: `backup_YYYYMMDD_HHMMSS`
