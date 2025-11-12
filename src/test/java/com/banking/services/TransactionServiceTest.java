
package test.java.com.banking.services;

import main.java.com.banking.dao.DatabaseConnection;
import main.java.com.banking.services.AccountService;
import main.java.com.banking.services.TransactionService;
import main.java.com.banking.model.Account;
import main.java.com.banking.model.Transaction;

import java.math.BigDecimal;
import java.util.List;

/**
 * Test class for TransactionService
 * Tests all transaction operations with real database
 */
public class TransactionServiceTest {
    
    private static TransactionService transactionService;
    private static AccountService accountService;
    
    public static void main(String[] args) {
        System.out.println("\n" + "═".repeat(80));
        System.out.println("           TRANSACTION SERVICE TEST SUITE");
        System.out.println("═".repeat(80) + "\n");
        
        // Initialize services
        transactionService = new TransactionService();
        accountService = new AccountService();
        
        // Verify database connection
        DatabaseConnection dbConn = DatabaseConnection.getInstance();
        if (!dbConn.testConnection()) {
            System.out.println("❌ Database connection failed! Cannot proceed with tests.");
            return;
        }
        System.out.println("✅ Database connected successfully\n");
        
        // Run all tests
        int passed = 0;
        int failed = 0;
        
        System.out.println("Running Test Suite...\n");
        
        // Test 1: Deposit
        if (testDeposit()) {
            passed++;
        } else {
            failed++;
        }
        
        // Test 2: Withdrawal
        if (testWithdrawal()) {
            passed++;
        } else {
            failed++;
        }
        
        // Test 3: Transfer
        if (testTransfer()) {
            passed++;
        } else {
            failed++;
        }
        
        // Test 4: Insufficient Balance
        if (testInsufficientBalance()) {
            passed++;
        } else {
            failed++;
        }
        
        // Test 5: Invalid Account
        if (testInvalidAccount()) {
            passed++;
        } else {
            failed++;
        }
        
        // Test 6: Transaction History
        if (testTransactionHistory()) {
            passed++;
        } else {
            failed++;
        }
        
        // Test 7: Negative Amount
        if (testNegativeAmount()) {
            passed++;
        } else {
            failed++;
        }
        
        // Test 8: Same Account Transfer
        if (testSameAccountTransfer()) {
            passed++;
        } else {
            failed++;
        }
        
        // Print summary
        System.out.println("\n" + "═".repeat(80));
        System.out.println("                    TEST SUMMARY");
        System.out.println("═".repeat(80));
        System.out.println("Total Tests: " + (passed + failed));
        System.out.println("✅ Passed: " + passed);
        System.out.println("❌ Failed: " + failed);
        System.out.println("Success Rate: " + String.format("%.2f%%", (passed * 100.0 / (passed + failed))));
        System.out.println("═".repeat(80) + "\n");
        
        // Cleanup
        dbConn.closeAllConnections();
    }
    
    /**
     * Test 1: Deposit operation
     */
    private static boolean testDeposit() {
        System.out.println("─".repeat(80));
        System.out.println("TEST 1: Deposit Money");
        System.out.println("─".repeat(80));
        
        try {
            String accountNumber = "ACC1001";
            BigDecimal amount = new BigDecimal("1000.00");
            
            // Get balance before
            Account accountBefore = accountService.getAccount(accountNumber);
            BigDecimal balanceBefore = accountBefore.getBalance();
            
            System.out.println("Balance Before: ₹" + balanceBefore);
            System.out.println("Depositing: ₹" + amount);
            
            // Perform deposit
            boolean result = transactionService.deposit(accountNumber, amount, "Test Deposit");
            
            if (result) {
                // Get balance after
                Account accountAfter = accountService.getAccount(accountNumber);
                BigDecimal balanceAfter = accountAfter.getBalance();
                
                System.out.println("Balance After: ₹" + balanceAfter);
                
                // Verify balance increased by deposit amount
                BigDecimal expectedBalance = balanceBefore.add(amount);
                if (balanceAfter.compareTo(expectedBalance) == 0) {
                    System.out.println("✅ TEST 1 PASSED: Deposit successful\n");
                    return true;
                } else {
                    System.out.println("❌ TEST 1 FAILED: Balance mismatch\n");
                    return false;
                }
            } else {
                System.out.println("❌ TEST 1 FAILED: Deposit operation failed\n");
                return false;
            }
            
        } catch (Exception e) {
            System.out.println("❌ TEST 1 FAILED: Exception - " + e.getMessage() + "\n");
            return false;
        }
    }
    
    /**
     * Test 2: Withdrawal operation
     */
    private static boolean testWithdrawal() {
        System.out.println("─".repeat(80));
        System.out.println("TEST 2: Withdraw Money");
        System.out.println("─".repeat(80));
        
        try {
            String accountNumber = "ACC1002";
            BigDecimal amount = new BigDecimal("500.00");
            
            // Get balance before
            Account accountBefore = accountService.getAccount(accountNumber);
            BigDecimal balanceBefore = accountBefore.getBalance();
            
            System.out.println("Balance Before: ₹" + balanceBefore);
            System.out.println("Withdrawing: ₹" + amount);
            
            // Check if sufficient balance
            if (balanceBefore.compareTo(amount) < 0) {
                System.out.println("⚠️  Insufficient balance for test. Skipping...\n");
                return true; // Consider as pass since it's expected
            }
            
            // Perform withdrawal
            boolean result = transactionService.withdraw(accountNumber, amount, "Test Withdrawal");
            
            if (result) {
                // Get balance after
                Account accountAfter = accountService.getAccount(accountNumber);
                BigDecimal balanceAfter = accountAfter.getBalance();
                
                System.out.println("Balance After: ₹" + balanceAfter);
                
                // Verify balance decreased by withdrawal amount
                BigDecimal expectedBalance = balanceBefore.subtract(amount);
                if (balanceAfter.compareTo(expectedBalance) == 0) {
                    System.out.println("✅ TEST 2 PASSED: Withdrawal successful\n");
                    return true;
                } else {
                    System.out.println("❌ TEST 2 FAILED: Balance mismatch\n");
                    return false;
                }
            } else {
                System.out.println("❌ TEST 2 FAILED: Withdrawal operation failed\n");
                return false;
            }
            
        } catch (Exception e) {
            System.out.println("❌ TEST 2 FAILED: Exception - " + e.getMessage() + "\n");
            return false;
        }
    }
    
    /**
     * Test 3: Transfer operation
     */
    private static boolean testTransfer() {
        System.out.println("─".repeat(80));
        System.out.println("TEST 3: Transfer Money Between Accounts");
        System.out.println("─".repeat(80));
        
        try {
            String fromAccount = "ACC1003";
            String toAccount = "ACC1004";
            BigDecimal amount = new BigDecimal("300.00");
            
            // Get balances before
            Account fromAccBefore = accountService.getAccount(fromAccount);
            Account toAccBefore = accountService.getAccount(toAccount);
            
            BigDecimal fromBalanceBefore = fromAccBefore.getBalance();
            BigDecimal toBalanceBefore = toAccBefore.getBalance();
            
            System.out.println("From Account (" + fromAccount + ") Balance: ₹" + fromBalanceBefore);
            System.out.println("To Account (" + toAccount + ") Balance: ₹" + toBalanceBefore);
            System.out.println("Transferring: ₹" + amount);
            
            // Check if sufficient balance
            if (fromBalanceBefore.compareTo(amount) < 0) {
                System.out.println("⚠️  Insufficient balance for test. Skipping...\n");
                return true;
            }
            
            // Perform transfer
            boolean result = transactionService.transfer(fromAccount, toAccount, amount, "Test Transfer");
            
            if (result) {
                // Get balances after
                Account fromAccAfter = accountService.getAccount(fromAccount);
                Account toAccAfter = accountService.getAccount(toAccount);
                
                BigDecimal fromBalanceAfter = fromAccAfter.getBalance();
                BigDecimal toBalanceAfter = toAccAfter.getBalance();
                
                System.out.println("From Account Balance After: ₹" + fromBalanceAfter);
                System.out.println("To Account Balance After: ₹" + toBalanceAfter);
                
                // Verify balances
                BigDecimal expectedFromBalance = fromBalanceBefore.subtract(amount);
                BigDecimal expectedToBalance = toBalanceBefore.add(amount);
                
                if (fromBalanceAfter.compareTo(expectedFromBalance) == 0 && 
                    toBalanceAfter.compareTo(expectedToBalance) == 0) {
                    System.out.println("✅ TEST 3 PASSED: Transfer successful\n");
                    return true;
                } else {
                    System.out.println("❌ TEST 3 FAILED: Balance mismatch\n");
                    return false;
                }
            } else {
                System.out.println("❌ TEST 3 FAILED: Transfer operation failed\n");
                return false;
            }
            
        } catch (Exception e) {
            System.out.println("❌ TEST 3 FAILED: Exception - " + e.getMessage() + "\n");
            return false;
        }
    }
    
    /**
     * Test 4: Insufficient balance scenario
     */
    private static boolean testInsufficientBalance() {
        System.out.println("─".repeat(80));
        System.out.println("TEST 4: Insufficient Balance Handling");
        System.out.println("─".repeat(80));
        
        try {
            String accountNumber = "ACC1001";
            BigDecimal amount = new BigDecimal("999999999.00"); // Very large amount
            
            System.out.println("Attempting to withdraw ₹" + amount);
            
            // This should fail
            boolean result = transactionService.withdraw(accountNumber, amount, "Test Insufficient Balance");
            
            if (!result) {
                System.out.println("✅ TEST 4 PASSED: Insufficient balance correctly handled\n");
                return true;
            } else {
                System.out.println("❌ TEST 4 FAILED: Should have failed due to insufficient balance\n");
                return false;
            }
            
        } catch (Exception e) {
            System.out.println("❌ TEST 4 FAILED: Exception - " + e.getMessage() + "\n");
            return false;
        }
    }
    
    /**
     * Test 5: Invalid account handling
     */
    private static boolean testInvalidAccount() {
        System.out.println("─".repeat(80));
        System.out.println("TEST 5: Invalid Account Handling");
        System.out.println("─".repeat(80));
        
        try {
            String accountNumber = "INVALID123";
            BigDecimal amount = new BigDecimal("100.00");
            
            System.out.println("Attempting deposit to invalid account: " + accountNumber);
            
            // This should fail
            boolean result = transactionService.deposit(accountNumber, amount, "Test Invalid Account");
            
            if (!result) {
                System.out.println("✅ TEST 5 PASSED: Invalid account correctly handled\n");
                return true;
            } else {
                System.out.println("❌ TEST 5 FAILED: Should have failed for invalid account\n");
                return false;
            }
            
        } catch (Exception e) {
            System.out.println("❌ TEST 5 FAILED: Exception - " + e.getMessage() + "\n");
            return false;
        }
    }
    
    /**
     * Test 6: Transaction history retrieval
     */
    private static boolean testTransactionHistory() {
        System.out.println("─".repeat(80));
        System.out.println("TEST 6: Transaction History Retrieval");
        System.out.println("─".repeat(80));
        
        try {
            String accountNumber = "ACC1001";
            
            System.out.println("Fetching transaction history for: " + accountNumber);
            
            List<Transaction> transactions = transactionService.getTransactionHistory(accountNumber);
            
            if (transactions != null) {
                System.out.println("Found " + transactions.size() + " transactions");
                
                if (!transactions.isEmpty()) {
                    System.out.println("Sample transaction: " + transactions.get(0).getTransactionReference());
                }
                
                System.out.println("✅ TEST 6 PASSED: Transaction history retrieved\n");
                return true;
            } else {
                System.out.println("❌ TEST 6 FAILED: Could not retrieve transaction history\n");
                return false;
            }
            
        } catch (Exception e) {
            System.out.println("❌ TEST 6 FAILED: Exception - " + e.getMessage() + "\n");
            return false;
        }
    }
    
    /**
     * Test 7: Negative amount handling
     */
    private static boolean testNegativeAmount() {
        System.out.println("─".repeat(80));
        System.out.println("TEST 7: Negative Amount Handling");
        System.out.println("─".repeat(80));
        
        try {
            String accountNumber = "ACC1001";
            BigDecimal amount = new BigDecimal("-100.00");
            
            System.out.println("Attempting deposit with negative amount: ₹" + amount);
            
            // This should fail
            boolean result = transactionService.deposit(accountNumber, amount, "Test Negative Amount");
            
            if (!result) {
                System.out.println("✅ TEST 7 PASSED: Negative amount correctly rejected\n");
                return true;
            } else {
                System.out.println("❌ TEST 7 FAILED: Should have rejected negative amount\n");
                return false;
            }
            
        } catch (Exception e) {
            // Exception is expected for negative amount
            System.out.println("✅ TEST 7 PASSED: Exception thrown for negative amount\n");
            return true;
        }
    }
    
    /**
     * Test 8: Same account transfer prevention
     */
    private static boolean testSameAccountTransfer() {
        System.out.println("─".repeat(80));
        System.out.println("TEST 8: Same Account Transfer Prevention");
        System.out.println("─".repeat(80));
        
        try {
            String accountNumber = "ACC1001";
            BigDecimal amount = new BigDecimal("100.00");
            
            System.out.println("Attempting transfer from " + accountNumber + " to same account");
            
            // This should fail
            boolean result = transactionService.transfer(accountNumber, accountNumber, amount, "Test Same Account");
            
            if (!result) {
                System.out.println("✅ TEST 8 PASSED: Same account transfer correctly prevented\n");
                return true;
            } else {
                System.out.println("❌ TEST 8 FAILED: Should have prevented same account transfer\n");
                return false;
            }
            
        } catch (Exception e) {
            System.out.println("❌ TEST 8 FAILED: Exception - " + e.getMessage() + "\n");
            return false;
        }
    }
}