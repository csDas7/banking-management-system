package main.java.com.banking.services;

import main.java.com.banking.dao.AccountDAO;
import main.java.com.banking.dao.TransactionDAO;
import main.java.com.banking.model.Account;
import main.java.com.banking.model.AccountStatus;
import main.java.com.banking.model.AccountType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;

/**
 * Service layer for account operations
 * Handles business logic for account management
 */
public class AccountService {
    
    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;
    private final Random random;
    
    public AccountService() {
        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
        this.random = new Random();
    }
    
    /**
     * Create a new account with auto-generated account number
     */
    public Account createAccount(int customerId, AccountType accountType, BigDecimal initialDeposit) {
        // Generate unique account number
        String accountNumber = generateAccountNumber();
        
        // Create account object
        Account account = new Account(accountNumber, customerId, accountType);
        account.setBalance(initialDeposit != null ? initialDeposit : BigDecimal.ZERO);
        account.setStatus(AccountStatus.ACTIVE);
        
        // Save to database
        boolean created = accountDAO.createAccount(account);
        
        if (created) {
            System.out.println("✅ Account created successfully!");
            System.out.println("   Account Number: " + accountNumber);
            System.out.println("   Account Type: " + accountType.getDisplayName());
            System.out.println("   Initial Balance: ₹" + account.getBalance());
            return account;
        } else {
            System.out.println("❌ Failed to create account");
            return null;
        }
    }
    
    /**
     * Generate unique account number
     */
    private String generateAccountNumber() {
        // Format: ACC + 10 digits
        long number = 1000000000L + (long)(random.nextDouble() * 9000000000L);
        return "ACC" + number;
    }
    
    /**
     * Get account details by account number
     */
    public Account getAccount(String accountNumber) {
        Account account = accountDAO.getAccountByNumber(accountNumber);
        
        if (account != null) {
            System.out.println("\n📊 Account Details:");
            System.out.println("━".repeat(60));
            System.out.println("Account Number : " + account.getAccountNumber());
            System.out.println("Account Type   : " + account.getAccountType().getDisplayName());
            System.out.println("Balance        : ₹" + String.format("%,.2f", account.getBalance()));
            System.out.println("Status         : " + account.getStatus().getDisplayName());
            System.out.println("Created At     : " + account.getCreatedAt());
            System.out.println("━".repeat(60));
            
            // Show transaction count
            int txnCount = transactionDAO.getTransactionCount(account.getAccountId());
            System.out.println("Total Transactions: " + txnCount);
            System.out.println("━".repeat(60) + "\n");
        } else {
            System.out.println("❌ Account not found: " + accountNumber);
        }
        
        return account;
    }
    
    /**
     * Get all accounts for a customer
     */
    public List<Account> getCustomerAccounts(int customerId) {
        return accountDAO.getAccountsByCustomerId(customerId);
    }
    
    /**
     * Get all active accounts
     */
    public List<Account> getAllActiveAccounts() {
        return accountDAO.getAllActiveAccounts();
    }
    
    /**
     * Check account balance
     */
    public BigDecimal getBalance(String accountNumber) {
        Account account = accountDAO.getAccountByNumber(accountNumber);
        if (account != null) {
            System.out.println("💰 Current Balance: ₹" + String.format("%,.2f", account.getBalance()));
            return account.getBalance();
        } else {
            System.out.println("❌ Account not found");
            return null;
        }
    }
    
    /**
     * Activate account
     */
    public boolean activateAccount(String accountNumber) {
        Account account = accountDAO.getAccountByNumber(accountNumber);
        if (account != null) {
            boolean updated = accountDAO.updateAccountStatus(account.getAccountId(), AccountStatus.ACTIVE);
            if (updated) {
                System.out.println("✅ Account activated: " + accountNumber);
            }
            return updated;
        }
        System.out.println("❌ Account not found");
        return false;
    }
    
    /**
     * Deactivate account
     */
    public boolean deactivateAccount(String accountNumber) {
        Account account = accountDAO.getAccountByNumber(accountNumber);
        if (account != null) {
            boolean updated = accountDAO.updateAccountStatus(account.getAccountId(), AccountStatus.INACTIVE);
            if (updated) {
                System.out.println("✅ Account deactivated: " + accountNumber);
            }
            return updated;
        }
        System.out.println("❌ Account not found");
        return false;
    }
    
    /**
     * Close account (only if balance is zero)
     */
    public boolean closeAccount(String accountNumber) {
        Account account = accountDAO.getAccountByNumber(accountNumber);
        
        if (account == null) {
            System.out.println("❌ Account not found");
            return false;
        }
        
        if (account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            System.out.println("❌ Cannot close account with non-zero balance");
            System.out.println("   Current balance: ₹" + account.getBalance());
            return false;
        }
        
        boolean updated = accountDAO.updateAccountStatus(account.getAccountId(), AccountStatus.CLOSED);
        if (updated) {
            System.out.println("✅ Account closed: " + accountNumber);
        }
        return updated;
    }
    
    /**
     * Display all accounts in a formatted table
     */
    public void displayAllAccounts() {
        List<Account> accounts = accountDAO.getAllActiveAccounts();
        
        if (accounts.isEmpty()) {
            System.out.println("No active accounts found.");
            return;
        }
        
        System.out.println("\n📋 ALL ACTIVE ACCOUNTS");
        System.out.println("═".repeat(90));
        System.out.printf("%-15s %-12s %-20s %-15s %15s%n", 
            "Account Number", "Customer ID", "Account Type", "Status", "Balance");
        System.out.println("═".repeat(90));
        
        for (Account account : accounts) {
            System.out.printf("%-15s %-12d %-20s %-15s ₹%,14.2f%n",
                account.getAccountNumber(),
                account.getCustomerId(),
                account.getAccountType().getDisplayName(),
                account.getStatus().getDisplayName(),
                account.getBalance()
            );
        }
        System.out.println("═".repeat(90));
        System.out.println("Total Accounts: " + accounts.size());
        System.out.println("═".repeat(90) + "\n");
    }
}