package main.java.com.banking.services;

import main.java.com.banking.dao.AccountDAO;
import main.java.com.banking.dao.TransactionDAO;
import main.java.com.banking.model.Account;
import main.java.com.banking.model.Transaction;
import main.java.com.banking.model.TransactionStatus;
import main.java.com.banking.model.TransactionType;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Service layer for transaction operations
 * Implements thread-safe transaction processing with synchronization
 * Demonstrates: Multithreading, Synchronization, Transaction Management
 */
public class TransactionService {
    
    private static AccountDAO accountDAO;
    private static TransactionDAO transactionDAO = new TransactionDAO();
    private static ReentrantLock transactionLock;
    
    public TransactionService() {
        TransactionService.accountDAO = new AccountDAO();
        TransactionService.transactionDAO = new TransactionDAO();
        TransactionService.transactionLock = new ReentrantLock(true); // Fair lock
    }
    
    /**
     * Process deposit transaction (Thread-safe)
     */
    public synchronized boolean deposit(String accountNumber, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("❌ Invalid amount. Must be positive.");
            return false;
        }
        
        transactionLock.lock();
        try {
            // Get account
            Account account = accountDAO.getAccountByNumber(accountNumber);
            if (account == null) {
                System.out.println("❌ Account not found: " + accountNumber);
                return false;
            }
            
            if (!account.isActive()) {
                System.out.println("❌ Account is not active");
                return false;
            }
            
            // Lock account for transaction
            accountDAO.lockAccountForTransaction(account.getAccountId(), 
                Thread.currentThread().getName());
            
            // Create transaction record
            Transaction transaction = new Transaction(
                account.getAccountId(), 
                TransactionType.DEPOSIT, 
                amount, 
                description
            );
            
            BigDecimal balanceBefore = account.getBalance();
            BigDecimal balanceAfter = balanceBefore.add(amount);
            
            transaction.setBalanceBefore(balanceBefore);
            transaction.setBalanceAfter(balanceAfter);
            transaction.setStatus(TransactionStatus.PENDING);
            transaction.setProcessedBy(Thread.currentThread().getName());
            
            // Save transaction
            boolean txnCreated = transactionDAO.createTransaction(transaction);
            
            if (txnCreated) {
                // Update account balance
                boolean balanceUpdated = accountDAO.updateBalance(
                    account.getAccountId(), 
                    balanceAfter
                );
                
                if (balanceUpdated) {
                    // Mark transaction as completed
                    transactionDAO.updateTransactionStatus(
                        transaction.getTransactionId(), 
                        TransactionStatus.COMPLETED
                    );
                    
                    System.out.println("✅ Deposit successful!");
                    System.out.println("   Transaction Ref: " + transaction.getTransactionReference());
                    System.out.println("   Amount: ₹" + amount);
                    System.out.println("   New Balance: ₹" + balanceAfter);
                    
                    return true;
                } else {
                    // Rollback transaction
                    transactionDAO.updateTransactionStatus(
                        transaction.getTransactionId(), 
                        TransactionStatus.FAILED
                    );
                    System.out.println("❌ Failed to update balance");
                }
            }
            
            return false;
            
        } catch (Exception e) {
            System.err.println("❌ Deposit failed: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            transactionLock.unlock();
        }
    }
    
    /**
     * Process withdrawal transaction (Thread-safe)
     */
    public synchronized static boolean withdraw(String accountNumber, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("❌ Invalid amount. Must be positive.");
            return false;
        }
        
        transactionLock.lock();
        try {
            // Get account
            Account account = accountDAO.getAccountByNumber(accountNumber);
            if (account == null) {
                System.out.println("❌ Account not found: " + accountNumber);
                return false;
            }
            
            if (!account.isActive()) {
                System.out.println("❌ Account is not active");
                return false;
            }
            
            // Check sufficient balance
            if (account.getBalance().compareTo(amount) < 0) {
                System.out.println("❌ Insufficient balance");
                System.out.println("   Available: ₹" + account.getBalance());
                System.out.println("   Required: ₹" + amount);
                return false;
            }
            
            // Lock account for transaction
            accountDAO.lockAccountForTransaction(account.getAccountId(), 
                Thread.currentThread().getName());
            
            // Create transaction record
            Transaction transaction = new Transaction(
                account.getAccountId(), 
                TransactionType.WITHDRAWAL, 
                amount, 
                description
            );
            
            BigDecimal balanceBefore = account.getBalance();
            BigDecimal balanceAfter = balanceBefore.subtract(amount);
            
            transaction.setBalanceBefore(balanceBefore);
            transaction.setBalanceAfter(balanceAfter);
            transaction.setStatus(TransactionStatus.PENDING);
            transaction.setProcessedBy(Thread.currentThread().getName());
            
            // Save transaction
            boolean txnCreated = transactionDAO.createTransaction(transaction);
            
            if (txnCreated) {
                // Update account balance
                boolean balanceUpdated = accountDAO.updateBalance(
                    account.getAccountId(), 
                    balanceAfter
                );
                
                if (balanceUpdated) {
                    // Mark transaction as completed
                    transactionDAO.updateTransactionStatus(
                        transaction.getTransactionId(), 
                        TransactionStatus.COMPLETED
                    );
                    
                    System.out.println("✅ Withdrawal successful!");
                    System.out.println("   Transaction Ref: " + transaction.getTransactionReference());
                    System.out.println("   Amount: ₹" + amount);
                    System.out.println("   New Balance: ₹" + balanceAfter);
                    
                    // Unlock account
                    accountDAO.unlockAccount(account.getAccountId());
                    return true;
                } else {
                    // Rollback transaction
                    transactionDAO.updateTransactionStatus(
                        transaction.getTransactionId(), 
                        TransactionStatus.FAILED
                    );
                    System.out.println("❌ Failed to update balance");
                }
            }
            
            accountDAO.unlockAccount(account.getAccountId());
            return false;
            
        } catch (Exception e) {
            System.err.println("❌ Withdrawal failed: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            transactionLock.unlock();
        }
    }
    
    /**
     * Process transfer transaction (Thread-safe with dual account locking)
     */
    public synchronized boolean transfer(String fromAccountNumber, String toAccountNumber, 
                                        BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("❌ Invalid amount. Must be positive.");
            return false;
        }
        
        if (fromAccountNumber.equals(toAccountNumber)) {
            System.out.println("❌ Cannot transfer to the same account");
            return false;
        }
        
        transactionLock.lock();
        try {
            // Get both accounts
            Account fromAccount = accountDAO.getAccountByNumber(fromAccountNumber);
            Account toAccount = accountDAO.getAccountByNumber(toAccountNumber);
            
            if (fromAccount == null) {
                System.out.println("❌ Source account not found: " + fromAccountNumber);
                return false;
            }
            
            if (toAccount == null) {
                System.out.println("❌ Destination account not found: " + toAccountNumber);
                return false;
            }
            
            if (!fromAccount.isActive() || !toAccount.isActive()) {
                System.out.println("❌ One or both accounts are not active");
                return false;
            }
            
            // Check sufficient balance
            if (fromAccount.getBalance().compareTo(amount) < 0) {
                System.out.println("❌ Insufficient balance in source account");
                return false;
            }
            
            // Lock both accounts (always lock in same order to prevent deadlock)
            int lockOrder = fromAccount.getAccountId() < toAccount.getAccountId() ? 1 : -1;
            if (lockOrder > 0) {
                accountDAO.lockAccountForTransaction(fromAccount.getAccountId(), 
                    Thread.currentThread().getName());
                accountDAO.lockAccountForTransaction(toAccount.getAccountId(), 
                    Thread.currentThread().getName());
            } else {
                accountDAO.lockAccountForTransaction(toAccount.getAccountId(), 
                    Thread.currentThread().getName());
                accountDAO.lockAccountForTransaction(fromAccount.getAccountId(), 
                    Thread.currentThread().getName());
            }
            
            // Create debit transaction
            Transaction debitTxn = new Transaction(
                fromAccount.getAccountId(), 
                TransactionType.TRANSFER, 
                amount, 
                description + " (Transfer to " + toAccountNumber + ")"
            );
            debitTxn.setToAccountId(toAccount.getAccountId());
            debitTxn.setBalanceBefore(fromAccount.getBalance());
            debitTxn.setBalanceAfter(fromAccount.getBalance().subtract(amount));
            debitTxn.setStatus(TransactionStatus.PENDING);
            debitTxn.setProcessedBy(Thread.currentThread().getName());
            
            // Create credit transaction
            Transaction creditTxn = new Transaction(
                toAccount.getAccountId(), 
                TransactionType.TRANSFER, 
                amount, 
                description + " (Transfer from " + fromAccountNumber + ")"
            );
            creditTxn.setBalanceBefore(toAccount.getBalance());
            creditTxn.setBalanceAfter(toAccount.getBalance().add(amount));
            creditTxn.setStatus(TransactionStatus.PENDING);
            creditTxn.setProcessedBy(Thread.currentThread().getName());
            
            // Execute transfer atomically
            boolean debitCreated = transactionDAO.createTransaction(debitTxn);
            boolean creditCreated = transactionDAO.createTransaction(creditTxn);
            
            if (debitCreated && creditCreated) {
                boolean fromUpdated = accountDAO.updateBalance(
                    fromAccount.getAccountId(), 
                    debitTxn.getBalanceAfter()
                );
                boolean toUpdated = accountDAO.updateBalance(
                    toAccount.getAccountId(), 
                    creditTxn.getBalanceAfter()
                );
                
                if (fromUpdated && toUpdated) {
                    transactionDAO.updateTransactionStatus(
                        debitTxn.getTransactionId(), 
                        TransactionStatus.COMPLETED
                    );
                    transactionDAO.updateTransactionStatus(
                        creditTxn.getTransactionId(), 
                        TransactionStatus.COMPLETED
                    );
                    
                    System.out.println("✅ Transfer successful!");
                    System.out.println("   From: " + fromAccountNumber);
                    System.out.println("   To: " + toAccountNumber);
                    System.out.println("   Amount: ₹" + amount);
                    System.out.println("   Transaction Ref: " + debitTxn.getTransactionReference());
                    
                    // Unlock accounts
                    accountDAO.unlockAccount(fromAccount.getAccountId());
                    accountDAO.unlockAccount(toAccount.getAccountId());
                    return true;
                } else {
                    // Rollback
                    transactionDAO.updateTransactionStatus(
                        debitTxn.getTransactionId(), 
                        TransactionStatus.ROLLED_BACK
                    );
                    transactionDAO.updateTransactionStatus(
                        creditTxn.getTransactionId(), 
                        TransactionStatus.ROLLED_BACK
                    );
                    System.out.println("❌ Transfer failed - rolled back");
                }
            }
            
            accountDAO.unlockAccount(fromAccount.getAccountId());
            accountDAO.unlockAccount(toAccount.getAccountId());
            return false;
            
        } catch (Exception e) {
            System.err.println("❌ Transfer failed: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            transactionLock.unlock();
        }
    }
    
    /**
     * Get transaction history for an account
     */
    public List<Transaction> getTransactionHistory(String accountNumber) {
        Account account = accountDAO.getAccountByNumber(accountNumber);
        if (account != null) {
            return transactionDAO.getTransactionsByAccountId(account.getAccountId());
        }
        return null;
    }
    
    /**
     * Get recent transactions
     */
    public List<Transaction> getRecentTransactions(int limit) {
        return transactionDAO.getRecentTransactions(limit);
    }

    public static boolean testWithdrawal(String string, BigDecimal amount, String string2) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'testWithdrawal'");
    }
}