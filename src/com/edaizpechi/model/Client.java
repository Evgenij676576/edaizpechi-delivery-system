package com.edaizpechi.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Модель клиента системы
 */
public class Client implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int clientId;
    private String family;
    private String name;
    private String phone;
    private String address;
    private String email;
    private LocalDate registrationDate;
    
    public Client() {}
    
    public Client(int clientId, String family, String name, String phone, String address, String email) {
        this.clientId = clientId;
        this.family = family;
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.email = email;
        this.registrationDate = LocalDate.now();
    }
    
    // Getters and Setters
    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }
    
    public String getFamily() { return family; }
    public void setFamily(String family) { this.family = family; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public LocalDate getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(LocalDate registrationDate) { this.registrationDate = registrationDate; }
    
    public String getFullName() {
        return family + " " + name;
    }
    
    @Override
    public String toString() {
        return String.format("Клиент: %s %s, тел: %s, адрес: %s", 
                           family, name, phone, address);
    }
}