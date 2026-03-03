package com.edaizpechi.service;

import com.edaizpechi.model.Employee;
import com.edaizpechi.model.Employee.EmployeeRole;
import com.edaizpechi.model.Employee.EmployeeStatus;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Сервис управления сотрудниками
 */
public class EmployeeService {
    private Map<Integer, Employee> employees;
    private int nextEmployeeId;
    
    public EmployeeService() {
        this.employees = new HashMap<>();
        this.nextEmployeeId = 1;
        initializeDefaultAdmin();
    }
    
    /**
     * Создание администратора по умолчанию
     */
    private void initializeDefaultAdmin() {
        Employee admin = new Employee(nextEmployeeId++, "Администратор", "+7-900-000-00-00", EmployeeRole.АДМИНИСТРАТОР);
        admin.setUsername("admin");
        admin.setPassword("admin");
        admin.setEmail("admin@edaizpechi.ru");
        admin.setSalary(new BigDecimal("50000"));
        employees.put(admin.getEmployeeId(), admin);
    }
    
    /**
     * Аутентификация пользователя
     */
    public Employee authenticate(String username, String password) {
        return employees.values().stream()
                .filter(e -> username.equals(e.getUsername()) && password.equals(e.getPassword()))
                .filter(e -> e.getStatus() == EmployeeStatus.РАБОТАЕТ)
                .findFirst()
                .orElse(null);
    }
    
    public Employee addEmployee(String fullName, String phone, String email, EmployeeRole role, BigDecimal salary) {
        Employee employee = new Employee(nextEmployeeId++, fullName, phone, role);
        employee.setEmail(email);
        employee.setSalary(salary);
        
        // Автоматическая генерация логина (номер телефона) и пароля
        employee.setUsername(phone);
        employee.setPassword(generateRandomPassword());
        
        employees.put(employee.getEmployeeId(), employee);
        return employee;
    }
    
    /**
     * Генерация случайного пароля
     */
    private String generateRandomPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%&*";
        Random random = new Random();
        StringBuilder password = new StringBuilder();
        
        for (int i = 0; i < 8; i++) {
            password.append(chars.charAt(random.nextInt(chars.length())));
        }
        
        return password.toString();
    }
    
    public Employee getEmployeeById(int employeeId) {
        return employees.get(employeeId);
    }
    
    public List<Employee> getAllEmployees() {
        return new ArrayList<>(employees.values());
    }
    
    public List<Employee> getEmployeesByRole(EmployeeRole role) {
        return employees.values().stream()
                .filter(e -> e.getRole() == role)
                .collect(Collectors.toList());
    }
    
    public List<Employee> getActiveEmployees() {
        return employees.values().stream()
                .filter(e -> e.getStatus() == EmployeeStatus.РАБОТАЕТ)
                .collect(Collectors.toList());
    }
    
    public List<Employee> getCouriers() {
        return getEmployeesByRole(EmployeeRole.КУРЬЕР);
    }
    
    public List<Employee> getActiveCouriers() {
        return employees.values().stream()
                .filter(e -> e.getRole() == EmployeeRole.КУРЬЕР && e.getStatus() == EmployeeStatus.РАБОТАЕТ)
                .collect(Collectors.toList());
    }
    
    public boolean updateEmployee(Employee employee) {
        if (employees.containsKey(employee.getEmployeeId())) {
            employees.put(employee.getEmployeeId(), employee);
            return true;
        }
        return false;
    }
    
    public boolean deleteEmployee(int employeeId) {
        return employees.remove(employeeId) != null;
    }
    
    public Map<EmployeeRole, Long> getEmployeeCountByRole() {
        return employees.values().stream()
                .collect(Collectors.groupingBy(Employee::getRole, Collectors.counting()));
    }
    
    public BigDecimal getTotalSalaryExpenses() {
        return employees.values().stream()
                .filter(e -> e.getStatus() == EmployeeStatus.РАБОТАЕТ)
                .map(Employee::getSalary)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    /**
     * Загрузить сотрудников из сохраненных данных
     */
    public void loadEmployees(List<Employee> loadedEmployees) {
        employees.clear();
        nextEmployeeId = 1;
        
        for (Employee emp : loadedEmployees) {
            employees.put(emp.getEmployeeId(), emp);
            if (emp.getEmployeeId() >= nextEmployeeId) {
                nextEmployeeId = emp.getEmployeeId() + 1;
            }
        }
        
        // Если нет администратора, создаем его
        boolean hasAdmin = employees.values().stream()
                .anyMatch(e -> e.getRole() == EmployeeRole.АДМИНИСТРАТОР);
        
        if (!hasAdmin) {
            initializeDefaultAdmin();
        }
    }
}
