package main.java.com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Account entity representing a bank account
 * Demonstrates OOP: Encapsulation, Validation, Thread-Safety
 */
public class Account {
    private int accountId;
    private String accountNumber;
    private int customerId;
    private AccountType accountType;
    private BigDecimal balance;
    private AccountStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // For thread-safety, we'll use synchronized methods for balance operations
    private final Object balanceLock = new Object();
    
    /**
     * Default constructor
     */
    public Account() {
        this.balance = BigDecimal.ZERO;
        this.status = AccountStatus.ACTIVE;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Constructor with required fields
     */
    public Account(String accountNumber, int customerId, AccountType accountType) {
        this();
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.accountType = accountType;
    }
    
    /**
     * Constructor with all fields
     */
    public Account(String accountNumber, int customerId, AccountType accountType, 
                   BigDecimal balance, AccountStatus status) {
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.accountType = accountType;
        this.balance = balance != null ? balance : BigDecimal.ZERO;
        this.status = status != null ? status : AccountStatus.ACTIVE;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    
    public int getAccountId() {
        return accountId;
    }
    
    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }
    
    public String getAccountNumber() {
        return accountNumber;
    }
    
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }
    
    public int getCustomerId() {
        return customerId;
    }
    
    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }
    
    public AccountType getAccountType() {
        return accountType;
    }
    
    public void setAccountType(AccountType accountType) {
        this.accountType = accountType;
    }
    
    /**
     * Get balance (thread-safe)
     */
    public BigDecimal getBalance() {
        synchronized (balanceLock) {
            return balance;
        }
    }
    
    /**
     * Set balance (thread-safe)
     */
    public void setBalance(BigDecimal balance) {
        synchronized (balanceLock) {
            this.balance = balance;
            this.updatedAt = LocalDateTime.now();
        }
    }
    
    public AccountStatus getStatus() {
        return status;
    }
    
    public void setStatus(AccountStatus status) {
        this.status = status;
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
    
    // Business methods with thread-safety
    
    /**
     * Deposit money into account (thread-safe)
     * @param amount Amount to deposit
     * @return true if successful, false otherwise
     */
    public boolean deposit(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        
        if (status != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account is not active");
        }
        
        synchronized (balanceLock) {
            balance = balance.add(amount);
            updatedAt = LocalDateTime.now();
            return true;
        }
    }
    
    /**
     * Withdraw money from account (thread-safe)
     * @param amount Amount to withdraw
     * @return true if successful, false if insufficient balance
     */
    public boolean withdraw(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }
        
        if (status != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account is not active");
        }
        
        synchronized (balanceLock) {
            if (balance.compareTo(amount) < 0) {
                return false; // Insufficient balance
            }
            balance = balance.subtract(amount);
            updatedAt = LocalDateTime.now();
            return true;
        }
    }
    
    /**
     * Check if account has sufficient balance (thread-safe)
     * @param amount Amount to check
     * @return true if sufficient balance, false otherwise
     */
    public boolean hasSufficientBalance(BigDecimal amount) {
        synchronized (balanceLock) {
            return balance.compareTo(amount) >= 0;
        }
    }
    
    /**
     * Check if account is active
     * @return true if active, false otherwise
     */
    public boolean isActive() {
        return status == AccountStatus.ACTIVE;
    }
    
    /**
     * Check if account is closed
     * @return true if closed, false otherwise
     */
    public boolean isClosed() {
        return status == AccountStatus.CLOSED;
    }
    
    /**
     * Check if account is inactive
     * @return true if inactive, false otherwise
     */
    public boolean isInactive() {
        return status == AccountStatus.INACTIVE;
    }
    
    /**
     * Get formatted balance string
     * @return Formatted balance with currency symbol
     */
    public String getFormattedBalance() {
        return String.format("₹%,.2f", balance);
    }
    
    // Object methods
    
    @Override
    public String toString() {
        return String.format("Account[ID=%d, Number=%s, Type=%s, Balance=%.2f, Status=%s]",
                accountId, accountNumber, accountType, balance, status);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Account account = (Account) obj;
        return accountId == account.accountId;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(accountId);
    }
}