package com.edaizpechi.ui.panels;

import com.edaizpechi.model.Employee;
import com.edaizpechi.service.EmployeeService;
import com.edaizpechi.ui.components.StyledButton;
import com.edaizpechi.ui.components.StyledPanel;
import com.edaizpechi.ui.components.NotificationPanel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Панель управления сотрудниками
 */
public class EmployeePanel extends JPanel {
    private final EmployeeService employeeService;
    
    private JTable employeeTable;
    private DefaultTableModel tableModel;
    private StyledButton addButton;
    private StyledButton editButton;
    private StyledButton deleteButton;
    private JLabel totalEmployeesLabel;
    private JLabel activeEmployeesLabel;
    private JLabel salaryExpensesLabel;
    private JComboBox<String> roleFilterCombo;
    
    public EmployeePanel(EmployeeService employeeService) {
        this.employeeService = employeeService;
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        refreshData();
    }
    
    private void initializeComponents() {
        // Таблица сотрудников
        String[] columnNames = {"ID", "ФИО", "Должность", "Телефон", "Email", "Зарплата", "Статус", "Дата найма"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        employeeTable = new JTable(tableModel);
        employeeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        employeeTable.setRowHeight(30);
        employeeTable.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        
        // Цветное выделение статусов
        employeeTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (column == 6 && !isSelected) {
                    String status = value.toString();
                    if (status.contains("Работает")) {
                        c.setBackground(new Color(46, 204, 113, 30));
                    } else if (status.contains("отпуске") || status.contains("больничном")) {
                        c.setBackground(new Color(241, 196, 15, 30));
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
        addButton = StyledButton.createSuccessButton("➕ Добавить сотрудника");
        editButton = StyledButton.createPrimaryButton("✏️ Изменить");
        deleteButton = StyledButton.createDangerButton("🗑️ Удалить");
        
        addButton.setPreferredSize(new Dimension(200, 35));
        editButton.setPreferredSize(new Dimension(130, 35));
        deleteButton.setPreferredSize(new Dimension(130, 35));
        
        // Фильтр по должности
        roleFilterCombo = new JComboBox<>(new String[]{
            "Все должности", "Курьер", "Менеджер", "Оператор", "Повар", "Администратор", "Кладовщик"
        });
        
        // Метки статистики
        totalEmployeesLabel = new JLabel("👥 Всего сотрудников: 0");
        activeEmployeesLabel = new JLabel("✓ Работающих: 0");
        salaryExpensesLabel = new JLabel("💰 Фонд зарплаты: 0 ₽");
        
        totalEmployeesLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        activeEmployeesLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        salaryExpensesLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        
        totalEmployeesLabel.setForeground(new Color(52, 73, 94));
        activeEmployeesLabel.setForeground(new Color(46, 204, 113));
        salaryExpensesLabel.setForeground(new Color(230, 126, 34));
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
        buttonPanel.add(Box.createHorizontalStrut(20));
        buttonPanel.add(new JLabel("Фильтр:"));
        buttonPanel.add(roleFilterCombo);
        
        topPanel.add(buttonPanel, BorderLayout.CENTER);
        
        // Центральная панель
        StyledPanel centerPanel = new StyledPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(new JScrollPane(employeeTable), BorderLayout.CENTER);
        
        // Нижняя панель
        StyledPanel bottomPanel = new StyledPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.add(totalEmployeesLabel);
        bottomPanel.add(Box.createHorizontalStrut(20));
        bottomPanel.add(activeEmployeesLabel);
        bottomPanel.add(Box.createHorizontalStrut(20));
        bottomPanel.add(salaryExpensesLabel);
        
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void setupEventHandlers() {
        addButton.addActionListener(e -> addEmployee());
        editButton.addActionListener(e -> editEmployee());
        deleteButton.addActionListener(e -> deleteEmployee());
        roleFilterCombo.addActionListener(e -> refreshData());
        
        employeeTable.getSelectionModel().addListSelectionListener(e -> {
            boolean hasSelection = employeeTable.getSelectedRow() != -1;
            editButton.setEnabled(hasSelection);
            deleteButton.setEnabled(hasSelection);
        });
    }
    
    private void addEmployee() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        
        JTextField nameField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField emailField = new JTextField();
        JComboBox<Employee.EmployeeRole> roleCombo = new JComboBox<>(Employee.EmployeeRole.values());
        JTextField salaryField = new JTextField("30000");
        
        panel.add(new JLabel("ФИО:"));
        panel.add(nameField);
        panel.add(new JLabel("Телефон:"));
        panel.add(phoneField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Должность:"));
        panel.add(roleCombo);
        panel.add(new JLabel("Зарплата (₽):"));
        panel.add(salaryField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Добавить сотрудника", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                String name = nameField.getText().trim();
                String phone = phoneField.getText().trim();
                String email = emailField.getText().trim();
                Employee.EmployeeRole role = (Employee.EmployeeRole) roleCombo.getSelectedItem();
                BigDecimal salary = new BigDecimal(salaryField.getText());
                
                if (name.isEmpty() || phone.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Заполните обязательные поля!");
                    return;
                }
                
                Employee newEmployee = employeeService.addEmployee(name, phone, email, role, salary);
                refreshData();
                
                // Показываем сгенерированные данные для входа
                String credentials = "Сотрудник добавлен!\n\n" +
                                   "Данные для входа в систему:\n" +
                                   "━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                                   "Логин: " + newEmployee.getUsername() + "\n" +
                                   "Пароль: " + newEmployee.getPassword() + "\n" +
                                   "━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n" +
                                   "⚠️ Сохраните эти данные!\n" +
                                   "Передайте их сотруднику для входа в систему.";
                
                JTextArea textArea = new JTextArea(credentials);
                textArea.setEditable(false);
                textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
                textArea.setBackground(new Color(245, 245, 245));
                textArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                
                JOptionPane.showMessageDialog(this, 
                    new JScrollPane(textArea), 
                    "Учетные данные созданы", 
                    JOptionPane.INFORMATION_MESSAGE);
                
                JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
                if (parentFrame != null) {
                    NotificationPanel.showSuccess(parentFrame, "Сотрудник добавлен");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Неверный формат зарплаты!");
            }
        }
    }
    
    private void editEmployee() {
        int selectedRow = employeeTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        int id = (Integer) tableModel.getValueAt(selectedRow, 0);
        Employee employee = employeeService.getEmployeeById(id);
        if (employee == null) return;
        
        JPanel panel = new JPanel(new GridLayout(7, 2, 10, 10));
        
        JTextField nameField = new JTextField(employee.getFullName());
        JTextField phoneField = new JTextField(employee.getPhone());
        JTextField emailField = new JTextField(employee.getEmail() != null ? employee.getEmail() : "");
        JComboBox<Employee.EmployeeRole> roleCombo = new JComboBox<>(Employee.EmployeeRole.values());
        roleCombo.setSelectedItem(employee.getRole());
        JTextField salaryField = new JTextField(employee.getSalary() != null ? employee.getSalary().toString() : "0");
        JComboBox<Employee.EmployeeStatus> statusCombo = new JComboBox<>(Employee.EmployeeStatus.values());
        statusCombo.setSelectedItem(employee.getStatus());
        
        panel.add(new JLabel("ФИО:"));
        panel.add(nameField);
        panel.add(new JLabel("Телефон:"));
        panel.add(phoneField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Должность:"));
        panel.add(roleCombo);
        panel.add(new JLabel("Зарплата (₽):"));
        panel.add(salaryField);
        panel.add(new JLabel("Статус:"));
        panel.add(statusCombo);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Изменить данные сотрудника", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                employee.setFullName(nameField.getText().trim());
                employee.setPhone(phoneField.getText().trim());
                employee.setEmail(emailField.getText().trim());
                employee.setRole((Employee.EmployeeRole) roleCombo.getSelectedItem());
                employee.setSalary(new BigDecimal(salaryField.getText()));
                employee.setStatus((Employee.EmployeeStatus) statusCombo.getSelectedItem());
                
                employeeService.updateEmployee(employee);
                refreshData();
                
                JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
                if (parentFrame != null) {
                    NotificationPanel.showSuccess(parentFrame, "Данные обновлены");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Неверный формат зарплаты!");
            }
        }
    }
    
    private void deleteEmployee() {
        int selectedRow = employeeTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        int id = (Integer) tableModel.getValueAt(selectedRow, 0);
        String name = (String) tableModel.getValueAt(selectedRow, 1);
        
        int option = JOptionPane.showConfirmDialog(this, 
            "Удалить сотрудника " + name + "?", "Подтверждение", JOptionPane.YES_NO_OPTION);
        
        if (option == JOptionPane.YES_OPTION) {
            employeeService.deleteEmployee(id);
            refreshData();
            
            JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
            if (parentFrame != null) {
                NotificationPanel.showSuccess(parentFrame, "Сотрудник удален");
            }
        }
    }
    
    public void refreshData() {
        tableModel.setRowCount(0);
        
        String filter = (String) roleFilterCombo.getSelectedItem();
        List<Employee> employees;
        
        if ("Все должности".equals(filter)) {
            employees = employeeService.getAllEmployees();
        } else {
            Employee.EmployeeRole role = Employee.EmployeeRole.valueOf(filter.toUpperCase());
            employees = employeeService.getEmployeesByRole(role);
        }
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        int activeCount = 0;
        
        for (Employee emp : employees) {
            if (emp.getStatus() == Employee.EmployeeStatus.РАБОТАЕТ) {
                activeCount++;
            }
            
            Object[] row = {
                emp.getEmployeeId(),
                emp.getFullName(),
                emp.getRole().toString(),
                emp.getPhone(),
                emp.getEmail() != null ? emp.getEmail() : "-",
                emp.getSalary() != null ? emp.getSalary() + " ₽" : "-",
                emp.getStatus().toString(),
                emp.getHireDate() != null ? emp.getHireDate().format(formatter) : "-"
            };
            
            tableModel.addRow(row);
        }
        
        totalEmployeesLabel.setText("👥 Всего сотрудников: " + employees.size());
        activeEmployeesLabel.setText("✓ Работающих: " + activeCount);
        salaryExpensesLabel.setText("💰 Фонд зарплаты: " + employeeService.getTotalSalaryExpenses() + " ₽");
        
        employeeTable.clearSelection();
        editButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }
}
