package main.java.com.banking;

import main.java.com.banking.dao.DatabaseConnection;
import main.java.com.banking.services.AccountService;
import main.java.com.banking.services.TransactionService;
import main.java.com.banking.model.Account;
import main.java.com.banking.model.AccountType;
import main.java.com.banking.model.Transaction;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

/**
 * Main application entry point for Banking Management System
 * Provides console-based user interface
 */
public class Main {
    
    private static AccountService accountService;
    private static TransactionService transactionService;
    private static Scanner scanner;
    private static boolean isRunning = true;
    
    public static void main(String[] args) {
        System.out.println("\n" + "═".repeat(70));
        System.out.println("        WELCOME TO BANKING MANAGEMENT SYSTEM");
        System.out.println("═".repeat(70) + "\n");
        
        // Initialize services
        try {
            accountService = new AccountService();
            transactionService = new TransactionService();
            scanner = new Scanner(System.in);
            
            // Test database connection
            DatabaseConnection dbConn = DatabaseConnection.getInstance();
            if (dbConn.testConnection()) {
                System.out.println("✅ Database connected successfully!\n");
            } else {
                System.out.println("❌ Database connection failed!");
                return;
            }
            
            // Main menu loop
            while (isRunning) {
                displayMainMenu();
                int choice = getIntInput("Enter your choice: ");
                processMainMenu(choice);
            }
            
        } catch (Exception e) {
            System.err.println("❌ Application Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            cleanup();
        }
    }
    
    /**
     * Display main menu
     */
    private static void displayMainMenu() {
        System.out.println("\n" + "═".repeat(70));
        System.out.println("                         MAIN MENU");
        System.out.println("═".repeat(70));
        System.out.println("  1. Account Management");
        System.out.println("  2. Transaction Operations");
        System.out.println("  3. View Account Details");
        System.out.println("  4. View Transaction History");
        System.out.println("  5. View All Accounts");
        System.out.println("  6. Exit");
        System.out.println("═".repeat(70));
    }
    
    /**
     * Process main menu choice
     */
    private static void processMainMenu(int choice) {
        switch (choice) {
            case 1:
                accountManagementMenu();
                break;
            case 2:
                transactionMenu();
                break;
            case 3:
                viewAccountDetails();
                break;
            case 4:
                viewTransactionHistory();
                break;
            case 5:
                accountService.displayAllAccounts();
                break;
            case 6:
                exitApplication();
                break;
            default:
                System.out.println("❌ Invalid choice! Please try again.");
        }
    }
    
    /**
     * Account Management Menu
     */
    private static void accountManagementMenu() {
        System.out.println("\n" + "─".repeat(70));
        System.out.println("                  ACCOUNT MANAGEMENT");
        System.out.println("─".repeat(70));
        System.out.println("  1. Create New Account");
        System.out.println("  2. Check Balance");
        System.out.println("  3. Activate Account");
        System.out.println("  4. Deactivate Account");
        System.out.println("  5. Close Account");
        System.out.println("  6. Back to Main Menu");
        System.out.println("─".repeat(70));
        
        int choice = getIntInput("Enter your choice: ");
        
        switch (choice) {
            case 1:
                createNewAccount();
                break;
            case 2:
                checkBalance();
                break;
            case 3:
                activateAccount();
                break;
            case 4:
                deactivateAccount();
                break;
            case 5:
                closeAccount();
                break;
            case 6:
                return;
            default:
                System.out.println("❌ Invalid choice!");
        }
    }
    
    /**
     * Transaction Menu
     */
    private static void transactionMenu() {
        System.out.println("\n" + "─".repeat(70));
        System.out.println("                  TRANSACTION OPERATIONS");
        System.out.println("─".repeat(70));
        System.out.println("  1. Deposit Money");
        System.out.println("  2. Withdraw Money");
        System.out.println("  3. Transfer Money");
        System.out.println("  4. Back to Main Menu");
        System.out.println("─".repeat(70));
        
        int choice = getIntInput("Enter your choice: ");
        
        switch (choice) {
            case 1:
                depositMoney();
                break;
            case 2:
                withdrawMoney();
                break;
            case 3:
                transferMoney();
                break;
            case 4:
                return;
            default:
                System.out.println("❌ Invalid choice!");
        }
    }
    
    /**
     * Create new account
     */
    private static void createNewAccount() {
        System.out.println("\n=== CREATE NEW ACCOUNT ===");
        
        int customerId = getIntInput("Enter Customer ID: ");
        
        System.out.println("\nAccount Types:");
        System.out.println("1. Savings Account");
        System.out.println("2. Current Account");
        System.out.println("3. Fixed Deposit");
        
        int typeChoice = getIntInput("Select Account Type: ");
        AccountType accountType;
        
        switch (typeChoice) {
            case 1:
                accountType = AccountType.SAVINGS;
                break;
            case 2:
                accountType = AccountType.CURRENT;
                break;
            case 3:
                accountType = AccountType.FIXED_DEPOSIT;
                break;
            default:
                System.out.println("❌ Invalid account type!");
                return;
        }
        
        BigDecimal initialDeposit = getBigDecimalInput("Enter Initial Deposit Amount: ₹");
        
        Account account = accountService.createAccount(customerId, accountType, initialDeposit);
        
        if (account != null) {
            System.out.println("\n✅ Account created successfully!");
            System.out.println("   Account Number: " + account.getAccountNumber());
        }
    }
    
    /**
     * Check account balance
     */
    private static void checkBalance() {
        System.out.println("\n=== CHECK BALANCE ===");
        String accountNumber = getStringInput("Enter Account Number: ");
        accountService.getBalance(accountNumber);
    }
    
    /**
     * Activate account
     */
    private static void activateAccount() {
        System.out.println("\n=== ACTIVATE ACCOUNT ===");
        String accountNumber = getStringInput("Enter Account Number: ");
        accountService.activateAccount(accountNumber);
    }
    
    /**
     * Deactivate account
     */
    private static void deactivateAccount() {
        System.out.println("\n=== DEACTIVATE ACCOUNT ===");
        String accountNumber = getStringInput("Enter Account Number: ");
        accountService.deactivateAccount(accountNumber);
    }
    
    /**
     * Close account
     */
    private static void closeAccount() {
        System.out.println("\n=== CLOSE ACCOUNT ===");
        String accountNumber = getStringInput("Enter Account Number: ");
        accountService.closeAccount(accountNumber);
    }
    
    /**
     * Deposit money
     */
    private static void depositMoney() {
        System.out.println("\n=== DEPOSIT MONEY ===");
        
        String accountNumber = getStringInput("Enter Account Number: ");
        BigDecimal amount = getBigDecimalInput("Enter Deposit Amount: ₹");
        String description = getStringInput("Enter Description (optional): ");
        
        if (description.trim().isEmpty()) {
            description = "Cash Deposit";
        }
        
        boolean success = transactionService.deposit(accountNumber, amount, description);
        
        if (!success) {
            System.out.println("❌ Deposit failed. Please try again.");
        }
    }
    
    /**
     * Withdraw money
     */
    private static void withdrawMoney() {
        System.out.println("\n=== WITHDRAW MONEY ===");
        
        String accountNumber = getStringInput("Enter Account Number: ");
        BigDecimal amount = getBigDecimalInput("Enter Withdrawal Amount: ₹");
        String description = getStringInput("Enter Description (optional): ");
        
        if (description.trim().isEmpty()) {
            description = "Cash Withdrawal";
        }
        
        boolean success = transactionService.withdraw(accountNumber, amount, description);
        
        if (!success) {
            System.out.println("❌ Withdrawal failed. Please try again.");
        }
    }
    
    /**
     * Transfer money
     */
    private static void transferMoney() {
        System.out.println("\n=== TRANSFER MONEY ===");
        
        String fromAccount = getStringInput("Enter Source Account Number: ");
        String toAccount = getStringInput("Enter Destination Account Number: ");
        BigDecimal amount = getBigDecimalInput("Enter Transfer Amount: ₹");
        String description = getStringInput("Enter Description (optional): ");
        
        if (description.trim().isEmpty()) {
            description = "Fund Transfer";
        }
        
        boolean success = transactionService.transfer(fromAccount, toAccount, amount, description);
        
        if (!success) {
            System.out.println("❌ Transfer failed. Please try again.");
        }
    }
    
    /**
     * View account details
     */
    private static void viewAccountDetails() {
        System.out.println("\n=== VIEW ACCOUNT DETAILS ===");
        String accountNumber = getStringInput("Enter Account Number: ");
        accountService.getAccount(accountNumber);
    }
    
    /**
     * View transaction history
     */
    private static void viewTransactionHistory() {
        System.out.println("\n=== TRANSACTION HISTORY ===");
        String accountNumber = getStringInput("Enter Account Number: ");
        
        List<Transaction> transactions = transactionService.getTransactionHistory(accountNumber);
        
        if (transactions == null || transactions.isEmpty()) {
            System.out.println("No transactions found for this account.");
            return;
        }
        
        System.out.println("\n" + "═".repeat(120));
        System.out.printf("%-20s %-12s %-15s %-15s %-15s %-25s%n",
            "Transaction Ref", "Type", "Amount", "Status", "Balance After", "Date");
        System.out.println("═".repeat(120));
        
        for (Transaction txn : transactions) {
            System.out.printf("%-20s %-12s ₹%-14.2f %-15s ₹%-14.2f %-25s%n",
                txn.getTransactionReference().substring(0, Math.min(20, txn.getTransactionReference().length())),
                txn.getTransactionType().name(),
                txn.getAmount(),
                txn.getStatus().name(),
                txn.getBalanceAfter(),
                txn.getTransactionDate().toString()
            );
        }
        System.out.println("═".repeat(120));
        System.out.println("Total Transactions: " + transactions.size());
        System.out.println("═".repeat(120) + "\n");
    }
    
    /**
     * Exit application
     */
    private static void exitApplication() {
        System.out.println("\n" + "═".repeat(70));
        System.out.println("       Thank you for using Banking Management System!");
        System.out.println("═".repeat(70) + "\n");
        isRunning = false;
    }
    
    /**
     * Get integer input from user
     */
    private static int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid input! Please enter a number.");
            }
        }
    }
    
    /**
     * Get BigDecimal input from user
     */
    private static BigDecimal getBigDecimalInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                return new BigDecimal(input);
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid amount! Please enter a valid number.");
            }
        }
    }
    
    /**
     * Get string input from user
     */
    private static String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
    
    /**
     * Cleanup resources
     */
    private static void cleanup() {
        if (scanner != null) {
            scanner.close();
        }
        
        DatabaseConnection dbConn = DatabaseConnection.getInstance();
        dbConn.closeAllConnections();
        
        System.out.println("Application closed successfully.");
    }
}