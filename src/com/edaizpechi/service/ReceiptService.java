package com.edaizpechi.service;

import com.edaizpechi.model.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Сервис для работы с чеками
 */
public class ReceiptService {
    private static final String RECEIPTS_DIR = "receipts";
    private Map<Integer, String> receiptFiles; // orderId -> filename
    
    public ReceiptService() {
        this.receiptFiles = new HashMap<>();
        createReceiptsDirectory();
    }
    
    private void createReceiptsDirectory() {
        File dir = new File(RECEIPTS_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
    
    /**
     * Генерация чека для заказа
     */
    public String generateReceipt(Order order, Client client, List<OrderDetail> details) {
        StringBuilder receipt = new StringBuilder();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        
        receipt.append("═══════════════════════════════════════════\n");
        receipt.append("           ЕДА ИЗ ПЕЧИ\n");
        receipt.append("    Система доставки готовой еды\n");
        receipt.append("═══════════════════════════════════════════\n\n");
        
        receipt.append("ЧЕК №").append(order.getOrderId()).append("\n");
        receipt.append("Дата: ").append(order.getOrderDate().format(formatter)).append("\n");
        receipt.append("───────────────────────────────────────────\n\n");
        
        // Информация о клиенте
        if (client != null) {
            receipt.append("КЛИЕНТ:\n");
            receipt.append("  ").append(client.getFullName()).append("\n");
            receipt.append("  Тел: ").append(client.getPhone()).append("\n");
        }
        receipt.append("  Адрес: ").append(order.getDeliveryAddress()).append("\n\n");
        
        receipt.append("───────────────────────────────────────────\n");
        receipt.append("СОСТАВ ЗАКАЗА:\n");
        receipt.append("───────────────────────────────────────────\n\n");
        
        // Детали заказа
        for (OrderDetail detail : details) {
            receipt.append(String.format("%-30s\n", detail.getDishName()));
            receipt.append(String.format("  %d x %.2f руб = %.2f руб\n\n", 
                detail.getQuantity(), 
                detail.getPriceAtOrder(), 
                detail.getSubtotal()));
        }
        
        receipt.append("───────────────────────────────────────────\n");
        receipt.append(String.format("ИТОГО:                    %.2f руб\n", order.getTotalAmount()));
        receipt.append("───────────────────────────────────────────\n\n");
        
        receipt.append("Способ оплаты: ").append(order.getPaymentMethod()).append("\n");
        receipt.append("Статус: ").append(order.getStatus()).append("\n\n");
        
        receipt.append("═══════════════════════════════════════════\n");
        receipt.append("     Спасибо за ваш заказ!\n");
        receipt.append("     Приятного аппетита!\n");
        receipt.append("═══════════════════════════════════════════\n");
        
        return receipt.toString();
    }
    
    /**
     * Сохранение чека в файл
     */
    public boolean saveReceipt(int orderId, String receiptContent) {
        String filename = String.format("receipt_%d_%s.txt", 
            orderId, 
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")));
        
        File file = new File(RECEIPTS_DIR, filename);
        
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(file), "UTF-8"))) {
            writer.print(receiptContent);
            receiptFiles.put(orderId, filename);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Загрузка чека из файла
     */
    public String loadReceipt(int orderId) {
        String filename = receiptFiles.get(orderId);
        if (filename == null) {
            // Ищем файл по orderId
            File dir = new File(RECEIPTS_DIR);
            File[] files = dir.listFiles((d, name) -> name.startsWith("receipt_" + orderId + "_"));
            if (files != null && files.length > 0) {
                filename = files[0].getName();
                receiptFiles.put(orderId, filename);
            } else {
                return null;
            }
        }
        
        File file = new File(RECEIPTS_DIR, filename);
        if (!file.exists()) {
            return null;
        }
        
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
            return content.toString();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Проверка существования чека
     */
    public boolean hasReceipt(int orderId) {
        String filename = receiptFiles.get(orderId);
        if (filename != null) {
            return new File(RECEIPTS_DIR, filename).exists();
        }
        
        // Проверяем наличие файла
        File dir = new File(RECEIPTS_DIR);
        File[] files = dir.listFiles((d, name) -> name.startsWith("receipt_" + orderId + "_"));
        return files != null && files.length > 0;
    }
    
    /**
     * Получение пути к файлу чека
     */
    public String getReceiptFilePath(int orderId) {
        String filename = receiptFiles.get(orderId);
        if (filename == null) {
            File dir = new File(RECEIPTS_DIR);
            File[] files = dir.listFiles((d, name) -> name.startsWith("receipt_" + orderId + "_"));
            if (files != null && files.length > 0) {
                filename = files[0].getName();
            }
        }
        
        if (filename != null) {
            return new File(RECEIPTS_DIR, filename).getAbsolutePath();
        }
        return null;
    }
    
    /**
     * Экспорт чека в указанное место
     */
    public boolean exportReceipt(int orderId, String destinationPath) {
        String content = loadReceipt(orderId);
        if (content == null) {
            return false;
        }
        
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(destinationPath), "UTF-8"))) {
            writer.print(content);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}
