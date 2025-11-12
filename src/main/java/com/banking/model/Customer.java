package main.java.com.banking.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

/**
 * Customer entity representing a bank customer
 * Demonstrates OOP principles: Encapsulation, Data Hiding, Validation
 */
public class Customer {
    private int customerId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String address;
    private LocalDate dateOfBirth;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    /**
     * Default constructor
     */
    public Customer() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Constructor with required fields
     */
    public Customer(String firstName, String lastName, String email) {
        this();
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }
    
    /**
     * Constructor with all fields
     */
    public Customer(String firstName, String lastName, String email, String phone, 
                   String address, LocalDate dateOfBirth) {
        this();
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
    }
    
    // Getters and Setters
    
    public int getCustomerId() {
        return customerId;
    }
    
    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }
    
    public String getFirstName() {
        return firstName;
    }
    
    public void setFirstName(String firstName) {
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new IllegalArgumentException("First name cannot be empty");
        }
        this.firstName = firstName.trim();
        this.updatedAt = LocalDateTime.now();
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public void setLastName(String lastName) {
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new IllegalArgumentException("Last name cannot be empty");
        }
        this.lastName = lastName.trim();
        this.updatedAt = LocalDateTime.now();
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        if (email == null || !isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email address");
        }
        this.email = email.trim().toLowerCase();
        this.updatedAt = LocalDateTime.now();
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
        this.updatedAt = LocalDateTime.now();
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
        this.updatedAt = LocalDateTime.now();
    }
    
    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }
    
    public void setDateOfBirth(LocalDate dateOfBirth) {
        if (dateOfBirth != null && dateOfBirth.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Date of birth cannot be in the future");
        }
        this.dateOfBirth = dateOfBirth;
        this.updatedAt = LocalDateTime.now();
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    // Business methods
    
    /**
     * Get customer's full name
     * @return Full name (firstName + lastName)
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    /**
     * Get customer's age
     * @return Age in years, or -1 if date of birth not set
     */
    public int getAge() {
        if (dateOfBirth == null) {
            return -1;
        }
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }
    
    /**
     * Check if customer is adult (18+)
     * @return true if age >= 18, false otherwise
     */
    public boolean isAdult() {
        return getAge() >= 18;
    }
    
    /**
     * Check if customer is senior citizen (60+)
     * @return true if age >= 60, false otherwise
     */
    public boolean isSeniorCitizen() {
        return getAge() >= 60;
    }
    
    /**
     * Get formatted display string for customer info
     * @return Formatted customer information
     */
    public String getDisplayInfo() {
        StringBuilder info = new StringBuilder();
        info.append("Customer ID: ").append(customerId).append("\n");
        info.append("Name: ").append(getFullName()).append("\n");
        info.append("Email: ").append(email).append("\n");
        
        if (phone != null && !phone.isEmpty()) {
            info.append("Phone: ").append(phone).append("\n");
        }
        
        if (address != null && !address.isEmpty()) {
            info.append("Address: ").append(address).append("\n");
        }
        
        if (dateOfBirth != null) {
            info.append("Date of Birth: ").append(dateOfBirth).append("\n");
            info.append("Age: ").append(getAge()).append(" years\n");
        }
        
        info.append("Member Since: ").append(createdAt.toLocalDate());
        
        return info.toString();
    }
    
    /**
     * Validate email format
     * @param email Email to validate
     * @return true if valid, false otherwise
     */
    private boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        // Simple email validation
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }
    
    /**
     * Update customer information
     * @param firstName First name
     * @param lastName Last name
     * @param phone Phone number
     * @param address Address
     */
    public void updateInfo(String firstName, String lastName, String phone, String address) {
        if (firstName != null && !firstName.trim().isEmpty()) {
            this.firstName = firstName.trim();
        }
        if (lastName != null && !lastName.trim().isEmpty()) {
            this.lastName = lastName.trim();
        }
        if (phone != null) {
            this.phone = phone.trim();
        }
        if (address != null) {
            this.address = address.trim();
        }
        this.updatedAt = LocalDateTime.now();
    }
    
    // Object methods
    
    @Override
    public String toString() {
        return String.format("Customer[ID=%d, Name=%s %s, Email=%s, Phone=%s, Age=%d]",
                customerId, firstName, lastName, email, 
                phone != null ? phone : "N/A", getAge());
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Customer customer = (Customer) obj;
        return customerId == customer.customerId;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(customerId);
    }
}