package com.edaizpechi.ui.panels;

import com.edaizpechi.model.*;
import com.edaizpechi.service.OrderService;
import com.edaizpechi.ui.dialogs.ClientDialog;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Панель управления клиентами
 */
public class ClientPanel extends JPanel {
    private final OrderService orderService;
    
    private JTable clientsTable;
    private DefaultTableModel tableModel;
    private JButton addClientButton;
    private JButton editClientButton;
    private JButton viewOrdersButton;
    private JTextField searchField;
    private JLabel totalClientsLabel;
    private JLabel activeClientsLabel;
    
    public ClientPanel(OrderService orderService) {
        this.orderService = orderService;
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        refreshData();
    }
    
    private void initializeComponents() {
        // Таблица клиентов
        String[] columnNames = {"ID", "Фамилия", "Имя", "Телефон", "Адрес", "Email", "Дата регистрации", "Заказов"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        clientsTable = new JTable(tableModel);
        clientsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        clientsTable.getTableHeader().setReorderingAllowed(false);
        
        // Настройка ширины колонок
        clientsTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        clientsTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        clientsTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        clientsTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        clientsTable.getColumnModel().getColumn(4).setPreferredWidth(200);
        clientsTable.getColumnModel().getColumn(5).setPreferredWidth(150);
        clientsTable.getColumnModel().getColumn(6).setPreferredWidth(100);
        clientsTable.getColumnModel().getColumn(7).setPreferredWidth(70);
        
        // Кнопки
        addClientButton = new JButton("Добавить клиента");
        editClientButton = new JButton("Редактировать");
        viewOrdersButton = new JButton("Заказы клиента");
        
        // Поиск
        searchField = new JTextField(20);
        
        // Метки статистики
        totalClientsLabel = new JLabel("Всего клиентов: 0");
        activeClientsLabel = new JLabel("Активных: 0");
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Верхняя панель с кнопками и поиском
        JPanel topPanel = new JPanel(new BorderLayout());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.add(addClientButton);
        buttonPanel.add(editClientButton);
        buttonPanel.add(viewOrdersButton);
        
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.add(new JLabel("Поиск:"));
        searchPanel.add(searchField);
        
        topPanel.add(buttonPanel, BorderLayout.WEST);
        topPanel.add(searchPanel, BorderLayout.EAST);
        
        // Центральная панель с таблицей
        JScrollPane scrollPane = new JScrollPane(clientsTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Постоянные клиенты (2+ заказов)"));
        
        // Нижняя панель со статистикой
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomPanel.add(totalClientsLabel);
        bottomPanel.add(Box.createHorizontalStrut(20));
        bottomPanel.add(activeClientsLabel);
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void setupEventHandlers() {
        addClientButton.addActionListener(e -> showAddClientDialog());
        
        editClientButton.addActionListener(e -> showEditClientDialog());
        
        viewOrdersButton.addActionListener(e -> showClientOrders());
        
        // Поиск по мере ввода
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refreshData(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { refreshData(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { refreshData(); }
        });
        
        // Двойной клик для редактирования
        clientsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showEditClientDialog();
                }
            }
        });
        
        // Обновление состояния кнопок при выборе строки
        clientsTable.getSelectionModel().addListSelectionListener(e -> {
            boolean hasSelection = clientsTable.getSelectedRow() != -1;
            editClientButton.setEnabled(hasSelection);
            viewOrdersButton.setEnabled(hasSelection);
        });
    }
    
    private void showAddClientDialog() {
        ClientDialog dialog = new ClientDialog(
            (JFrame) SwingUtilities.getWindowAncestor(this),
            "Добавить клиента",
            null
        );
        dialog.setVisible(true);
        
        if (dialog.isConfirmed()) {
            Client newClient = dialog.getClient();
            orderService.addClient(
                newClient.getFamily(),
                newClient.getName(),
                newClient.getPhone(),
                newClient.getAddress(),
                newClient.getEmail()
            );
            refreshData();
            JOptionPane.showMessageDialog(this, "Клиент добавлен!");
        }
    }
    
    private void showEditClientDialog() {
        int selectedRow = clientsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Выберите клиента для редактирования!");
            return;
        }
        
        int clientId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Client client = orderService.getClientById(clientId);
        
        if (client != null) {
            ClientDialog dialog = new ClientDialog(
                (JFrame) SwingUtilities.getWindowAncestor(this),
                "Редактировать клиента",
                client
            );
            dialog.setVisible(true);
            
            if (dialog.isConfirmed()) {
                Client updatedClient = dialog.getClient();
                client.setFamily(updatedClient.getFamily());
                client.setName(updatedClient.getName());
                client.setPhone(updatedClient.getPhone());
                client.setAddress(updatedClient.getAddress());
                client.setEmail(updatedClient.getEmail());
                
                refreshData();
                JOptionPane.showMessageDialog(this, "Данные клиента обновлены!");
            }
        }
    }
    
    private void showClientOrders() {
        int selectedRow = clientsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Выберите клиента!");
            return;
        }
        
        int clientId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Client client = orderService.getClientById(clientId);
        List<Order> orders = orderService.getOrdersByClient(clientId);
        
        if (orders.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "У клиента " + client.getFullName() + " нет заказов.");
            return;
        }
        
        // Создаем диалог со списком заказов
        JDialog ordersDialog = new JDialog(
            (JFrame) SwingUtilities.getWindowAncestor(this),
            "Заказы клиента: " + client.getFullName(),
            true
        );
        ordersDialog.setSize(600, 400);
        ordersDialog.setLocationRelativeTo(this);
        
        String[] orderColumns = {"№ Заказа", "Дата", "Сумма", "Статус"};
        DefaultTableModel orderTableModel = new DefaultTableModel(orderColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        for (Order order : orders) {
            Object[] row = {
                order.getOrderId(),
                order.getOrderDate().format(formatter),
                order.getTotalAmount() + " ₽",
                order.getStatus().toString()
            };
            orderTableModel.addRow(row);
        }
        
        JTable orderTable = new JTable(orderTableModel);
        JScrollPane scrollPane = new JScrollPane(orderTable);
        
        ordersDialog.add(scrollPane);
        ordersDialog.setVisible(true);
    }
    
    public void refreshData() {
        // Очистка таблицы
        tableModel.setRowCount(0);
        
        // Получение клиентов с учетом поиска
        List<Client> clients = orderService.getAllClients();
        String searchText = searchField.getText().trim().toLowerCase();
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        int regularClientsCount = 0; // Постоянные клиенты (>= 2 заказов)
        
        for (Client client : clients) {
            // Проверяем количество заказов клиента
            List<Order> clientOrders = orderService.getOrdersByClient(client.getClientId());
            int orderCount = clientOrders.size();
            
            // Показываем только постоянных клиентов (>= 2 заказов)
            if (orderCount < 2) {
                continue;
            }
            
            // Фильтрация по поисковому запросу
            if (!searchText.isEmpty()) {
                String clientInfo = (client.getFamily() + " " + client.getName() + " " + 
                                   client.getPhone() + " " + client.getEmail()).toLowerCase();
                if (!clientInfo.contains(searchText)) {
                    continue;
                }
            }
            
            regularClientsCount++;
            
            Object[] row = {
                client.getClientId(),
                client.getFamily(),
                client.getName(),
                client.getPhone(),
                client.getAddress(),
                client.getEmail(),
                client.getRegistrationDate().format(formatter),
                orderCount // Количество заказов
            };
            
            tableModel.addRow(row);
        }
        
        // Обновление статистики
        totalClientsLabel.setText("Всего клиентов: " + clients.size());
        activeClientsLabel.setText("Постоянных клиентов: " + regularClientsCount);
        
        // Сброс выделения
        clientsTable.clearSelection();
        editClientButton.setEnabled(false);
        viewOrdersButton.setEnabled(false);
    }
}