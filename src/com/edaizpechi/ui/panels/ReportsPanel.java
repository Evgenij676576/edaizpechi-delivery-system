package com.edaizpechi.ui.panels;

import com.edaizpechi.model.Client;
import com.edaizpechi.model.Order;
import com.edaizpechi.service.OrderService;
import com.edaizpechi.service.ReceiptService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Панель отчетов и аналитики
 */
public class ReportsPanel extends JPanel {
    private final OrderService orderService;
    private final ReceiptService receiptService;
    
    private JLabel totalSalesLabel;
    private JLabel todaySalesLabel;
    private JLabel totalOrdersLabel;
    private JLabel todayOrdersLabel;
    private JLabel avgOrderValueLabel;
    private JTextArea statusStatsArea;
    private JTextArea dailyStatsArea;
    private JButton refreshButton;
    private JButton exportAllReceiptsButton;
    private JButton viewReceiptButton;
    private JTable receiptsTable;
    private DefaultTableModel receiptsTableModel;
    private JLabel totalEarningsLabel;
    
    public ReportsPanel(OrderService orderService) {
        this.orderService = orderService;
        this.receiptService = new ReceiptService();
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        refreshData();
    }
    
    private void initializeComponents() {
        // Метки для основной статистики
        totalSalesLabel = new JLabel("0 ₽");
        todaySalesLabel = new JLabel("0 ₽");
        totalOrdersLabel = new JLabel("0");
        todayOrdersLabel = new JLabel("0");
        avgOrderValueLabel = new JLabel("0 ₽");
        
        // Области для детальной статистики
        statusStatsArea = new JTextArea(8, 30);
        statusStatsArea.setEditable(false);
        statusStatsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        
        dailyStatsArea = new JTextArea(8, 30);
        dailyStatsArea.setEditable(false);
        dailyStatsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        
        // Таблица чеков
        String[] receiptColumns = {"№ Заказа", "Дата", "Клиент", "Сумма", "Статус", "Чек"};
        receiptsTableModel = new DefaultTableModel(receiptColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        receiptsTable = new JTable(receiptsTableModel);
        receiptsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        refreshButton = new JButton("Обновить отчеты");
        exportAllReceiptsButton = new JButton("💾 Выгрузить все чеки");
        viewReceiptButton = new JButton("📄 Просмотр чека");
        
        totalEarningsLabel = new JLabel("Общий заработок: 0.00 ₽");
        totalEarningsLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        totalEarningsLabel.setForeground(new Color(46, 204, 113));
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Верхняя панель с кнопками
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topPanel.add(refreshButton);
        
        // Основная панель с отчетами
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.BOTH;
        
        // Панель основной статистики
        JPanel summaryPanel = createSummaryPanel();
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.weightx = 1.0; gbc.weighty = 0.2;
        mainPanel.add(summaryPanel, gbc);
        
        // Панель статистики по статусам
        JPanel statusPanel = createStatusPanel();
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1; gbc.weightx = 0.5; gbc.weighty = 0.3;
        mainPanel.add(statusPanel, gbc);
        
        // Панель ежедневной статистики
        JPanel dailyPanel = createDailyPanel();
        gbc.gridx = 1; gbc.gridy = 1; gbc.gridwidth = 1; gbc.weightx = 0.5; gbc.weighty = 0.3;
        mainPanel.add(dailyPanel, gbc);
        
        // Панель чеков
        JPanel receiptsPanel = createReceiptsPanel();
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.weightx = 1.0; gbc.weighty = 0.5;
        mainPanel.add(receiptsPanel, gbc);
        
        add(topPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private JPanel createSummaryPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Общая статистика"));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Создаем карточки статистики
        JPanel salesCard = createStatCard("Общие продажи", totalSalesLabel, new Color(52, 152, 219));
        JPanel todaySalesCard = createStatCard("Продажи за сегодня", todaySalesLabel, new Color(46, 204, 113));
        JPanel ordersCard = createStatCard("Всего заказов", totalOrdersLabel, new Color(155, 89, 182));
        JPanel todayOrdersCard = createStatCard("Заказов за сегодня", todayOrdersLabel, new Color(230, 126, 34));
        JPanel avgCard = createStatCard("Средний чек", avgOrderValueLabel, new Color(231, 76, 60));
        
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.2;
        panel.add(salesCard, gbc);
        gbc.gridx = 1;
        panel.add(todaySalesCard, gbc);
        gbc.gridx = 2;
        panel.add(ordersCard, gbc);
        gbc.gridx = 3;
        panel.add(todayOrdersCard, gbc);
        gbc.gridx = 4;
        panel.add(avgCard, gbc);
        
        return panel;
    }
    
    private JPanel createStatCard(String title, JLabel valueLabel, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        card.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        titleLabel.setForeground(color);
        
        valueLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        valueLabel.setHorizontalAlignment(JLabel.CENTER);
        valueLabel.setForeground(color);
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Статистика по статусам"));
        
        JScrollPane scrollPane = new JScrollPane(statusStatsArea);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createDailyPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Статистика по дням (последние 7 дней)"));
        
        JScrollPane scrollPane = new JScrollPane(dailyStatsArea);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createReceiptsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Чеки заказов"));
        
        // Таблица чеков
        JScrollPane scrollPane = new JScrollPane(receiptsTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Панель с кнопками и итогом
        JPanel bottomPanel = new JPanel(new BorderLayout());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.add(viewReceiptButton);
        buttonPanel.add(exportAllReceiptsButton);
        
        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalPanel.add(totalEarningsLabel);
        
        bottomPanel.add(buttonPanel, BorderLayout.WEST);
        bottomPanel.add(totalPanel, BorderLayout.EAST);
        
        panel.add(bottomPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void setupEventHandlers() {
        refreshButton.addActionListener(e -> refreshData());
        
        viewReceiptButton.addActionListener(e -> viewReceipt());
        
        exportAllReceiptsButton.addActionListener(e -> exportAllReceipts());
        
        // Обновление состояния кнопок
        receiptsTable.getSelectionModel().addListSelectionListener(e -> {
            viewReceiptButton.setEnabled(receiptsTable.getSelectedRow() != -1);
        });
    }
    
    private void viewReceipt() {
        int selectedRow = receiptsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Выберите заказ для просмотра чека!");
            return;
        }
        
        int orderId = (Integer) receiptsTableModel.getValueAt(selectedRow, 0);
        Order order = orderService.getOrderById(orderId);
        
        if (order == null) return;
        
        // Загружаем или генерируем чек
        String receiptContent = receiptService.loadReceipt(orderId);
        if (receiptContent == null) {
            Client client = orderService.getClientById(order.getClientId());
            receiptContent = receiptService.generateReceipt(order, client, order.getOrderDetails());
            receiptService.saveReceipt(orderId, receiptContent);
        }
        
        // Показываем чек
        JTextArea textArea = new JTextArea(receiptContent);
        textArea.setEditable(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 600));
        
        JOptionPane.showMessageDialog(this, scrollPane, 
            "Чек заказа №" + orderId, JOptionPane.PLAIN_MESSAGE);
    }
    
    private void exportAllReceipts() {
        List<Order> completedOrders = orderService.getOrdersByStatus(Order.OrderStatus.ВЫПОЛНЕН);
        
        if (completedOrders.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Нет выполненных заказов для выгрузки!");
            return;
        }
        
        // Диалог выбора папки
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        fileChooser.setDialogTitle("Выберите папку для сохранения чеков");
        
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File directory = fileChooser.getSelectedFile();
            int exportedCount = 0;
            
            for (Order order : completedOrders) {
                // Генерируем чек если его нет
                String receiptContent = receiptService.loadReceipt(order.getOrderId());
                if (receiptContent == null) {
                    Client client = orderService.getClientById(order.getClientId());
                    receiptContent = receiptService.generateReceipt(order, client, order.getOrderDetails());
                    receiptService.saveReceipt(order.getOrderId(), receiptContent);
                }
                
                // Экспортируем
                String filename = "Чек_заказ_" + order.getOrderId() + ".txt";
                File file = new File(directory, filename);
                if (receiptService.exportReceipt(order.getOrderId(), file.getAbsolutePath())) {
                    exportedCount++;
                }
            }
            
            JOptionPane.showMessageDialog(this, 
                String.format("Выгружено %d чеков из %d\nПапка: %s", 
                    exportedCount, completedOrders.size(), directory.getAbsolutePath()),
                "Успех", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    public void refreshData() {
        List<Order> allOrders = orderService.getAllOrders();
        List<Order> todayOrders = orderService.getTodayOrders();
        
        // Основная статистика
        BigDecimal totalSales = orderService.calculateTotalSales();
        BigDecimal todaySales = orderService.calculateTodaySales();
        
        totalSalesLabel.setText(formatCurrency(totalSales));
        todaySalesLabel.setText(formatCurrency(todaySales));
        totalOrdersLabel.setText(String.valueOf(allOrders.size()));
        todayOrdersLabel.setText(String.valueOf(todayOrders.size()));
        
        // Средний чек
        BigDecimal avgOrderValue = BigDecimal.ZERO;
        List<Order> completedOrders = allOrders.stream()
            .filter(order -> order.getStatus() == Order.OrderStatus.ВЫПОЛНЕН)
            .collect(Collectors.toList());
            
        if (!completedOrders.isEmpty()) {
            avgOrderValue = totalSales.divide(
                BigDecimal.valueOf(completedOrders.size()), 
                2, 
                RoundingMode.HALF_UP
            );
        }
        avgOrderValueLabel.setText(formatCurrency(avgOrderValue));
        
        // Статистика по статусам
        updateStatusStats(allOrders);
        
        // Ежедневная статистика
        updateDailyStats(allOrders);
        
        // Обновление таблицы чеков
        updateReceiptsTable(allOrders);
    }
    
    private void updateStatusStats(List<Order> orders) {
        StringBuilder sb = new StringBuilder();
        sb.append("СТАТИСТИКА ПО СТАТУСАМ ЗАКАЗОВ:\n");
        sb.append("================================\n\n");
        
        Map<Order.OrderStatus, Long> statusCounts = orders.stream()
            .collect(Collectors.groupingBy(Order::getStatus, Collectors.counting()));
            
        Map<Order.OrderStatus, BigDecimal> statusSales = orders.stream()
            .filter(order -> order.getStatus() == Order.OrderStatus.ВЫПОЛНЕН)
            .collect(Collectors.groupingBy(
                Order::getStatus,
                Collectors.reducing(BigDecimal.ZERO, Order::getTotalAmount, BigDecimal::add)
            ));
        
        for (Order.OrderStatus status : Order.OrderStatus.values()) {
            long count = statusCounts.getOrDefault(status, 0L);
            BigDecimal sales = statusSales.getOrDefault(status, BigDecimal.ZERO);
            
            sb.append(String.format("%-12s: %3d заказов", status.toString(), count));
            if (status == Order.OrderStatus.ВЫПОЛНЕН && sales.compareTo(BigDecimal.ZERO) > 0) {
                sb.append(String.format(" (%s)", formatCurrency(sales)));
            }
            sb.append("\n");
        }
        
        // Процентное соотношение
        if (!orders.isEmpty()) {
            sb.append("\nПРОЦЕНТНОЕ СООТНОШЕНИЕ:\n");
            sb.append("======================\n");
            
            for (Order.OrderStatus status : Order.OrderStatus.values()) {
                long count = statusCounts.getOrDefault(status, 0L);
                double percentage = (double) count / orders.size() * 100;
                sb.append(String.format("%-12s: %5.1f%%\n", status.toString(), percentage));
            }
        }
        
        statusStatsArea.setText(sb.toString());
    }
    
    private void updateDailyStats(List<Order> orders) {
        StringBuilder sb = new StringBuilder();
        sb.append("СТАТИСТИКА ПО ДНЯМ:\n");
        sb.append("===================\n\n");
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        LocalDate today = LocalDate.now();
        
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            
            List<Order> dayOrders = orders.stream()
                .filter(order -> order.getOrderDate().toLocalDate().equals(date))
                .collect(Collectors.toList());
                
            BigDecimal daySales = dayOrders.stream()
                .filter(order -> order.getStatus() == Order.OrderStatus.ВЫПОЛНЕН)
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            String dayName = "";
            if (i == 0) dayName = " (сегодня)";
            else if (i == 1) dayName = " (вчера)";
            
            sb.append(String.format("%s%s:\n", date.format(formatter), dayName));
            sb.append(String.format("  Заказов: %d\n", dayOrders.size()));
            sb.append(String.format("  Продажи: %s\n", formatCurrency(daySales)));
            sb.append("\n");
        }
        
        dailyStatsArea.setText(sb.toString());
    }
    
    private void updateReceiptsTable(List<Order> orders) {
        receiptsTableModel.setRowCount(0);
        
        BigDecimal totalEarnings = BigDecimal.ZERO;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        
        // Показываем только выполненные заказы
        List<Order> completedOrders = orders.stream()
            .filter(order -> order.getStatus() == Order.OrderStatus.ВЫПОЛНЕН)
            .sorted((o1, o2) -> o2.getOrderDate().compareTo(o1.getOrderDate()))
            .collect(Collectors.toList());
        
        for (Order order : completedOrders) {
            Client client = orderService.getClientById(order.getClientId());
            String clientName = client != null ? client.getFullName() : "Неизвестен";
            
            boolean hasReceipt = receiptService.hasReceipt(order.getOrderId());
            String receiptStatus = hasReceipt ? "✓ Есть" : "Создать";
            
            Object[] row = {
                order.getOrderId(),
                order.getOrderDate().format(formatter),
                clientName,
                formatCurrency(order.getTotalAmount()),
                order.getStatus().toString(),
                receiptStatus
            };
            
            receiptsTableModel.addRow(row);
            totalEarnings = totalEarnings.add(order.getTotalAmount());
        }
        
        totalEarningsLabel.setText("Общий заработок: " + formatCurrency(totalEarnings));
        
        // Сброс выделения
        receiptsTable.clearSelection();
        viewReceiptButton.setEnabled(false);
    }
    
    private String formatCurrency(BigDecimal amount) {
        return String.format("%,.2f ₽", amount);
    }
}