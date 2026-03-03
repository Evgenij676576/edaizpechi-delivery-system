package com.edaizpechi.service;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Сервис логирования действий пользователя
 */
public class LogService {
    private static final String LOG_DIR = "logs";
    private static final String LOG_FILE = "app.log";
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    public enum LogLevel {
        INFO, WARNING, ERROR, SUCCESS
    }
    
    public LogService() {
        createLogDirectory();
    }
    
    private void createLogDirectory() {
        try {
            Files.createDirectories(Paths.get(LOG_DIR));
        } catch (IOException e) {
            System.err.println("Ошибка создания директории логов: " + e.getMessage());
        }
    }
    
    /**
     * Записать лог
     */
    public void log(LogLevel level, String action, String details) {
        String timestamp = LocalDateTime.now().format(formatter);
        String logEntry = String.format("[%s] [%s] %s - %s%n", timestamp, level, action, details);
        
        // Вывод в консоль
        System.out.print(logEntry);
        
        // Запись в файл
        try (FileWriter fw = new FileWriter(Paths.get(LOG_DIR, LOG_FILE).toFile(), true);
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter out = new PrintWriter(bw)) {
            out.print(logEntry);
        } catch (IOException e) {
            System.err.println("Ошибка записи лога: " + e.getMessage());
        }
    }
    
    public void info(String action, String details) {
        log(LogLevel.INFO, action, details);
    }
    
    public void warning(String action, String details) {
        log(LogLevel.WARNING, action, details);
    }
    
    public void error(String action, String details) {
        log(LogLevel.ERROR, action, details);
    }
    
    public void success(String action, String details) {
        log(LogLevel.SUCCESS, action, details);
    }
    
    /**
     * Получить последние логи
     */
    public List<String> getRecentLogs(int count) {
        List<String> logs = new ArrayList<>();
        Path logPath = Paths.get(LOG_DIR, LOG_FILE);
        
        if (!Files.exists(logPath)) {
            return logs;
        }
        
        try {
            List<String> allLines = Files.readAllLines(logPath);
            int start = Math.max(0, allLines.size() - count);
            logs = allLines.subList(start, allLines.size());
        } catch (IOException e) {
            System.err.println("Ошибка чтения логов: " + e.getMessage());
        }
        
        return logs;
    }
    
    /**
     * Очистить старые логи
     */
    public void clearOldLogs(int daysToKeep) {
        // TODO: Реализовать очистку логов старше N дней
    }
}
