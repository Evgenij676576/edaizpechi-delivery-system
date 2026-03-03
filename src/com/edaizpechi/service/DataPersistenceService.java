package com.edaizpechi.service;

import com.edaizpechi.model.*;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Сервис сохранения и загрузки данных
 */
public class DataPersistenceService {
    private static final String DATA_DIR = "data";
    private static final String BACKUP_DIR = "data/backups";
    
    public DataPersistenceService() {
        createDirectories();
    }
    
    private void createDirectories() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
            Files.createDirectories(Paths.get(BACKUP_DIR));
        } catch (IOException e) {
            System.err.println("Ошибка создания директорий: " + e.getMessage());
        }
    }
    
    /**
     * Сохранить все данные
     */
    public boolean saveAllData(MenuService menuService, OrderService orderService, 
                               DeliveryService deliveryService, RestaurantService restaurantService) {
        try {
            // Создаем резервную копию перед сохранением
            createBackup();
            
            // Сохраняем каждый сервис
            saveData("dishes.dat", menuService.getAllDishes());
            saveData("orders.dat", orderService.getAllOrders());
            saveData("clients.dat", orderService.getAllClients());
            saveData("deliveries.dat", deliveryService.getAllDeliveries());
            saveData("restaurants.dat", restaurantService.getAllRestaurants());
            
            System.out.println("✓ Данные успешно сохранены");
            return true;
        } catch (Exception e) {
            System.err.println("✗ Ошибка сохранения данных: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Сохранить все данные (расширенная версия)
     */
    public boolean saveAllData(MenuService menuService, OrderService orderService, 
                               DeliveryService deliveryService, RestaurantService restaurantService,
                               EmployeeService employeeService, CourierService courierService,
                               CookingService cookingService, CartService cartService,
                               FavoriteService favoriteService, NotificationService notificationService,
                               UserActivityService userActivityService, OrderPromotionService orderPromotionService) {
        try {
            // Создаем резервную копию перед сохранением
            createBackup();
            
            // Сохраняем основные данные
            saveData("dishes.dat", menuService.getAllDishes());
            saveData("orders.dat", orderService.getAllOrders());
            saveData("clients.dat", orderService.getAllClients());
            saveData("deliveries.dat", deliveryService.getAllDeliveries());
            saveData("restaurants.dat", restaurantService.getAllRestaurants());
            saveData("employees.dat", employeeService.getAllEmployees());
            
            // Сохраняем новые данные
            saveData("couriers.dat", courierService.getCouriers());
            saveData("cookings.dat", cookingService.getCookings());
            saveData("carts.dat", cartService.getCarts());
            saveData("favorites.dat", favoriteService.getFavorites());
            saveData("notifications.dat", notificationService.getNotifications());
            saveData("user_activities.dat", userActivityService.getActivities());
            saveData("order_promotions.dat", orderPromotionService.getOrderPromotions());
            
            System.out.println("✓ Данные успешно сохранены");
            return true;
        } catch (Exception e) {
            System.err.println("✗ Ошибка сохранения данных: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Сохранить все данные (с сотрудниками) - старая версия для совместимости
     */
    public boolean saveAllData(MenuService menuService, OrderService orderService, 
                               DeliveryService deliveryService, RestaurantService restaurantService,
                               EmployeeService employeeService) {
        try {
            // Создаем резервную копию перед сохранением
            createBackup();
            
            // Сохраняем каждый сервис
            saveData("dishes.dat", menuService.getAllDishes());
            saveData("orders.dat", orderService.getAllOrders());
            saveData("clients.dat", orderService.getAllClients());
            saveData("deliveries.dat", deliveryService.getAllDeliveries());
            saveData("restaurants.dat", restaurantService.getAllRestaurants());
            saveData("employees.dat", employeeService.getAllEmployees());
            
            System.out.println("✓ Данные успешно сохранены");
            return true;
        } catch (Exception e) {
            System.err.println("✗ Ошибка сохранения данных: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Загрузить все данные
     */
    public boolean loadAllData(MenuService menuService, OrderService orderService,
                               DeliveryService deliveryService, RestaurantService restaurantService) {
        try {
            // Загружаем данные если файлы существуют
            if (Files.exists(Paths.get(DATA_DIR, "dishes.dat"))) {
                List<Dish> dishes = loadData("dishes.dat");
                menuService.loadDishes(dishes);
                System.out.println("✓ Загружено блюд: " + dishes.size());
            }
            
            System.out.println("✓ Данные успешно загружены");
            return true;
        } catch (Exception e) {
            System.err.println("✗ Ошибка загрузки данных: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Загрузить все данные (расширенная версия)
     */
    public boolean loadAllData(MenuService menuService, OrderService orderService,
                               DeliveryService deliveryService, RestaurantService restaurantService,
                               EmployeeService employeeService, CourierService courierService,
                               CookingService cookingService, CartService cartService,
                               FavoriteService favoriteService, NotificationService notificationService,
                               UserActivityService userActivityService, OrderPromotionService orderPromotionService) {
        try {
            // Загружаем основные данные
            if (Files.exists(Paths.get(DATA_DIR, "dishes.dat"))) {
                List<Dish> dishes = loadData("dishes.dat");
                menuService.loadDishes(dishes);
                System.out.println("✓ Загружено блюд: " + dishes.size());
            }
            
            if (Files.exists(Paths.get(DATA_DIR, "employees.dat"))) {
                List<Employee> employees = loadData("employees.dat");
                employeeService.loadEmployees(employees);
                System.out.println("✓ Загружено сотрудников: " + employees.size());
            }
            
            // Загружаем новые данные
            if (Files.exists(Paths.get(DATA_DIR, "couriers.dat"))) {
                List<Courier> couriers = loadData("couriers.dat");
                courierService.setCouriers(couriers);
                System.out.println("✓ Загружено курьеров: " + couriers.size());
            }
            
            if (Files.exists(Paths.get(DATA_DIR, "cookings.dat"))) {
                List<Cooking> cookings = loadData("cookings.dat");
                cookingService.setCookings(cookings);
                System.out.println("✓ Загружено записей приготовления: " + cookings.size());
            }
            
            if (Files.exists(Paths.get(DATA_DIR, "carts.dat"))) {
                List<Cart> carts = loadData("carts.dat");
                cartService.setCarts(carts);
                System.out.println("✓ Загружено корзин: " + carts.size());
            }
            
            if (Files.exists(Paths.get(DATA_DIR, "favorites.dat"))) {
                List<Favorite> favorites = loadData("favorites.dat");
                favoriteService.setFavorites(favorites);
                System.out.println("✓ Загружено избранного: " + favorites.size());
            }
            
            if (Files.exists(Paths.get(DATA_DIR, "notifications.dat"))) {
                List<Notification> notifications = loadData("notifications.dat");
                notificationService.setNotifications(notifications);
                System.out.println("✓ Загружено уведомлений: " + notifications.size());
            }
            
            if (Files.exists(Paths.get(DATA_DIR, "user_activities.dat"))) {
                List<UserActivity> activities = loadData("user_activities.dat");
                userActivityService.setActivities(activities);
                System.out.println("✓ Загружено записей активности: " + activities.size());
            }
            
            if (Files.exists(Paths.get(DATA_DIR, "order_promotions.dat"))) {
                List<OrderPromotion> orderPromotions = loadData("order_promotions.dat");
                orderPromotionService.setOrderPromotions(orderPromotions);
                System.out.println("✓ Загружено применённых промокодов: " + orderPromotions.size());
            }
            
            System.out.println("✓ Данные успешно загружены");
            return true;
        } catch (Exception e) {
            System.err.println("✗ Ошибка загрузки данных: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Загрузить все данные (с сотрудниками) - старая версия для совместимости
     */
    public boolean loadAllData(MenuService menuService, OrderService orderService,
                               DeliveryService deliveryService, RestaurantService restaurantService,
                               EmployeeService employeeService) {
        try {
            // Загружаем блюда
            if (Files.exists(Paths.get(DATA_DIR, "dishes.dat"))) {
                List<Dish> dishes = loadData("dishes.dat");
                menuService.loadDishes(dishes);
                System.out.println("✓ Загружено блюд: " + dishes.size());
            }
            
            // Загружаем сотрудников
            if (Files.exists(Paths.get(DATA_DIR, "employees.dat"))) {
                List<Employee> employees = loadData("employees.dat");
                employeeService.loadEmployees(employees);
                System.out.println("✓ Загружено сотрудников: " + employees.size());
            }
            
            System.out.println("✓ Данные успешно загружены");
            return true;
        } catch (Exception e) {
            System.err.println("✗ Ошибка загрузки данных: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Создать резервную копию
     */
    public void createBackup() {
        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String backupName = "backup_" + timestamp;
            Path backupPath = Paths.get(BACKUP_DIR, backupName);
            Files.createDirectories(backupPath);
            
            // Копируем все файлы данных
            Files.list(Paths.get(DATA_DIR))
                .filter(p -> p.toString().endsWith(".dat"))
                .forEach(source -> {
                    try {
                        Files.copy(source, backupPath.resolve(source.getFileName()), 
                                 StandardCopyOption.REPLACE_EXISTING);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                });
            
            System.out.println("✓ Резервная копия создана: " + backupName);
        } catch (IOException e) {
            System.err.println("✗ Ошибка создания резервной копии: " + e.getMessage());
        }
    }
    
    private void saveData(String filename, Object data) throws IOException {
        Path path = Paths.get(DATA_DIR, filename);
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(path.toFile()))) {
            oos.writeObject(data);
        }
    }
    
    @SuppressWarnings("unchecked")
    private <T> List<T> loadData(String filename) throws IOException, ClassNotFoundException {
        Path path = Paths.get(DATA_DIR, filename);
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(path.toFile()))) {
            return (List<T>) ois.readObject();
        }
    }
    
    /**
     * Экспорт данных в CSV
     */
    public boolean exportToCSV(String filename, List<String[]> data) {
        try (PrintWriter writer = new PrintWriter(new File(DATA_DIR, filename))) {
            for (String[] row : data) {
                writer.println(String.join(",", row));
            }
            return true;
        } catch (IOException e) {
            System.err.println("Ошибка экспорта в CSV: " + e.getMessage());
            return false;
        }
    }
}
