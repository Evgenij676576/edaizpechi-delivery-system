package com.edaizpechi.ui.panels;

import com.edaizpechi.service.DataPersistenceService;
import com.edaizpechi.ui.components.StyledButton;
import com.edaizpechi.ui.components.StyledPanel;
import com.edaizpechi.ui.components.NotificationPanel;
import javax.swing.*;
import java.awt.*;

/**
 * Панель настроек приложения
 */
public class SettingsPanel extends JPanel {
    private DataPersistenceService dataPersistenceService;
    private com.edaizpechi.service.MenuService menuService;
    private com.edaizpechi.service.OrderService orderService;
    private com.edaizpechi.service.DeliveryService deliveryService;
    private com.edaizpechi.service.RestaurantService restaurantService;
    private com.edaizpechi.service.EmployeeService employeeService;
    
    private JCheckBox autoSaveCheckBox;
    private JCheckBox notificationsCheckBox;
    private JCheckBox soundCheckBox;
    private JSpinner autoSaveIntervalSpinner;
    private JComboBox<String> themeComboBox;
    private JTextField companyNameField;
    private JTextField companyPhoneField;
    private JTextField companyAddressField;
    
    public SettingsPanel() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }
    
    public void setDataPersistenceService(DataPersistenceService service) {
        this.dataPersistenceService = service;
    }
    
    public void setServices(com.edaizpechi.service.MenuService menuService,
                           com.edaizpechi.service.OrderService orderService,
                           com.edaizpechi.service.DeliveryService deliveryService,
                           com.edaizpechi.service.RestaurantService restaurantService,
                           com.edaizpechi.service.EmployeeService employeeService) {
        this.menuService = menuService;
        this.orderService = orderService;
        this.deliveryService = deliveryService;
        this.restaurantService = restaurantService;
        this.employeeService = employeeService;
    }
    
    private void initializeComponents() {
        // Чекбоксы
        autoSaveCheckBox = new JCheckBox("Автоматическое сохранение данных", true);
        notificationsCheckBox = new JCheckBox("Показывать уведомления", true);
        soundCheckBox = new JCheckBox("Звуковые уведомления", false);
        
        // Интервал автосохранения
        autoSaveIntervalSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 60, 1));
        
        // Тема оформления
        themeComboBox = new JComboBox<>(new String[]{"Светлая", "Темная", "Системная"});
        
        // Информация о компании
        companyNameField = new JTextField("ЕДА ИЗ ПЕЧИ");
        companyPhoneField = new JTextField("+7-900-000-00-00");
        companyAddressField = new JTextField("г. Заречный, ул. Ленина, 1");
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 245, 245));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setOpaque(false);
        
        // Общие настройки
        mainPanel.add(createSection("⚙️ Общие настройки", createGeneralSettings()));
        mainPanel.add(Box.createVerticalStrut(15));
        
        // Настройки уведомлений
        mainPanel.add(createSection("🔔 Уведомления", createNotificationSettings()));
        mainPanel.add(Box.createVerticalStrut(15));
        
        // Информация о компании
        mainPanel.add(createSection("🏢 Информация о компании", createCompanyInfo()));
        mainPanel.add(Box.createVerticalStrut(15));
        
        // Кнопки действий
        mainPanel.add(createActionsPanel());
        
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private JPanel createSection(String title, JPanel content) {
        StyledPanel section = new StyledPanel(new BorderLayout(10, 10));
        section.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        titleLabel.setForeground(new Color(52, 73, 94));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        section.add(titleLabel, BorderLayout.NORTH);
        section.add(content, BorderLayout.CENTER);
        
        return section;
    }
    
    private JPanel createGeneralSettings() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setOpaque(false);
        
        panel.add(autoSaveCheckBox);
        JPanel intervalPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        intervalPanel.setOpaque(false);
        intervalPanel.add(new JLabel("Интервал (мин):"));
        intervalPanel.add(autoSaveIntervalSpinner);
        panel.add(intervalPanel);
        
        panel.add(new JLabel("Тема оформления:"));
        panel.add(themeComboBox);
        
        return panel;
    }
    
    private JPanel createNotificationSettings() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 10, 10));
        panel.setOpaque(false);
        
        panel.add(notificationsCheckBox);
        panel.add(soundCheckBox);
        
        return panel;
    }
    
    private JPanel createCompanyInfo() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setOpaque(false);
        
        panel.add(new JLabel("Название:"));
        panel.add(companyNameField);
        
        panel.add(new JLabel("Телефон:"));
        panel.add(companyPhoneField);
        
        panel.add(new JLabel("Адрес:"));
        panel.add(companyAddressField);
        
        return panel;
    }
    
    private JPanel createActionsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        panel.setOpaque(false);
        
        StyledButton saveButton = StyledButton.createSuccessButton("💾 Сохранить настройки");
        StyledButton resetButton = StyledButton.createWarningButton("🔄 Сбросить");
        StyledButton backupButton = StyledButton.createInfoButton("📦 Создать резервную копию");
        
        saveButton.setPreferredSize(new Dimension(200, 40));
        resetButton.setPreferredSize(new Dimension(150, 40));
        backupButton.setPreferredSize(new Dimension(230, 40));
        
        saveButton.addActionListener(e -> saveSettings());
        resetButton.addActionListener(e -> resetSettings());
        backupButton.addActionListener(e -> createBackup());
        
        panel.add(saveButton);
        panel.add(resetButton);
        panel.add(backupButton);
        
        return panel;
    }
    
    private void setupEventHandlers() {
        autoSaveCheckBox.addActionListener(e -> {
            autoSaveIntervalSpinner.setEnabled(autoSaveCheckBox.isSelected());
        });
    }
    
    private void saveSettings() {
        JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        if (parentFrame != null) {
            NotificationPanel.showSuccess(parentFrame, "Настройки сохранены");
        }
    }
    
    private void resetSettings() {
        int option = JOptionPane.showConfirmDialog(
            this,
            "Сбросить все настройки к значениям по умолчанию?",
            "Подтверждение",
            JOptionPane.YES_NO_OPTION
        );
        
        if (option == JOptionPane.YES_OPTION) {
            autoSaveCheckBox.setSelected(true);
            notificationsCheckBox.setSelected(true);
            soundCheckBox.setSelected(false);
            autoSaveIntervalSpinner.setValue(5);
            themeComboBox.setSelectedIndex(0);
            companyNameField.setText("ЕДА ИЗ ПЕЧИ");
            companyPhoneField.setText("+7-900-000-00-00");
            companyAddressField.setText("г. Заречный, ул. Ленина, 1");
            
            JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
            if (parentFrame != null) {
                NotificationPanel.showInfo(parentFrame, "Настройки сброшены");
            }
        }
    }
    
    private void createBackup() {
        JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        
        if (dataPersistenceService == null) {
            if (parentFrame != null) {
                NotificationPanel.showError(parentFrame, "Сервис сохранения недоступен");
            }
            return;
        }
        
        if (menuService == null || orderService == null || deliveryService == null || restaurantService == null) {
            if (parentFrame != null) {
                NotificationPanel.showError(parentFrame, "Не все сервисы инициализированы");
            }
            return;
        }
        
        try {
            dataPersistenceService.createBackup();
            if (parentFrame != null) {
                NotificationPanel.showSuccess(parentFrame, "Резервная копия создана успешно");
            }
        } catch (Exception ex) {
            if (parentFrame != null) {
                NotificationPanel.showError(parentFrame, "Ошибка создания резервной копии: " + ex.getMessage());
            }
        }
    }
    
    public void refreshData() {
        // Обновление данных при необходимости
    }
}
