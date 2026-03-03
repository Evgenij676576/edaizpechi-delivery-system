-- Скрипт создания таблиц базы данных "ЕДА ИЗ ПЕЧИ"
-- PostgreSQL

-- 1. Таблица Clients (Клиенты)
CREATE TABLE Clients (
    client_id SERIAL PRIMARY KEY,
    family VARCHAR(100) NOT NULL,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    address VARCHAR(255),
    email VARCHAR(100),
    registration_date DATE DEFAULT CURRENT_DATE
);

-- 2. Таблица Menu (Меню)
CREATE TABLE Menu (
    dish_id SERIAL PRIMARY KEY,
    dish_name VARCHAR(200) NOT NULL,
    category VARCHAR(50),
    price DECIMAL(10, 2) NOT NULL,
    description TEXT,
    available BOOLEAN DEFAULT TRUE
);

-- 3. Таблица Orders (Заказы)
CREATE TABLE Orders (
    order_id SERIAL PRIMARY KEY,
    client_id INTEGER REFERENCES Clients(client_id),
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(10, 2) NOT NULL,
    status VARCHAR(50) DEFAULT 'принят',
    delivery_address VARCHAR(255),
    payment_method VARCHAR(50),
    payment_status VARCHAR(50)
);

-- 4. Таблица Order_Details (Состав заказа)
CREATE TABLE Order_Details (
    order_detail_id SERIAL PRIMARY KEY,
    order_id INTEGER REFERENCES Orders(order_id),
    dish_id INTEGER REFERENCES Menu(dish_id),
    quantity INTEGER NOT NULL,
    price_at_order DECIMAL(10, 2) NOT NULL
);

-- 5. Таблица Couriers (Курьеры)
CREATE TABLE Couriers (
    courier_id SERIAL PRIMARY KEY,
    family VARCHAR(100) NOT NULL,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    vehicle_type VARCHAR(50),
    status VARCHAR(50) DEFAULT 'свободен'
);

-- 6. Таблица Delivery (Доставка)
CREATE TABLE Delivery (
    delivery_id SERIAL PRIMARY KEY,
    order_id INTEGER REFERENCES Orders(order_id),
    courier_id INTEGER REFERENCES Couriers(courier_id),
    delivery_start TIMESTAMP,
    delivery_end TIMESTAMP,
    delivery_status VARCHAR(50) DEFAULT 'ожидает'
);

-- 7. Таблица Restaurants (Рестораны/Точки приготовления)
CREATE TABLE Restaurants (
    restaurant_id SERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    address VARCHAR(255) NOT NULL,
    city VARCHAR(100),
    phone VARCHAR(20)
);

-- 8. Таблица Cooking (Приготовление)
CREATE TABLE Cooking (
    cooking_id SERIAL PRIMARY KEY,
    order_id INTEGER REFERENCES Orders(order_id),
    restaurant_id INTEGER REFERENCES Restaurants(restaurant_id),
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    cook_status VARCHAR(50) DEFAULT 'ожидает'
);

-- 9. Таблица Reviews (Отзывы)
CREATE TABLE Reviews (
    review_id SERIAL PRIMARY KEY,
    order_id INTEGER REFERENCES Orders(order_id),
    rating INTEGER CHECK (rating >= 1 AND rating <= 5),
    comment TEXT,
    review_date DATE DEFAULT CURRENT_DATE
);

-- 10. Таблица Promotions (Акции)
CREATE TABLE Promotions (
    promo_id SERIAL PRIMARY KEY,
    promo_code VARCHAR(50) UNIQUE NOT NULL,
    discount_percent INTEGER NOT NULL,
    valid_from DATE,
    valid_to DATE,
    min_order_amount DECIMAL(10, 2) DEFAULT 0
);

-- 11. Таблица Cart (Корзина)
CREATE TABLE Cart (
    cart_id SERIAL PRIMARY KEY,
    client_id INTEGER REFERENCES Clients(client_id),
    dish_id INTEGER REFERENCES Menu(dish_id),
    quantity INTEGER NOT NULL DEFAULT 1,
    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 12. Таблица Favorites (Избранное)
CREATE TABLE Favorites (
    favorite_id SERIAL PRIMARY KEY,
    client_id INTEGER REFERENCES Clients(client_id),
    dish_id INTEGER REFERENCES Menu(dish_id),
    added_date DATE DEFAULT CURRENT_DATE,
    UNIQUE(client_id, dish_id)
);

-- 13. Таблица Notifications (Уведомления)
CREATE TABLE Notifications (
    notification_id SERIAL PRIMARY KEY,
    client_id INTEGER REFERENCES Clients(client_id),
    type VARCHAR(50),
    message TEXT NOT NULL,
    sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_read BOOLEAN DEFAULT FALSE
);

-- 14. Таблица User_Activity (Активность пользователя)
CREATE TABLE User_Activity (
    activity_id SERIAL PRIMARY KEY,
    client_id INTEGER REFERENCES Clients(client_id),
    action VARCHAR(100) NOT NULL,
    details TEXT,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 15. Таблица Order_Promotions (Промокоды в заказах)
CREATE TABLE Order_Promotions (
    order_promo_id SERIAL PRIMARY KEY,
    order_id INTEGER REFERENCES Orders(order_id),
    promo_id INTEGER REFERENCES Promotions(promo_id),
    discount_applied DECIMAL(10, 2) NOT NULL
);

-- Создание индексов для оптимизации запросов
CREATE INDEX idx_orders_client ON Orders(client_id);
CREATE INDEX idx_orders_date ON Orders(order_date);
CREATE INDEX idx_order_details_order ON Order_Details(order_id);
CREATE INDEX idx_delivery_order ON Delivery(order_id);
CREATE INDEX idx_delivery_courier ON Delivery(courier_id);
CREATE INDEX idx_cooking_order ON Cooking(order_id);
CREATE INDEX idx_cart_client ON Cart(client_id);
CREATE INDEX idx_favorites_client ON Favorites(client_id);
CREATE INDEX idx_notifications_client ON Notifications(client_id);
CREATE INDEX idx_user_activity_client ON User_Activity(client_id);
