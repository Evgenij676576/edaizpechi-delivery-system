package com.edaizpechi.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Модель сотрудника
 */
public class Employee implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public enum EmployeeRole {
        КУРЬЕР("Курьер"),
        МЕНЕДЖЕР("Менеджер"),
        ОПЕРАТОР("Оператор"),
        ПОВАР("Повар"),
        АДМИНИСТРАТОР("Администратор"),
        КЛАДОВЩИК("Кладовщик");
        
        private final String displayName;
        
        EmployeeRole(String displayName) {
            this.displayName = displayName;
        }
        
        @Override
        public String toString() {
            return displayName;
        }
    }
    
    public enum EmployeeStatus {
        РАБОТАЕТ("Работает"),
        В_ОТПУСКЕ("В отпуске"),
        НА_БОЛЬНИЧНОМ("На больничном"),
        УВОЛЕН("Уволен");
        
        private final String displayName;
        
        EmployeeStatus(String displayName) {
            this.displayName = displayName;
        }
        
        @Override
        public String toString() {
            return displayName;
        }
    }
    
    private int employeeId;
    private String fullName;
    private String phone;
    private String email;
    private String username;
    private String password;
    private EmployeeRole role;
    private EmployeeStatus status;
    private BigDecimal salary;
    private LocalDate hireDate;
    private String address;
    private String passportData;
    
    // Для курьеров
    private Vehicle assignedVehicle;
    private int deliveriesCompleted;
    
    public Employee() {}
    
    public Employee(int employeeId, String fullName, String phone, EmployeeRole role) {
        this.employeeId = employeeId;
        this.fullName = fullName;
        this.phone = phone;
        this.role = role;
        this.status = EmployeeStatus.РАБОТАЕТ;
        this.hireDate = LocalDate.now();
        this.deliveriesCompleted = 0;
    }
    
    // Getters and Setters
    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }
    
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public EmployeeRole getRole() { return role; }
    public void setRole(EmployeeRole role) { this.role = role; }
    
    public EmployeeStatus getStatus() { return status; }
    public void setStatus(EmployeeStatus status) { this.status = status; }
    
    public BigDecimal getSalary() { return salary; }
    public void setSalary(BigDecimal salary) { this.salary = salary; }
    
    public LocalDate getHireDate() { return hireDate; }
    public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }
    
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    
    public String getPassportData() { return passportData; }
    public void setPassportData(String passportData) { this.passportData = passportData; }
    
    public Vehicle getAssignedVehicle() { return assignedVehicle; }
    public void setAssignedVehicle(Vehicle assignedVehicle) { this.assignedVehicle = assignedVehicle; }
    
    public int getDeliveriesCompleted() { return deliveriesCompleted; }
    public void setDeliveriesCompleted(int deliveriesCompleted) { this.deliveriesCompleted = deliveriesCompleted; }
    
    public void incrementDeliveries() {
        this.deliveriesCompleted++;
    }
    
    public boolean isCourier() {
        return role == EmployeeRole.КУРЬЕР;
    }
    
    @Override
    public String toString() {
        return String.format("%s - %s (%s)", fullName, role, phone);
    }
}
