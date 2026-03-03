import com.edaizpechi.service.*;
import com.edaizpechi.ui.MainWindow;
import com.edaizpechi.ui.SplashScreen;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.io.*;

/**
 * Главный класс системы "ЕДА ИЗ ПЕЧИ"
 * Автоматизированная система управления доставкой готовой еды
 */
public class Main {
    public static void main(String[] args) {
        // Создание ярлыка на рабочем столе при первом запуске
        createDesktopShortcut();
        
        // Устанавливаем системный Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Запуск GUI в EDT (Event Dispatch Thread)
        SwingUtilities.invokeLater(() -> {
            final SplashScreen[] splashHolder = {null};
            try {
                // Создаем сервис сотрудников для входа
                EmployeeService employeeService = new EmployeeService();
                
                // Показываем окно входа
                com.edaizpechi.ui.LoginWindow loginWindow = 
                    new com.edaizpechi.ui.LoginWindow(employeeService);
                loginWindow.setVisible(true);
                
                // Проверяем, вошел ли пользователь
                com.edaizpechi.model.Employee loggedInEmployee = loginWindow.getLoggedInEmployee();
                if (loggedInEmployee == null) {
                    // Пользователь закрыл окно входа
                    System.exit(0);
                    return;
                }
                
                // Показываем splash screen после успешного входа
                splashHolder[0] = new SplashScreen();
                splashHolder[0].showSplash();
                
                // Инициализация сервисов с прогрессом
                splashHolder[0].setProgress(10, "Инициализация...");
                Thread.sleep(200);
                
                // Создаем сервис сохранения
                DataPersistenceService dataPersistenceService = 
                    new DataPersistenceService();
                
                splashHolder[0].setProgress(10, "Загрузка меню...");
                Thread.sleep(200);
                MenuService menuService = new MenuService();
                
                splashHolder[0].setProgress(15, "Загрузка заказов...");
                Thread.sleep(200);
                OrderService orderService = new OrderService();
                
                splashHolder[0].setProgress(20, "Загрузка курьеров...");
                Thread.sleep(200);
                DeliveryService deliveryService = new DeliveryService();
                
                splashHolder[0].setProgress(25, "Загрузка ресторанов...");
                Thread.sleep(200);
                RestaurantService restaurantService = new RestaurantService();
                
                splashHolder[0].setProgress(30, "Инициализация курьеров...");
                Thread.sleep(200);
                CourierService courierService = new CourierService();
                
                splashHolder[0].setProgress(40, "Инициализация приготовления...");
                Thread.sleep(200);
                CookingService cookingService = new CookingService();
                
                splashHolder[0].setProgress(50, "Инициализация корзины...");
                Thread.sleep(200);
                CartService cartService = new CartService();
                
                splashHolder[0].setProgress(55, "Инициализация избранного...");
                Thread.sleep(200);
                FavoriteService favoriteService = new FavoriteService();
                
                splashHolder[0].setProgress(60, "Инициализация уведомлений...");
                Thread.sleep(200);
                NotificationService notificationService = new NotificationService();
                
                splashHolder[0].setProgress(70, "Инициализация логирования...");
                Thread.sleep(200);
                UserActivityService userActivityService = new UserActivityService();
                
                splashHolder[0].setProgress(75, "Инициализация промокодов...");
                Thread.sleep(200);
                PromotionService promotionService = new PromotionService();
                OrderPromotionService orderPromotionService = new OrderPromotionService(promotionService);
                
                // Связываем сервисы
                orderService.setMenuService(menuService);
                
                // Загружаем сохраненные данные
                splashHolder[0].setProgress(85, "Загрузка данных...");
                dataPersistenceService.loadAllData(
                    menuService, orderService, deliveryService, restaurantService,
                    employeeService, courierService, cookingService, cartService,
                    favoriteService, notificationService, userActivityService, 
                    orderPromotionService
                );
                Thread.sleep(200);
                
                splashHolder[0].setProgress(95, "Запуск приложения...");
                Thread.sleep(200);
                
                // Создание и отображение главного окна с учетом роли пользователя
                MainWindow mainWindow = new MainWindow(
                    menuService, orderService, deliveryService, restaurantService, 
                    employeeService, loggedInEmployee
                );
                
                splashHolder[0].setProgress(100, "Готово!");
                Thread.sleep(200);
                
                // Скрываем splash и показываем главное окно
                splashHolder[0].hideSplash();
                mainWindow.setVisible(true);
                
            } catch (Exception e) {
                e.printStackTrace();
                if (splashHolder[0] != null) {
                    splashHolder[0].hideSplash();
                }
            }
        });
    }
    
    /**
     * Создание ярлыка на рабочем столе при первом запуске
     */
    private static void createDesktopShortcut() {
        try {
            // Проверяем, создавался ли уже ярлык
            File flagFile = new File(".shortcut_created");
            if (flagFile.exists()) {
                return; // Ярлык уже создан
            }
            
            String desktop = System.getProperty("user.home") + "\\Desktop";
            String currentDir = System.getProperty("user.dir");
            String batFile = currentDir + "\\ЗАПУСК_ПРИЛОЖЕНИЯ.bat";
            
            // Проверяем существование bat-файла
            if (!new File(batFile).exists()) {
                return;
            }
            
            // Создаем VBS-скрипт для создания ярлыка
            String vbsScript = "Set oWS = WScript.CreateObject(\"WScript.Shell\")\n" +
                             "sLinkFile = \"" + desktop + "\\ЕДА ИЗ ПЕЧИ.lnk\"\n" +
                             "Set oLink = oWS.CreateShortcut(sLinkFile)\n" +
                             "oLink.TargetPath = \"" + batFile.replace("\\", "\\\\") + "\"\n" +
                             "oLink.WorkingDirectory = \"" + currentDir.replace("\\", "\\\\") + "\"\n" +
                             "oLink.Description = \"Система управления доставкой готовой еды\"\n" +
                             "oLink.Save";
            
            // Сохраняем VBS-скрипт во временный файл с правильной кодировкой
            File vbsFile = new File("create_shortcut.vbs");
            try (OutputStreamWriter writer = new OutputStreamWriter(
                    new FileOutputStream(vbsFile), "windows-1251")) {
                writer.write(vbsScript);
            }
            
            // Выполняем VBS-скрипт
            Process process = Runtime.getRuntime().exec("wscript.exe " + vbsFile.getAbsolutePath());
            process.waitFor();
            
            // Удаляем временный VBS-файл
            vbsFile.delete();
            
            // Создаем флаг-файл, чтобы не создавать ярлык повторно
            flagFile.createNewFile();
            
            System.out.println("Ярлык создан на рабочем столе");
            
        } catch (IOException | InterruptedException e) {
            System.err.println("Не удалось создать ярлык: " + e.getMessage());
        }
    }
}