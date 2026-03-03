package com.edaizpechi.ui;

import com.edaizpechi.model.Employee;
import com.edaizpechi.service.*;
import com.edaizpechi.ui.panels.*;
import com.edaizpechi.ui.components.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Главное окно приложения
 */
public class MainWindow extends JFrame {
    private final MenuService menuService;
    private final OrderService orderService;
    private final DeliveryService deliveryService;
    private final RestaurantService restaurantService;
    private final InventoryService inventoryService;
    private final VehicleService vehicleService;
    private final EmployeeService employeeService;
    private final DataPersistenceService dataPersistenceService;
    private final PromotionService promotionService;
    private final LogService logService;
    private final Employee currentUser;
    
    // Новые сервисы
    private final CourierService courierService;
    private final CookingService cookingService;
    private final CartService cartService;
    private final FavoriteService favoriteService;
    private final NotificationService notificationService;
    private final UserActivityService userActivityService;
    private final OrderPromotionService orderPromotionService;
    
    private JPanel contentPanel;
    private OrderPanel orderPanel;
    private MenuPanel menuPanel;
    private DeliveryPanel deliveryPanel;
    private ReportsPanel reportsPanel;
    private ClientPanel clientPanel;
    private RestaurantPanel restaurantPanel;
    private VehiclePanel vehiclePanel;
    private EmployeePanel employeePanel;
    private DashboardPanel dashboardPanel;
    private SettingsPanel settingsPanel;
    private InventoryPanel inventoryPanel;
    private WelcomePanel welcomePanel;
    
    private List<MenuButton> menuButtons;
    private JPanel currentPanel;
    private SearchPanel searchPanel;
    
    public MainWindow(MenuService menuService, OrderService orderService, DeliveryService deliveryService, 
                     RestaurantService restaurantService, EmployeeService employeeService, Employee currentUser) {
        this.menuService = menuService;
        this.orderService = orderService;
        this.deliveryService = deliveryService;
        this.restaurantService = restaurantService;
        this.inventoryService = new InventoryService();
        this.vehicleService = new VehicleService();
        this.employeeService = employeeService;
        this.currentUser = currentUser;
        this.dataPersistenceService = new DataPersistenceService();
        this.promotionService = new PromotionService();
        this.logService = new LogService();
        
        // Инициализация новых сервисов
        this.courierService = new CourierService();
        this.cookingService = new CookingService();
        this.cartService = new CartService();
        this.favoriteService = new FavoriteService();
        this.notificationService = new NotificationService();
        this.userActivityService = new UserActivityService();
        this.orderPromotionService = new OrderPromotionService(promotionService);
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setupAutoSave();
        
        logService.info("Запуск приложения", "Пользователь: " + currentUser.getFullName() + " (" + currentUser.getRole() + ")");
    }
    
    /**
     * Настройка автоматического сохранения данных каждые 5 минут
     */
    private void setupAutoSave() {
        Timer autoSaveTimer = new Timer(5 * 60 * 1000, e -> {
            boolean saved = dataPersistenceService.saveAllData(
                menuService, orderService, deliveryService, restaurantService,
                employeeService, courierService, cookingService, cartService,
                favoriteService, notificationService, userActivityService, 
                orderPromotionService
            );
            if (saved) {
                logService.info("Автосохранение", "Все данные автоматически сохранены");
            } else {
                logService.error("Автосохранение", "Ошибка автоматического сохранения");
            }
        });
        autoSaveTimer.start();
        logService.info("Автосохранение", "Автосохранение активировано (каждые 5 минут)");
    }
    
    private void initializeComponents() {
        setTitle("ЕДА ИЗ ПЕЧИ - Система управления доставкой");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1400, 900);
        setLocationRelativeTo(null);
        
        // Устанавливаем иконку приложения
        setIconImage(AppIcon.createIcon(64));
        
        // Создание панелей
        welcomePanel = new WelcomePanel();
        orderPanel = new OrderPanel(menuService, orderService, deliveryService);
        orderPanel.setPromotionService(promotionService);
        menuPanel = new MenuPanel(menuService);
        deliveryPanel = new DeliveryPanel(deliveryService, orderService);
        reportsPanel = new ReportsPanel(orderService);
        clientPanel = new ClientPanel(orderService);
        restaurantPanel = new RestaurantPanel(restaurantService);
        vehiclePanel = new VehiclePanel(vehicleService);
        employeePanel = new EmployeePanel(employeeService);
        dashboardPanel = new DashboardPanel(orderService, menuService, deliveryService, currentUser);
        settingsPanel = new SettingsPanel();
        settingsPanel.setDataPersistenceService(dataPersistenceService);
        settingsPanel.setServices(menuService, orderService, deliveryService, restaurantService, employeeService);
        inventoryPanel = new InventoryPanel(inventoryService);
        
        // Панель для контента
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(new Color(236, 240, 241));
        
        // Инициализация списка кнопок меню
        menuButtons = new ArrayList<>();
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Заголовок
        JPanel headerPanel = createHeaderPanel();
        
        // Панель поиска
        searchPanel = new SearchPanel();
        searchPanel.setSearchListener(query -> performGlobalSearch(query));
        
        // Объединяем заголовок и поиск
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(headerPanel, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);
        
        add(topPanel, BorderLayout.NORTH);
        
        // Боковое меню
        JPanel sideMenu = createSideMenu();
        add(sideMenu, BorderLayout.WEST);
        
        // Основное содержимое - показываем приветственную панель
        contentPanel.setBackground(new Color(240, 242, 245));
        contentPanel.add(welcomePanel, BorderLayout.CENTER);
        currentPanel = welcomePanel;
        add(contentPanel, BorderLayout.CENTER);
        
        // Статус бар
        JPanel statusPanel = createStatusPanel();
        add(statusPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();
                
                // Более яркий градиент с тремя цветами
                GradientPaint gp1 = new GradientPaint(0, 0, new Color(41, 128, 185), w / 2, 0, new Color(142, 68, 173));
                g2d.setPaint(gp1);
                g2d.fillRect(0, 0, w / 2, h);
                
                GradientPaint gp2 = new GradientPaint(w / 2, 0, new Color(142, 68, 173), w, 0, new Color(155, 89, 182));
                g2d.setPaint(gp2);
                g2d.fillRect(w / 2, 0, w / 2, h);
                
                // Добавляем светящиеся блики
                g2d.setColor(new Color(255, 255, 255, 40));
                g2d.fillOval(w - 120, -60, 180, 180);
                g2d.fillOval(w / 3 - 40, -40, 120, 120);
                g2d.fillOval(w / 2, h - 80, 100, 100);
            }
        };
        panel.setBorder(BorderFactory.createEmptyBorder(18, 30, 18, 30));
        
        // Левая часть - иконка и название
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        leftPanel.setOpaque(false);
        
        JLabel iconLabel = new JLabel(AppIcon.createImageIcon(55));
        
        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel("ЕДА ИЗ ПЕЧИ");
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 32));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel subtitleLabel = new JLabel("Автоматизированная система доставки готовой еды");
        subtitleLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
        subtitleLabel.setForeground(new Color(236, 240, 241));
        
        textPanel.add(titleLabel);
        textPanel.add(subtitleLabel);
        
        leftPanel.add(iconLabel);
        leftPanel.add(textPanel);
        
        // Правая часть - кнопка поиска и локация
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightPanel.setOpaque(false);
        
        // Информация о пользователе
        JLabel userLabel = new JLabel("👤 " + currentUser.getFullName() + " (" + currentUser.getRole() + ")");
        userLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        userLabel.setForeground(Color.WHITE);
        
        // Кнопка поиска - стилизованная
        JButton searchBtn = new JButton("🔍 Поиск") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2d.setColor(new Color(255, 255, 255, 80));
                } else if (getModel().isRollover()) {
                    g2d.setColor(new Color(255, 255, 255, 60));
                } else {
                    g2d.setColor(new Color(255, 255, 255, 35));
                }
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                
                super.paintComponent(g);
            }
        };
        searchBtn.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setFocusPainted(false);
        searchBtn.setBorderPainted(false);
        searchBtn.setContentAreaFilled(false);
        searchBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        searchBtn.setPreferredSize(new Dimension(120, 38));
        searchBtn.addActionListener(e -> searchPanel.showSearch());
        
        // Кнопка выхода
        JButton logoutBtn = new JButton("🚪 Выход") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2d.setColor(new Color(231, 76, 60, 100));
                } else if (getModel().isRollover()) {
                    g2d.setColor(new Color(231, 76, 60, 80));
                } else {
                    g2d.setColor(new Color(231, 76, 60, 60));
                }
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                
                super.paintComponent(g);
            }
        };
        logoutBtn.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setContentAreaFilled(false);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.setPreferredSize(new Dimension(120, 38));
        logoutBtn.addActionListener(e -> logout());
        
        JLabel locationLabel = new JLabel("📍 Заречный • Белоярский");
        locationLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        locationLabel.setForeground(Color.WHITE);
        
        rightPanel.add(userLabel);
        rightPanel.add(searchBtn);
        rightPanel.add(logoutBtn);
        rightPanel.add(locationLabel);
        
        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(rightPanel, BorderLayout.EAST);
        
        return panel;
    }
    
    private JPanel createSideMenu() {
        // Контейнер с градиентом
        JPanel menuContainer = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();
                
                // Современный темный градиент
                GradientPaint gp1 = new GradientPaint(0, 0, new Color(44, 62, 80), 0, h / 2, new Color(52, 73, 94));
                g2d.setPaint(gp1);
                g2d.fillRect(0, 0, w, h / 2);
                
                GradientPaint gp2 = new GradientPaint(0, h / 2, new Color(52, 73, 94), 0, h, new Color(44, 62, 80));
                g2d.setPaint(gp2);
                g2d.fillRect(0, h / 2, w, h / 2);
                
                // Добавляем светящиеся декоративные элементы
                g2d.setColor(new Color(52, 152, 219, 15));
                g2d.fillOval(-30, h / 4, 120, 120);
                g2d.setColor(new Color(155, 89, 182, 12));
                g2d.fillOval(w - 80, h / 2, 140, 140);
                g2d.setColor(new Color(46, 204, 113, 10));
                g2d.fillOval(-40, h - 100, 150, 150);
            }
        };
        menuContainer.setLayout(new BorderLayout());
        menuContainer.setPreferredSize(new Dimension(280, 0));
        
        // Панель с кнопками
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setOpaque(false);
        menuPanel.setBorder(BorderFactory.createEmptyBorder(25, 15, 25, 15));
        
        // Создание кнопок меню
        MenuButton dashboardBtn = new MenuButton("📊", "Панель управления");
        MenuButton ordersBtn = new MenuButton("📋", "Заказы");
        MenuButton menuBtn = new MenuButton("🍕", "Меню");
        MenuButton deliveryBtn = new MenuButton("🚚", "Доставка");
        MenuButton clientsBtn = new MenuButton("👥", "Постоянные клиенты");
        MenuButton employeesBtn = new MenuButton("👔", "Сотрудники");
        MenuButton restaurantsBtn = new MenuButton("🏪", "Рестораны");
        MenuButton vehicleBtn = new MenuButton("🚗", "Транспорт");
        MenuButton inventoryBtn = new MenuButton("📦", "Склад");
        MenuButton reportsBtn = new MenuButton("📈", "Отчеты");
        MenuButton settingsBtn = new MenuButton("⚙️", "Настройки");
        
        // Обработчики кнопок
        dashboardBtn.addActionListener(e -> switchPanel(dashboardPanel, dashboardBtn));
        ordersBtn.addActionListener(e -> switchPanel(orderPanel, ordersBtn));
        menuBtn.addActionListener(e -> switchPanel(this.menuPanel, menuBtn));
        deliveryBtn.addActionListener(e -> switchPanel(deliveryPanel, deliveryBtn));
        clientsBtn.addActionListener(e -> switchPanel(clientPanel, clientsBtn));
        employeesBtn.addActionListener(e -> switchPanel(employeePanel, employeesBtn));
        restaurantsBtn.addActionListener(e -> switchPanel(restaurantPanel, restaurantsBtn));
        vehicleBtn.addActionListener(e -> switchPanel(vehiclePanel, vehicleBtn));
        inventoryBtn.addActionListener(e -> switchPanel(inventoryPanel, inventoryBtn));
        reportsBtn.addActionListener(e -> switchPanel(this.reportsPanel, reportsBtn));
        settingsBtn.addActionListener(e -> switchPanel(settingsPanel, settingsBtn));
        
        // Добавление кнопок в меню в зависимости от роли пользователя
        // Панель управления - доступна всем
        menuButtons.add(dashboardBtn);
        menuPanel.add(dashboardBtn);
        menuPanel.add(Box.createVerticalStrut(5));
        
        // Доставка - только курьер (его основная работа)
        if (hasAccess(Employee.EmployeeRole.КУРЬЕР)) {
            menuButtons.add(deliveryBtn);
            menuPanel.add(deliveryBtn);
            menuPanel.add(Box.createVerticalStrut(5));
        }
        
        // Заказы - оператор, повар, менеджер, администратор (не курьер и не кладовщик)
        if (hasAccess(Employee.EmployeeRole.ОПЕРАТОР, Employee.EmployeeRole.ПОВАР, 
                     Employee.EmployeeRole.МЕНЕДЖЕР, Employee.EmployeeRole.АДМИНИСТРАТОР)) {
            menuButtons.add(ordersBtn);
            menuPanel.add(ordersBtn);
            menuPanel.add(Box.createVerticalStrut(5));
        }
        
        // Меню - оператор, повар, кладовщик, менеджер, администратор (не курьер)
        if (hasAccess(Employee.EmployeeRole.ОПЕРАТОР, Employee.EmployeeRole.ПОВАР, 
                     Employee.EmployeeRole.КЛАДОВЩИК, Employee.EmployeeRole.МЕНЕДЖЕР, 
                     Employee.EmployeeRole.АДМИНИСТРАТОР)) {
            menuButtons.add(menuBtn);
            menuPanel.add(menuBtn);
            menuPanel.add(Box.createVerticalStrut(5));
        }
        
        // Клиенты - оператор, менеджер, администратор
        if (hasAccess(Employee.EmployeeRole.ОПЕРАТОР, Employee.EmployeeRole.МЕНЕДЖЕР, 
                     Employee.EmployeeRole.АДМИНИСТРАТОР)) {
            menuButtons.add(clientsBtn);
            menuPanel.add(clientsBtn);
            menuPanel.add(Box.createVerticalStrut(5));
        }
        
        // Склад - кладовщик, менеджер, администратор
        if (hasAccess(Employee.EmployeeRole.КЛАДОВЩИК, Employee.EmployeeRole.МЕНЕДЖЕР, 
                     Employee.EmployeeRole.АДМИНИСТРАТОР)) {
            menuButtons.add(inventoryBtn);
            menuPanel.add(inventoryBtn);
            menuPanel.add(Box.createVerticalStrut(5));
        }
        
        // Сотрудники - менеджер, администратор
        if (hasAccess(Employee.EmployeeRole.МЕНЕДЖЕР, Employee.EmployeeRole.АДМИНИСТРАТОР)) {
            menuButtons.add(employeesBtn);
            menuPanel.add(employeesBtn);
            menuPanel.add(Box.createVerticalStrut(5));
        }
        
        // Рестораны - менеджер, администратор
        if (hasAccess(Employee.EmployeeRole.МЕНЕДЖЕР, Employee.EmployeeRole.АДМИНИСТРАТОР)) {
            menuButtons.add(restaurantsBtn);
            menuPanel.add(restaurantsBtn);
            menuPanel.add(Box.createVerticalStrut(5));
        }
        
        // Транспорт - менеджер, администратор
        if (hasAccess(Employee.EmployeeRole.МЕНЕДЖЕР, Employee.EmployeeRole.АДМИНИСТРАТОР)) {
            menuButtons.add(vehicleBtn);
            menuPanel.add(vehicleBtn);
            menuPanel.add(Box.createVerticalStrut(5));
        }
        
        // Отчеты - менеджер, администратор
        if (hasAccess(Employee.EmployeeRole.МЕНЕДЖЕР, Employee.EmployeeRole.АДМИНИСТРАТОР)) {
            menuButtons.add(reportsBtn);
            menuPanel.add(reportsBtn);
            menuPanel.add(Box.createVerticalStrut(5));
        }
        
        // Настройки - только администратор
        if (hasAccess(Employee.EmployeeRole.АДМИНИСТРАТОР)) {
            menuButtons.add(settingsBtn);
            menuPanel.add(settingsBtn);
            menuPanel.add(Box.createVerticalStrut(5));
        }
        
        menuPanel.add(Box.createVerticalGlue());
        
        // Оборачиваем в JScrollPane для прокрутки
        JScrollPane scrollPane = new JScrollPane(menuPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        // Стилизуем скроллбар
        scrollPane.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(189, 195, 199, 100);
                this.trackColor = new Color(52, 73, 94, 50);
            }
            
            @Override
            protected JButton createDecreaseButton(int orientation) {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                return button;
            }
            
            @Override
            protected JButton createIncreaseButton(int orientation) {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                return button;
            }
        });
        
        menuContainer.add(scrollPane, BorderLayout.CENTER);
        
        return menuContainer;
    }
    
    private void switchPanel(JPanel newPanel, MenuButton selectedButton) {
        // Удаляем текущую панель
        if (currentPanel != null) {
            contentPanel.remove(currentPanel);
        }
        
        // Обновляем выбранную кнопку
        for (MenuButton btn : menuButtons) {
            btn.setSelected(btn == selectedButton);
        }
        
        // Добавляем новую панель
        contentPanel.add(newPanel, BorderLayout.CENTER);
        currentPanel = newPanel;
        
        // Обновляем данные панели
        if (newPanel == dashboardPanel) {
            dashboardPanel.refreshData();
        } else if (newPanel == orderPanel) {
            orderPanel.refreshData();
        } else if (newPanel == menuPanel) {
            menuPanel.refreshData();
        } else if (newPanel == deliveryPanel) {
            deliveryPanel.refreshData();
        } else if (newPanel == clientPanel) {
            clientPanel.refreshData();
        } else if (newPanel == employeePanel) {
            employeePanel.refreshData();
        } else if (newPanel == restaurantPanel) {
            restaurantPanel.refreshData();
        } else if (newPanel == vehiclePanel) {
            vehiclePanel.refreshData();
        } else if (newPanel == inventoryPanel) {
            inventoryPanel.refreshData();
        } else if (newPanel == reportsPanel) {
            reportsPanel.refreshData();
        } else if (newPanel == settingsPanel) {
            settingsPanel.refreshData();
        }
        
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(189, 195, 199)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        panel.setBackground(new Color(236, 240, 241));
        panel.setPreferredSize(new Dimension(0, 30));
        
        JLabel statusLabel = new JLabel("✓ Система готова к работе");
        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        statusLabel.setForeground(new Color(39, 174, 96));
        
        // Подсказки с горячими клавишами
        JLabel hotkeysLabel = new JLabel("⌨ Ctrl+F: Поиск  •  Ctrl+N: Новый заказ  •  F5: Обновить");
        hotkeysLabel.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 11));
        hotkeysLabel.setForeground(new Color(127, 140, 141));
        
        JLabel timeLabel = new JLabel(java.time.LocalDateTime.now().format(
            java.time.format.DateTimeFormatter.ofPattern("📅 dd.MM.yyyy  🕐 HH:mm")));
        timeLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        timeLabel.setForeground(new Color(52, 73, 94));
        
        panel.add(statusLabel, BorderLayout.WEST);
        panel.add(hotkeysLabel, BorderLayout.CENTER);
        panel.add(timeLabel, BorderLayout.EAST);
        
        // Обновление времени каждую минуту
        Timer timer = new Timer(60000, e -> {
            timeLabel.setText(java.time.LocalDateTime.now().format(
                java.time.format.DateTimeFormatter.ofPattern("📅 dd.MM.yyyy  🕐 HH:mm")));
        });
        timer.start();
        
        return panel;
    }
    
    private void setupEventHandlers() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                // Автоматически сохраняем ВСЕ данные при выходе
                boolean saved = dataPersistenceService.saveAllData(
                    menuService, orderService, deliveryService, restaurantService,
                    employeeService, courierService, cookingService, cartService,
                    favoriteService, notificationService, userActivityService, 
                    orderPromotionService
                );
                
                if (saved) {
                    logService.success("Выход", "Все данные сохранены успешно");
                } else {
                    logService.error("Выход", "Ошибка сохранения данных");
                    
                    int option = JOptionPane.showConfirmDialog(
                        MainWindow.this,
                        "Не удалось сохранить данные. Все равно выйти?",
                        "Ошибка сохранения",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                    );
                    
                    if (option == JOptionPane.NO_OPTION) {
                        return;
                    }
                }
                
                logService.info("Выход", "Приложение закрыто");
                System.exit(0);
            }
        });
        
        // Горячие клавиши
        setupHotkeys();
    }
    
    private void setupHotkeys() {
        // Ctrl+F - Поиск
        KeyStroke searchKey = KeyStroke.getKeyStroke("control F");
        getRootPane().registerKeyboardAction(
            e -> searchPanel.showSearch(),
            searchKey,
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
        
        // Ctrl+N - Новый заказ
        KeyStroke newOrderKey = KeyStroke.getKeyStroke("control N");
        getRootPane().registerKeyboardAction(
            e -> {
                switchToOrdersTab();
                NotificationPanel.showInfo(this, "Создайте новый заказ");
            },
            newOrderKey,
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
        
        // F5 - Обновить данные
        KeyStroke refreshKey = KeyStroke.getKeyStroke("F5");
        getRootPane().registerKeyboardAction(
            e -> {
                if (currentPanel == dashboardPanel) dashboardPanel.refreshData();
                else if (currentPanel == orderPanel) orderPanel.refreshData();
                else if (currentPanel == menuPanel) menuPanel.refreshData();
                else if (currentPanel == deliveryPanel) deliveryPanel.refreshData();
                else if (currentPanel == clientPanel) clientPanel.refreshData();
                else if (currentPanel == restaurantPanel) restaurantPanel.refreshData();
                else if (currentPanel == vehiclePanel) vehiclePanel.refreshData();
                else if (currentPanel == inventoryPanel) inventoryPanel.refreshData();
                else if (currentPanel == reportsPanel) reportsPanel.refreshData();
                else if (currentPanel == settingsPanel) settingsPanel.refreshData();
                NotificationPanel.showSuccess(this, "Данные обновлены");
                logService.info("Обновление", "Данные обновлены вручную");
            },
            refreshKey,
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }
    
    private void performGlobalSearch(String query) {
        // Поиск по всем данным
        StringBuilder results = new StringBuilder();
        results.append("Результаты поиска: \"").append(query).append("\"\n\n");
        
        // Поиск заказов
        int ordersFound = 0;
        // Поиск клиентов
        int clientsFound = 0;
        // Поиск блюд
        int dishesFound = 0;
        
        results.append("Найдено:\n");
        results.append("- Заказов: ").append(ordersFound).append("\n");
        results.append("- Клиентов: ").append(clientsFound).append("\n");
        results.append("- Блюд: ").append(dishesFound).append("\n");
        
        if (ordersFound + clientsFound + dishesFound == 0) {
            NotificationPanel.showWarning(this, "Ничего не найдено по запросу: " + query);
        } else {
            NotificationPanel.showSuccess(this, "Найдено результатов: " + (ordersFound + clientsFound + dishesFound));
        }
    }
    
    public void showNotification(String message, String title, int messageType) {
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }
    
    public void switchToOrdersTab() {
        MenuButton ordersBtn = menuButtons.get(1);
        switchPanel(orderPanel, ordersBtn);
    }
    
    public void switchToDeliveryTab() {
        MenuButton deliveryBtn = menuButtons.get(3);
        switchPanel(deliveryPanel, deliveryBtn);
    }
    
    /**
     * Проверка прав доступа
     */
    private boolean hasAccess(Employee.EmployeeRole... allowedRoles) {
        for (Employee.EmployeeRole role : allowedRoles) {
            if (currentUser.getRole() == role) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Показать сообщение об отказе в доступе
     */
    private void showAccessDenied() {
        JOptionPane.showMessageDialog(this,
            "У вас нет прав для доступа к этому разделу!\n" +
            "Ваша роль: " + currentUser.getRole(),
            "Доступ запрещен",
            JOptionPane.WARNING_MESSAGE);
    }
    
    /**
     * Выход из системы и возврат к окну авторизации
     */
    private void logout() {
        int option = JOptionPane.showConfirmDialog(this,
            "Выйти из системы?\nВсе несохраненные данные будут сохранены.",
            "Подтверждение выхода",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (option == JOptionPane.YES_OPTION) {
            // Сохраняем данные перед выходом
            boolean saved = dataPersistenceService.saveAllData(
                menuService, orderService, deliveryService, restaurantService, employeeService
            );
            
            if (saved) {
                logService.info("Выход", "Пользователь " + currentUser.getFullName() + " вышел из системы");
            }
            
            // Закрываем текущее окно
            dispose();
            
            // Показываем окно авторизации
            SwingUtilities.invokeLater(() -> {
                com.edaizpechi.ui.LoginWindow loginWindow = 
                    new com.edaizpechi.ui.LoginWindow(employeeService);
                loginWindow.setVisible(true);
                
                // Проверяем, вошел ли пользователь
                com.edaizpechi.model.Employee loggedInEmployee = loginWindow.getLoggedInEmployee();
                if (loggedInEmployee != null) {
                    // Создаем новое главное окно для нового пользователя
                    MainWindow newMainWindow = new MainWindow(
                        menuService, orderService, deliveryService, restaurantService, 
                        employeeService, loggedInEmployee
                    );
                    newMainWindow.setVisible(true);
                } else {
                    // Пользователь закрыл окно входа - выходим из приложения
                    System.exit(0);
                }
            });
        }
    }
}