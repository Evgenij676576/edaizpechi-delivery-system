package com.edaizpechi.ui.panels;

import com.edaizpechi.model.Vehicle;
import com.edaizpechi.service.VehicleService;
import com.edaizpechi.ui.components.StyledButton;
import com.edaizpechi.ui.components.StyledPanel;
import com.edaizpechi.ui.components.NotificationPanel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Панель управления транспортным парком
 */
public class VehiclePanel extends JPanel {
    private final VehicleService vehicleService;
    
    private JTable vehicleTable;
    private DefaultTableModel tableModel;
    private StyledButton addButton;
    private StyledButton editButton;
    private StyledButton deleteButton;
    private StyledButton maintenanceButton;
    private JLabel totalVehiclesLabel;
    private JLabel activeVehiclesLabel;
    
    public VehiclePanel(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        refreshData();
    }
    
    private void initializeComponents() {
        // Таблица транспорта
        String[] columnNames = {"ID", "Марка", "Модель", "Гос.номер", "Год", "Пробег", "Статус", "След.ТО"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vehicleTable = new JTable(tableModel);
        vehicleTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        vehicleTable.setRowHeight(30);
        vehicleTable.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        
        // Цветное выделение статусов
        vehicleTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (column == 6 && !isSelected) {
                    String status = value.toString();
                    if (status.contains("АКТИВЕН")) {
                        c.setBackground(new Color(46, 204, 113, 30));
                    } else if (status.contains("РЕМОНТЕ")) {
                        c.setBackground(new Color(230, 126, 34, 30));
                    } else {
                        c.setBackground(new Color(231, 76, 60, 30));
                    }
                } else if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(245, 245, 245));
                }
                
                return c;
            }
        });
        
        // Кнопки
        addButton = StyledButton.createSuccessButton("➕ Добавить ТС");
        editButton = StyledButton.createPrimaryButton("✏️ Изменить");
        deleteButton = StyledButton.createDangerButton("🗑️ Удалить");
        maintenanceButton = StyledButton.createWarningButton("🔧 ТО");
        
        addButton.setPreferredSize(new Dimension(150, 35));
        editButton.setPreferredSize(new Dimension(130, 35));
        deleteButton.setPreferredSize(new Dimension(130, 35));
        maintenanceButton.setPreferredSize(new Dimension(100, 35));
        
        // Метки статистики
        totalVehiclesLabel = new JLabel("🚗 Всего ТС: 0");
        activeVehiclesLabel = new JLabel("✓ Активных: 0");
        totalVehiclesLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        activeVehiclesLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        totalVehiclesLabel.setForeground(new Color(52, 73, 94));
        activeVehiclesLabel.setForeground(new Color(46, 204, 113));
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 245));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Верхняя панель
        StyledPanel topPanel = new StyledPanel(new BorderLayout(10, 10));
        topPanel.setBackground(Color.WHITE);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setOpaque(false);
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(maintenanceButton);
        
        topPanel.add(buttonPanel, BorderLayout.WEST);
        
        // Центральная панель
        StyledPanel centerPanel = new StyledPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(new JScrollPane(vehicleTable), BorderLayout.CENTER);
        
        // Нижняя панель
        StyledPanel bottomPanel = new StyledPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.add(totalVehiclesLabel);
        bottomPanel.add(Box.createHorizontalStrut(20));
        bottomPanel.add(activeVehiclesLabel);
        
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void setupEventHandlers() {
        addButton.addActionListener(e -> addVehicle());
        editButton.addActionListener(e -> editVehicle());
        deleteButton.addActionListener(e -> deleteVehicle());
        maintenanceButton.addActionListener(e -> scheduleMaintenance());
        
        vehicleTable.getSelectionModel().addListSelectionListener(e -> {
            boolean hasSelection = vehicleTable.getSelectedRow() != -1;
            editButton.setEnabled(hasSelection);
            deleteButton.setEnabled(hasSelection);
            maintenanceButton.setEnabled(hasSelection);
        });
    }
    
    private void addVehicle() {
        JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        JTextField brandField = new JTextField();
        JTextField modelField = new JTextField();
        JTextField regNumberField = new JTextField();
        JTextField yearField = new JTextField(String.valueOf(LocalDate.now().getYear()));
        JTextField mileageField = new JTextField("0");
        
        panel.add(new JLabel("Марка:"));
        panel.add(brandField);
        panel.add(new JLabel("Модель:"));
        panel.add(modelField);
        panel.add(new JLabel("Гос. номер:"));
        panel.add(regNumberField);
        panel.add(new JLabel("Год выпуска:"));
        panel.add(yearField);
        panel.add(new JLabel("Пробег (км):"));
        panel.add(mileageField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Добавить транспортное средство", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                String brand = brandField.getText().trim();
                String model = modelField.getText().trim();
                String regNumber = regNumberField.getText().trim();
                int year = Integer.parseInt(yearField.getText());
                BigDecimal mileage = new BigDecimal(mileageField.getText());
                
                vehicleService.addVehicle(brand, model, regNumber, year, mileage);
                refreshData();
                
                if (parentFrame != null) {
                    NotificationPanel.showSuccess(parentFrame, "Транспортное средство добавлено");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Неверный формат числа!");
            }
        }
    }
    
    private void editVehicle() {
        int selectedRow = vehicleTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        int id = (Integer) tableModel.getValueAt(selectedRow, 0);
        Vehicle vehicle = vehicleService.getVehicleById(id);
        if (vehicle == null) return;
        
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        JTextField brandField = new JTextField(vehicle.getBrand());
        JTextField modelField = new JTextField(vehicle.getModel());
        JTextField regNumberField = new JTextField(vehicle.getRegistrationNumber());
        JTextField yearField = new JTextField(String.valueOf(vehicle.getYear()));
        JTextField mileageField = new JTextField(vehicle.getMileage().toString());
        JComboBox<Vehicle.VehicleStatus> statusCombo = new JComboBox<>(Vehicle.VehicleStatus.values());
        statusCombo.setSelectedItem(vehicle.getStatus());
        
        panel.add(new JLabel("Марка:"));
        panel.add(brandField);
        panel.add(new JLabel("Модель:"));
        panel.add(modelField);
        panel.add(new JLabel("Гос. номер:"));
        panel.add(regNumberField);
        panel.add(new JLabel("Год выпуска:"));
        panel.add(yearField);
        panel.add(new JLabel("Пробег (км):"));
        panel.add(mileageField);
        panel.add(new JLabel("Статус:"));
        panel.add(statusCombo);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Изменить ТС", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                vehicle.setBrand(brandField.getText().trim());
                vehicle.setModel(modelField.getText().trim());
                vehicle.setRegistrationNumber(regNumberField.getText().trim());
                vehicle.setYear(Integer.parseInt(yearField.getText()));
                vehicle.setMileage(new BigDecimal(mileageField.getText()));
                vehicle.setStatus((Vehicle.VehicleStatus) statusCombo.getSelectedItem());
                
                refreshData();
                
                JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
                if (parentFrame != null) {
                    NotificationPanel.showSuccess(parentFrame, "ТС обновлено");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Неверный формат числа!");
            }
        }
    }
    
    private void deleteVehicle() {
        int selectedRow = vehicleTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        int id = (Integer) tableModel.getValueAt(selectedRow, 0);
        
        int option = JOptionPane.showConfirmDialog(this, 
            "Удалить транспортное средство?", "Подтверждение", JOptionPane.YES_NO_OPTION);
        
        if (option == JOptionPane.YES_OPTION) {
            vehicleService.deleteVehicle(id);
            refreshData();
            
            JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
            if (parentFrame != null) {
                NotificationPanel.showSuccess(parentFrame, "ТС удалено");
            }
        }
    }
    
    private void scheduleMaintenance() {
        int selectedRow = vehicleTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        int id = (Integer) tableModel.getValueAt(selectedRow, 0);
        Vehicle vehicle = vehicleService.getVehicleById(id);
        if (vehicle == null) return;
        
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        JTextField dateField = new JTextField(LocalDate.now().plusMonths(6).toString());
        JTextField mileageField = new JTextField(vehicle.getMileage().add(new BigDecimal("10000")).toString());
        
        panel.add(new JLabel("Дата следующего ТО:"));
        panel.add(dateField);
        panel.add(new JLabel("Пробег при ТО:"));
        panel.add(mileageField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Запланировать ТО", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                LocalDate nextTO = LocalDate.parse(dateField.getText());
                vehicle.setNextMaintenanceDate(nextTO);
                vehicle.setLastMaintenanceDate(LocalDate.now());
                
                refreshData();
                
                JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
                if (parentFrame != null) {
                    NotificationPanel.showSuccess(parentFrame, "ТО запланировано");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Неверный формат даты!");
            }
        }
    }
    
    public void refreshData() {
        tableModel.setRowCount(0);
        
        List<Vehicle> vehicles = vehicleService.getAllVehicles();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        
        int activeCount = 0;
        
        for (Vehicle v : vehicles) {
            if (v.getStatus() == Vehicle.VehicleStatus.АКТИВЕН) {
                activeCount++;
            }
            
            String nextTO = v.getNextMaintenanceDate() != null ? 
                v.getNextMaintenanceDate().format(formatter) : "-";
            
            Object[] row = {
                v.getVehicleId(),
                v.getBrand(),
                v.getModel(),
                v.getRegistrationNumber(),
                v.getYear(),
                v.getMileage() + " км",
                v.getStatus().toString(),
                nextTO
            };
            
            tableModel.addRow(row);
        }
        
        totalVehiclesLabel.setText("🚗 Всего ТС: " + vehicles.size());
        activeVehiclesLabel.setText("✓ Активных: " + activeCount);
        
        vehicleTable.clearSelection();
        editButton.setEnabled(false);
        deleteButton.setEnabled(false);
        maintenanceButton.setEnabled(false);
    }
}
