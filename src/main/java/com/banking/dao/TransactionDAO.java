package main.java.com.banking.dao;

import main.java.com.banking.model.Transaction;
import main.java.com.banking.model.TransactionStatus;
import main.java.com.banking.model.TransactionType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Transaction entity
 * Handles all database operations for transactions
 */
public class TransactionDAO {
    
    private final DatabaseConnection dbConnection;
    
    public TransactionDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Create a new transaction record
     */
    public boolean createTransaction(Transaction transaction) {
        String sql = "INSERT INTO transactions (transaction_reference, account_id, transaction_type, " +
                     "amount, balance_before, balance_after, to_account_id, description, status, processed_by) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            
            pstmt.setString(1, transaction.getTransactionReference());
            pstmt.setInt(2, transaction.getAccountId());
            pstmt.setString(3, transaction.getTransactionType().name());
            pstmt.setBigDecimal(4, transaction.getAmount());
            pstmt.setBigDecimal(5, transaction.getBalanceBefore());
            pstmt.setBigDecimal(6, transaction.getBalanceAfter());
            
            if (transaction.getToAccountId() != null) {
                pstmt.setInt(7, transaction.getToAccountId());
            } else {
                pstmt.setNull(7, Types.INTEGER);
            }
            
            pstmt.setString(8, transaction.getDescription());
            pstmt.setString(9, transaction.getStatus().name());
            pstmt.setString(10, transaction.getProcessedBy());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    transaction.setTransactionId(rs.getLong(1));
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error creating transaction: " + e.getMessage());
            return false;
        } finally {
            dbConnection.releaseConnection(conn);
        }
        
        return false;
    }
    
    /**
     * Get transaction by ID
     */
    public Transaction getTransactionById(long transactionId) {
        String sql = "SELECT * FROM transactions WHERE transaction_id = ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, transactionId);
            
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToTransaction(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error fetching transaction: " + e.getMessage());
        } finally {
            dbConnection.releaseConnection(conn);
        }
        
        return null;
    }
    
    /**
     * Get transaction by reference number
     */
    public Transaction getTransactionByReference(String reference) {
        String sql = "SELECT * FROM transactions WHERE transaction_reference = ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, reference);
            
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToTransaction(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error fetching transaction: " + e.getMessage());
        } finally {
            dbConnection.releaseConnection(conn);
        }
        
        return null;
    }
    
    /**
     * Get all transactions for an account
     */
    public List<Transaction> getTransactionsByAccountId(int accountId) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE account_id = ? ORDER BY transaction_date DESC";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, accountId);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error fetching transactions: " + e.getMessage());
        } finally {
            dbConnection.releaseConnection(conn);
        }
        
        return transactions;
    }
    
    /**
     * Get recent transactions (last N transactions)
     */
    public List<Transaction> getRecentTransactions(int limit) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions ORDER BY transaction_date DESC LIMIT ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, limit);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error fetching recent transactions: " + e.getMessage());
        } finally {
            dbConnection.releaseConnection(conn);
        }
        
        return transactions;
    }
    
    /**
     * Update transaction status
     */
    public boolean updateTransactionStatus(long transactionId, TransactionStatus status) {
        String sql = "UPDATE transactions SET status = ? WHERE transaction_id = ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, status.name());
            pstmt.setLong(2, transactionId);
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error updating transaction status: " + e.getMessage());
            return false;
        } finally {
            dbConnection.releaseConnection(conn);
        }
    }
    
    /**
     * Get transaction count for an account
     */
    public int getTransactionCount(int accountId) {
        String sql = "SELECT COUNT(*) as count FROM transactions WHERE account_id = ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, accountId);
            
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count");
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error getting transaction count: " + e.getMessage());
        } finally {
            dbConnection.releaseConnection(conn);
        }
        
        return 0;
    }
    
    /**
     * Get pending transactions
     */
    public List<Transaction> getPendingTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE status = 'PENDING' ORDER BY transaction_date";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error fetching pending transactions: " + e.getMessage());
        } finally {
            dbConnection.releaseConnection(conn);
        }
        
        return transactions;
    }
    
    /**
     * Map ResultSet to Transaction object
     */
    private Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setTransactionId(rs.getLong("transaction_id"));
        transaction.setTransactionReference(rs.getString("transaction_reference"));
        transaction.setAccountId(rs.getInt("account_id"));
        transaction.setTransactionType(TransactionType.valueOf(rs.getString("transaction_type")));
        transaction.setAmount(rs.getBigDecimal("amount"));
        transaction.setBalanceBefore(rs.getBigDecimal("balance_before"));
        transaction.setBalanceAfter(rs.getBigDecimal("balance_after"));
        
        int toAccountId = rs.getInt("to_account_id");
        if (!rs.wasNull()) {
            transaction.setToAccountId(toAccountId);
        }
        
        transaction.setDescription(rs.getString("description"));
        transaction.setStatus(TransactionStatus.valueOf(rs.getString("status")));
        transaction.setProcessedBy(rs.getString("processed_by"));
        
        Timestamp transactionDate = rs.getTimestamp("transaction_date");
        if (transactionDate != null) {
            transaction.setTransactionDate(transactionDate.toLocalDateTime());
        }
        
        return transaction;
    }
}