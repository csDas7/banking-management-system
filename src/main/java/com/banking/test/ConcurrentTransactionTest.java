package main.java.com.banking.test;

import main.java.com.banking.services.TransactionService;

import java.math.BigDecimal;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Test class to demonstrate concurrent transaction processing
 * Shows thread-safe operations and synchronization
 */
public class ConcurrentTransactionTest {
    
    private static final TransactionService transactionService = new TransactionService();
    
    public static void main(String[] args) {
        System.out.println("\n" + "═".repeat(80));
        System.out.println("           CONCURRENT TRANSACTION PROCESSING TEST");
        System.out.println("═".repeat(80));
        System.out.println("This test demonstrates thread-safe transaction processing");
        System.out.println("Multiple threads will perform transactions simultaneously");
        System.out.println("═".repeat(80) + "\n");
        
        // Test 1: Multiple deposits on same account
        System.out.println("TEST 1: Multiple Concurrent Deposits on Account ACC1001");
        System.out.println("─".repeat(80));
        testConcurrentDeposits();
        
        // Wait
        sleep(2000);
        
        // Test 2: Multiple withdrawals on same account
        System.out.println("\nTEST 2: Multiple Concurrent Withdrawals on Account ACC1001");
        System.out.println("─".repeat(80));
        testConcurrentWithdrawals();
        
        // Wait
        sleep(2000);
        
        // Test 3: Concurrent transfers
        System.out.println("\nTEST 3: Concurrent Transfers Between Accounts");
        System.out.println("─".repeat(80));
        testConcurrentTransfers();
        
        System.out.println("\n" + "═".repeat(80));
        System.out.println("           ALL CONCURRENT TESTS COMPLETED");
        System.out.println("═".repeat(80) + "\n");
    }
    
    /**
     * Test concurrent deposits
     */
    private static void testConcurrentDeposits() {
        ExecutorService executor = Executors.newFixedThreadPool(5);
        
        // Create 5 threads that will deposit money simultaneously
        for (int i = 1; i <= 5; i++) {
            final int threadNum = i;
            executor.submit(() -> {
                String threadName = "DepositThread-" + threadNum;
                Thread.currentThread().setName(threadName);
                
                BigDecimal amount = new BigDecimal(1000 * threadNum);
                System.out.println("🔹 " + threadName + " starting deposit of ₹" + amount);
                
                boolean success = transactionService.deposit(
                    "ACC1001", 
                    amount, 
                    "Concurrent deposit from " + threadName
                );
                
                if (success) {
                    System.out.println("✅ " + threadName + " completed successfully");
                } else {
                    System.out.println("❌ " + threadName + " failed");
                }
            });
        }
        
        shutdownExecutor(executor);
    }
    
    /**
     * Test concurrent withdrawals
     */
    private static void testConcurrentWithdrawals() {
        ExecutorService executor = Executors.newFixedThreadPool(3);
        
        // Create 3 threads that will withdraw money simultaneously
        for (int i = 1; i <= 3; i++) {
            final int threadNum = i;
            executor.submit(() -> {
                String threadName = "WithdrawalThread-" + threadNum;
                Thread.currentThread().setName(threadName);
                
                BigDecimal amount = new BigDecimal(500 * threadNum);
                System.out.println("🔹 " + threadName + " starting withdrawal of ₹" + amount);
                
                boolean success = transactionService.withdraw(
                    "ACC1001", 
                    amount, 
                    "Concurrent withdrawal from " + threadName
                );
                
                if (success) {
                    System.out.println("✅ " + threadName + " completed successfully");
                } else {
                    System.out.println("❌ " + threadName + " failed");
                }
            });
        }
        
        shutdownExecutor(executor);
    }
    
    /**
     * Test concurrent transfers
     */
    private static void testConcurrentTransfers() {
        ExecutorService executor = Executors.newFixedThreadPool(4);
        
        // Create multiple transfer threads
        String[][] transfers = {
            {"ACC1001", "ACC1002", "500"},
            {"ACC1002", "ACC1003", "300"},
            {"ACC1003", "ACC1004", "400"},
            {"ACC1004", "ACC1001", "200"}
        };
        
        for (int i = 0; i < transfers.length; i++) {
            final int threadNum = i;
            final String from = transfers[i][0];
            final String to = transfers[i][1];
            final BigDecimal amount = new BigDecimal(transfers[i][2]);
            
            executor.submit(() -> {
                String threadName = "TransferThread-" + (threadNum + 1);
                Thread.currentThread().setName(threadName);
                
                System.out.println("🔹 " + threadName + " transferring ₹" + amount + 
                                 " from " + from + " to " + to);
                
                boolean success = transactionService.transfer(
                    from, 
                    to, 
                    amount, 
                    "Concurrent transfer from " + threadName
                );
                
                if (success) {
                    System.out.println("✅ " + threadName + " completed successfully");
                } else {
                    System.out.println("❌ " + threadName + " failed");
                }
            });
        }
        
        shutdownExecutor(executor);
    }
    
    /**
     * Shutdown executor and wait for completion
     */
    private static void shutdownExecutor(ExecutorService executor) {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * Sleep helper method
     */
    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
