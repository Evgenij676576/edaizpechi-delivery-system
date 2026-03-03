package com.edaizpechi.ui.dialogs;

import com.edaizpechi.model.*;
import com.edaizpechi.service.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.util.List;

/**
 * Диалог создания нового заказа
 */
public class NewOrderDialog extends JDialog {
    private final MenuService menuService;
    private final OrderService orderService;
    private final DeliveryService deliveryService;
    private PromotionService promotionService;
    
    private JComboBox<Client> clientComboBox;
    private JButton newClientButton;
    private JTextField clientNameField;
    private JTextField clientPhoneField;
    private JTextField deliveryAddressField;
    private JComboBox<Order.PaymentMethod> paymentMethodComboBox;
    private JTextField promoCodeField;
    private JButton applyPromoButton;
    private JLabel promoStatusLabel;
    private JTable menuTable;
    private DefaultTableModel menuTableModel;
    private JTable orderTable;
    private DefaultTableModel orderTableModel;
    private JLabel totalLabel;
    private JButton addToOrderButton;
    private JButton removeFromOrderButton;
    private JSpinner quantitySpinner;
    
    private Order currentOrder;
    private boolean orderCreated = false;
    
    public NewOrderDialog(JFrame parent, MenuService menuService, OrderService orderService, DeliveryService deliveryService) {
        this(parent, menuService, orderService, deliveryService, null);
    }
    
    public NewOrderDialog(JFrame parent, MenuService menuService, OrderService orderService, DeliveryService deliveryService, PromotionService promotionService) {
        super(parent, "Новый заказ", true);
        this.menuService = menuService;
        this.orderService = orderService;
        this.deliveryService = deliveryService;
        this.promotionService = promotionService;
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadData();
        
        setSize(900, 750);
        setLocationRelativeTo(parent);
    }
    
    private void initializeComponents() {
        // Выбор клиента
        clientComboBox = new JComboBox<>();
        clientComboBox.addItem(null); // Пустой элемент для нового клиента
        newClientButton = new JButton("Новый клиент");
        
        // Поля для нового клиента
        clientNameField = new JTextField(20);
        clientPhoneField = new JTextField(20);
        
        // Адрес доставки
        deliveryAddressField = new JTextField(30);
        
        // Способ оплаты
        paymentMethodComboBox = new JComboBox<>(Order.PaymentMethod.values());
        
        // Промокод
        promoCodeField = new JTextField(15);
        applyPromoButton = new JButton("Применить");
        promoStatusLabel = new JLabel("");
        promoStatusLabel.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 11));
        
        // Таблица меню
        String[] menuColumns = {"ID", "Название", "Категория", "Цена", "Доступно"};
        menuTableModel = new DefaultTableModel(menuColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        menuTable = new JTable(menuTableModel);
        menuTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Таблица заказа
        String[] orderColumns = {"Название", "Цена", "Количество", "Сумма"};
        orderTableModel = new DefaultTableModel(orderColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        orderTable = new JTable(orderTableModel);
        orderTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Элементы управления
        quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
        addToOrderButton = new JButton("Добавить в заказ");
        removeFromOrderButton = new JButton("Удалить из заказа");
        totalLabel = new JLabel("Итого: 0.00 ₽");
        totalLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Верхняя панель с информацией о клиенте
        JPanel topPanel = createClientInfoPanel();
        
        // Центральная панель с меню и заказом
        JSplitPane centerSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        
        // Левая панель - меню
        JPanel menuPanel = new JPanel(new BorderLayout());
        menuPanel.setBorder(BorderFactory.createTitledBorder("Меню"));
        menuPanel.add(new JScrollPane(menuTable), BorderLayout.CENTER);
        
        JPanel menuControlPanel = new JPanel(new FlowLayout());
        menuControlPanel.add(new JLabel("Количество:"));
        menuControlPanel.add(quantitySpinner);
        menuControlPanel.add(addToOrderButton);
        menuPanel.add(menuControlPanel, BorderLayout.SOUTH);
        
        // Правая панель - заказ
        JPanel orderPanel = new JPanel(new BorderLayout());
        orderPanel.setBorder(BorderFactory.createTitledBorder("Заказ"));
        orderPanel.add(new JScrollPane(orderTable), BorderLayout.CENTER);
        
        JPanel orderControlPanel = new JPanel(new BorderLayout());
        orderControlPanel.add(removeFromOrderButton, BorderLayout.WEST);
        orderControlPanel.add(totalLabel, BorderLayout.EAST);
        orderPanel.add(orderControlPanel, BorderLayout.SOUTH);
        
        centerSplitPane.setLeftComponent(menuPanel);
        centerSplitPane.setRightComponent(orderPanel);
        centerSplitPane.setDividerLocation(450);
        
        // Нижняя панель с кнопками
        JPanel bottomPanel = new JPanel(new FlowLayout());
        JButton createOrderButton = new JButton("Создать заказ");
        JButton cancelButton = new JButton("Отмена");
        
        bottomPanel.add(createOrderButton);
        bottomPanel.add(cancelButton);
        
        add(topPanel, BorderLayout.NORTH);
        add(centerSplitPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
        
        // Обработчики кнопок
        createOrderButton.addActionListener(e -> createOrder());
        cancelButton.addActionListener(e -> dispose());
    }
    
    private JPanel createClientInfoPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Информация о заказе"));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Выбор постоянного клиента
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Постоянный клиент:"), gbc);
        gbc.gridx = 1;
        panel.add(clientComboBox, gbc);
        gbc.gridx = 2;
        panel.add(newClientButton, gbc);
        
        // Имя клиента (для нового)
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Имя клиента:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        panel.add(clientNameField, gbc);
        
        // Телефон клиента (для нового)
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        panel.add(new JLabel("Телефон:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        panel.add(clientPhoneField, gbc);
        
        // Адрес доставки
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        panel.add(new JLabel("Адрес доставки:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        panel.add(deliveryAddressField, gbc);
        
        // Способ оплаты
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        panel.add(new JLabel("Способ оплаты:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        panel.add(paymentMethodComboBox, gbc);
        
        // Промокод
        if (promotionService != null) {
            gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
            panel.add(new JLabel("Промокод:"), gbc);
            
            JPanel promoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
            promoPanel.add(promoCodeField);
            promoPanel.add(applyPromoButton);
            promoPanel.add(promoStatusLabel);
            
            gbc.gridx = 1; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
            panel.add(promoPanel, gbc);
        }
        
        return panel;
    }
    
    private void setupEventHandlers() {
        clientComboBox.addActionListener(e -> {
            Client selectedClient = (Client) clientComboBox.getSelectedItem();
            if (selectedClient != null) {
                deliveryAddressField.setText(selectedClient.getAddress());
                clientNameField.setText("");
                clientPhoneField.setText("");
                clientNameField.setEnabled(false);
                clientPhoneField.setEnabled(false);
            } else {
                deliveryAddressField.setText("");
                clientNameField.setEnabled(true);
                clientPhoneField.setEnabled(true);
            }
        });
        
        newClientButton.addActionListener(e -> {
            clientComboBox.setSelectedItem(null);
            clientNameField.setEnabled(true);
            clientPhoneField.setEnabled(true);
            clientNameField.requestFocus();
        });
        
        addToOrderButton.addActionListener(e -> addDishToOrder());
        removeFromOrderButton.addActionListener(e -> removeDishFromOrder());
        
        // Обновление состояния кнопок
        menuTable.getSelectionModel().addListSelectionListener(e -> {
            addToOrderButton.setEnabled(menuTable.getSelectedRow() != -1);
        });
        
        orderTable.getSelectionModel().addListSelectionListener(e -> {
            removeFromOrderButton.setEnabled(orderTable.getSelectedRow() != -1);
        });
        
        // Применение промокода
        if (promotionService != null) {
            applyPromoButton.addActionListener(e -> applyPromoCode());
        }
    }
    
    private void loadData() {
        // Загрузка клиентов
        clientComboBox.addItem(null); // Пустой элемент для нового клиента
        List<Client> clients = orderService.getAllClients();
        for (Client client : clients) {
            clientComboBox.addItem(client);
        }
        
        // По умолчанию - новый клиент
        clientComboBox.setSelectedItem(null);
        clientNameField.setEnabled(true);
        clientPhoneField.setEnabled(true);
        
        // Загрузка меню
        List<Dish> dishes = menuService.getAvailableDishes();
        for (Dish dish : dishes) {
            Object[] row = {
                dish.getDishId(),
                dish.getDishName(),
                dish.getCategory(),
                dish.getPrice() + " ₽",
                dish.isAvailable() ? "Да" : "Нет"
            };
            menuTableModel.addRow(row);
        }
        
        // Инициализация состояния кнопок
        addToOrderButton.setEnabled(false);
        removeFromOrderButton.setEnabled(false);
    }
    
    private void addDishToOrder() {
        int selectedRow = menuTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        int dishId = (Integer) menuTableModel.getValueAt(selectedRow, 0);
        Dish dish = menuService.getDishById(dishId);
        int quantity = (Integer) quantitySpinner.getValue();
        
        if (dish != null && dish.isAvailable()) {
            // Проверяем, есть ли уже это блюдо в заказе
            for (int i = 0; i < orderTableModel.getRowCount(); i++) {
                String dishName = (String) orderTableModel.getValueAt(i, 0);
                if (dishName.equals(dish.getDishName())) {
                    // Увеличиваем количество
                    int currentQuantity = (Integer) orderTableModel.getValueAt(i, 2);
                    int newQuantity = currentQuantity + quantity;
                    BigDecimal subtotal = dish.getPrice().multiply(BigDecimal.valueOf(newQuantity));
                    
                    orderTableModel.setValueAt(newQuantity, i, 2);
                    orderTableModel.setValueAt(subtotal + " ₽", i, 3);
                    updateTotal();
                    return;
                }
            }
            
            // Добавляем новое блюдо
            BigDecimal subtotal = dish.getPrice().multiply(BigDecimal.valueOf(quantity));
            Object[] row = {
                dish.getDishName(),
                dish.getPrice() + " ₽",
                quantity,
                subtotal + " ₽"
            };
            orderTableModel.addRow(row);
            updateTotal();
        }
    }
    
    private void removeDishFromOrder() {
        int selectedRow = orderTable.getSelectedRow();
        if (selectedRow != -1) {
            orderTableModel.removeRow(selectedRow);
            updateTotal();
        }
    }
    
    private void updateTotal() {
        BigDecimal total = BigDecimal.ZERO;
        
        for (int i = 0; i < orderTableModel.getRowCount(); i++) {
            String subtotalStr = (String) orderTableModel.getValueAt(i, 3);
            BigDecimal subtotal = new BigDecimal(subtotalStr.replace(" ₽", ""));
            total = total.add(subtotal);
        }
        
        totalLabel.setText("Итого: " + total + " ₽");
    }
    
    private void applyPromoCode() {
        String promoCode = promoCodeField.getText().trim();
        if (promoCode.isEmpty()) {
            promoStatusLabel.setText("Введите промокод");
            promoStatusLabel.setForeground(Color.RED);
            return;
        }
        
        // Вычисляем текущую сумму
        BigDecimal currentTotal = BigDecimal.ZERO;
        for (int i = 0; i < orderTableModel.getRowCount(); i++) {
            String subtotalStr = (String) orderTableModel.getValueAt(i, 3);
            BigDecimal subtotal = new BigDecimal(subtotalStr.replace(" ₽", ""));
            currentTotal = currentTotal.add(subtotal);
        }
        
        // Проверяем промокод
        String validation = promotionService.validatePromoCode(promoCode, currentTotal);
        if (!validation.equals("OK")) {
            promoStatusLabel.setText(validation);
            promoStatusLabel.setForeground(Color.RED);
            return;
        }
        
        // Применяем скидку
        BigDecimal discountedTotal = promotionService.applyPromoCode(promoCode, currentTotal);
        BigDecimal discount = currentTotal.subtract(discountedTotal);
        
        promoStatusLabel.setText("✓ Скидка: " + discount + " ₽");
        promoStatusLabel.setForeground(new Color(39, 174, 96));
        totalLabel.setText("Итого: " + discountedTotal + " ₽ (было: " + currentTotal + " ₽)");
    }
    
    private void createOrder() {
        // Валидация
        Client selectedClient = (Client) clientComboBox.getSelectedItem();
        int clientId;
        
        // Если выбран постоянный клиент
        if (selectedClient != null) {
            clientId = selectedClient.getClientId();
        } else {
            // Создаем нового клиента
            String clientName = clientNameField.getText().trim();
            String clientPhone = clientPhoneField.getText().trim();
            
            if (clientName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Введите имя клиента!");
                clientNameField.requestFocus();
                return;
            }
            
            if (clientPhone.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Введите телефон клиента!");
                clientPhoneField.requestFocus();
                return;
            }
            
            String deliveryAddress = deliveryAddressField.getText().trim();
            if (deliveryAddress.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Укажите адрес доставки!");
                deliveryAddressField.requestFocus();
                return;
            }
            
            // Разделяем имя на фамилию и имя (если есть пробел)
            String family = clientName;
            String name = "";
            if (clientName.contains(" ")) {
                String[] parts = clientName.split(" ", 2);
                family = parts[0];
                name = parts[1];
            }
            
            // Создаем нового клиента
            clientId = orderService.addClient(family, name, clientPhone, deliveryAddress, "");
            
            int option = JOptionPane.showConfirmDialog(
                this,
                "Сохранить клиента как постоянного?",
                "Постоянный клиент",
                JOptionPane.YES_NO_OPTION
            );
            
            if (option == JOptionPane.NO_OPTION) {
                // Если не хотим сохранять как постоянного, можно пометить это
                // (в текущей реализации клиент все равно сохраняется)
            }
        }
        
        String deliveryAddress = deliveryAddressField.getText().trim();
        if (deliveryAddress.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Укажите адрес доставки!");
            return;
        }
        
        if (orderTableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Добавьте блюда в заказ!");
            return;
        }
        
        // Создание заказа
        Order.PaymentMethod paymentMethod = (Order.PaymentMethod) paymentMethodComboBox.getSelectedItem();
        currentOrder = orderService.createOrder(clientId, deliveryAddress, paymentMethod);
        
        // Добавление блюд в заказ
        for (int i = 0; i < orderTableModel.getRowCount(); i++) {
            String dishName = (String) orderTableModel.getValueAt(i, 0);
            int quantity = (Integer) orderTableModel.getValueAt(i, 2);
            
            // Находим блюдо по названию
            List<Dish> dishes = menuService.getAllDishes();
            for (Dish dish : dishes) {
                if (dish.getDishName().equals(dishName)) {
                    orderService.addDishToOrder(currentOrder.getOrderId(), dish.getDishId(), quantity);
                    break;
                }
            }
        }
        
        // Подтверждение заказа (переводим в статус ГОТОВИТСЯ)
        orderService.confirmOrder(currentOrder.getOrderId());
        
        String message = "Заказ №" + currentOrder.getOrderId() + " создан успешно!\nСтатус: ГОТОВИТСЯ";
        
        JOptionPane.showMessageDialog(this, message);
        
        orderCreated = true;
        dispose();
    }
    
    public boolean isOrderCreated() {
        return orderCreated;
    }
    
    public Order getCreatedOrder() {
        return currentOrder;
    }
}