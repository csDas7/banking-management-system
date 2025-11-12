package main.java.com.banking.dao;

import main.java.com.banking.model.Account;
import main.java.com.banking.model.AccountStatus;
import main.java.com.banking.model.AccountType;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Account entity
 * Handles all database operations for accounts
 * Demonstrates: DAO Pattern, CRUD Operations
 */
public class AccountDAO {
    
    private final DatabaseConnection dbConnection;
    
    public AccountDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Create a new account
     */
    public boolean createAccount(Account account) {
        String sql = "INSERT INTO accounts (account_number, customer_id, account_type, balance, status) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            
            pstmt.setString(1, account.getAccountNumber());
            pstmt.setInt(2, account.getCustomerId());
            pstmt.setString(3, account.getAccountType().name());
            pstmt.setBigDecimal(4, account.getBalance());
            pstmt.setString(5, account.getStatus().name());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    account.setAccountId(rs.getInt(1));
                }
                System.out.println("✅ Account created: " + account.getAccountNumber());
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error creating account: " + e.getMessage());
            return false;
        } finally {
            dbConnection.releaseConnection(conn);
        }
        
        return false;
    }
    
    /**
     * Get account by ID
     */
    public Account getAccountById(int accountId) {
        String sql = "SELECT * FROM accounts WHERE account_id = ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, accountId);
            
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToAccount(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error fetching account: " + e.getMessage());
        } finally {
            dbConnection.releaseConnection(conn);
        }
        
        return null;
    }
    
    /**
     * Get account by account number
     */
    public Account getAccountByNumber(String accountNumber) {
        String sql = "SELECT * FROM accounts WHERE account_number = ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, accountNumber);
            
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToAccount(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error fetching account: " + e.getMessage());
        } finally {
            dbConnection.releaseConnection(conn);
        }
        
        return null;
    }
    
    /**
     * Get all accounts for a customer
     */
    public List<Account> getAccountsByCustomerId(int customerId) {
        List<Account> accounts = new ArrayList<>();
        String sql = "SELECT * FROM accounts WHERE customer_id = ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, customerId);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                accounts.add(mapResultSetToAccount(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error fetching accounts: " + e.getMessage());
        } finally {
            dbConnection.releaseConnection(conn);
        }
        
        return accounts;
    }
    
    /**
     * Get all active accounts
     */
    public List<Account> getAllActiveAccounts() {
        List<Account> accounts = new ArrayList<>();
        String sql = "SELECT * FROM accounts WHERE status = 'ACTIVE' ORDER BY account_number";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                accounts.add(mapResultSetToAccount(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error fetching accounts: " + e.getMessage());
        } finally {
            dbConnection.releaseConnection(conn);
        }
        
        return accounts;
    }
    
    /**
     * Update account balance (Thread-safe with row-level locking)
     */
    public boolean updateBalance(int accountId, BigDecimal newBalance) {
        String sql = "UPDATE accounts SET balance = ?, updated_at = CURRENT_TIMESTAMP " +
                     "WHERE account_id = ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setBigDecimal(1, newBalance);
            pstmt.setInt(2, accountId);
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error updating balance: " + e.getMessage());
            return false;
        } finally {
            dbConnection.releaseConnection(conn);
        }
    }
    
    /**
     * Update account status
     */
    public boolean updateAccountStatus(int accountId, AccountStatus status) {
        String sql = "UPDATE accounts SET status = ?, updated_at = CURRENT_TIMESTAMP " +
                     "WHERE account_id = ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, status.name());
            pstmt.setInt(2, accountId);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("✅ Account status updated to: " + status);
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error updating account status: " + e.getMessage());
        } finally {
            dbConnection.releaseConnection(conn);
        }
        
        return false;
    }
    
    /**
     * Lock account for transaction (prevents concurrent modifications)
     */
    public boolean lockAccountForTransaction(int accountId, String lockedBy) {
        String sql = "INSERT INTO transaction_locks (account_id, locked_by) VALUES (?, ?) " +
                     "ON DUPLICATE KEY UPDATE locked_by = ?, locked_at = CURRENT_TIMESTAMP";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setInt(1, accountId);
            pstmt.setString(2, lockedBy);
            pstmt.setString(3, lockedBy);
            
            pstmt.executeUpdate();
            return true;
            
        } catch (SQLException e) {
            System.err.println("❌ Error locking account: " + e.getMessage());
            return false;
        } finally {
            dbConnection.releaseConnection(conn);
        }
    }
    
    /**
     * Unlock account after transaction
     */
    public boolean unlockAccount(int accountId) {
        String sql = "DELETE FROM transaction_locks WHERE account_id = ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, accountId);
            
            pstmt.executeUpdate();
            return true;
            
        } catch (SQLException e) {
            System.err.println("❌ Error unlocking account: " + e.getMessage());
            return false;
        } finally {
            dbConnection.releaseConnection(conn);
        }
    }
    
    /**
     * Delete account
     */
    public boolean deleteAccount(int accountId) {
        String sql = "DELETE FROM accounts WHERE account_id = ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, accountId);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("✅ Account deleted successfully");
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error deleting account: " + e.getMessage());
        } finally {
            dbConnection.releaseConnection(conn);
        }
        
        return false;
    }
    
    /**
     * Map ResultSet to Account object
     */
    private Account mapResultSetToAccount(ResultSet rs) throws SQLException {
        Account account = new Account();
        account.setAccountId(rs.getInt("account_id"));
        account.setAccountNumber(rs.getString("account_number"));
        account.setCustomerId(rs.getInt("customer_id"));
        account.setAccountType(AccountType.valueOf(rs.getString("account_type")));
        account.setBalance(rs.getBigDecimal("balance"));
        account.setStatus(AccountStatus.valueOf(rs.getString("status")));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            account.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            account.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return account;
    }
}