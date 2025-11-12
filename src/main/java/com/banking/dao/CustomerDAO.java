package main.java.com.banking.dao;

import main.java.com.banking.model.Customer;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Customer entity
 * Handles all database operations for customers
 */
public class CustomerDAO {
    
    private final DatabaseConnection dbConnection;
    
    public CustomerDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Create a new customer
     */
    public boolean createCustomer(Customer customer) {
        String sql = "INSERT INTO customers (first_name, last_name, email, phone, address, date_of_birth) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            
            pstmt.setString(1, customer.getFirstName());
            pstmt.setString(2, customer.getLastName());
            pstmt.setString(3, customer.getEmail());
            pstmt.setString(4, customer.getPhone());
            pstmt.setString(5, customer.getAddress());
            pstmt.setDate(6, Date.valueOf(customer.getDateOfBirth()));
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    customer.setCustomerId(rs.getInt(1));
                }
                System.out.println("✅ Customer created successfully: " + customer.getFullName());
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error creating customer: " + e.getMessage());
            return false;
        } finally {
            dbConnection.releaseConnection(conn);
        }
        
        return false;
    }
    
    /**
     * Get customer by ID
     */
    public Customer getCustomerById(int customerId) {
        String sql = "SELECT * FROM customers WHERE customer_id = ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, customerId);
            
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToCustomer(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error fetching customer: " + e.getMessage());
        } finally {
            dbConnection.releaseConnection(conn);
        }
        
        return null;
    }
    
    /**
     * Get customer by email
     */
    public Customer getCustomerByEmail(String email) {
        String sql = "SELECT * FROM customers WHERE email = ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, email);
            
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToCustomer(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error fetching customer: " + e.getMessage());
        } finally {
            dbConnection.releaseConnection(conn);
        }
        
        return null;
    }
    
    /**
     * Get all customers
     */
    public List<Customer> getAllCustomers() {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM customers ORDER BY customer_id";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                customers.add(mapResultSetToCustomer(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error fetching customers: " + e.getMessage());
        } finally {
            dbConnection.releaseConnection(conn);
        }
        
        return customers;
    }
    
    /**
     * Update customer information
     */
    public boolean updateCustomer(Customer customer) {
        String sql = "UPDATE customers SET first_name = ?, last_name = ?, email = ?, " +
                     "phone = ?, address = ?, date_of_birth = ?, updated_at = CURRENT_TIMESTAMP " +
                     "WHERE customer_id = ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, customer.getFirstName());
            pstmt.setString(2, customer.getLastName());
            pstmt.setString(3, customer.getEmail());
            pstmt.setString(4, customer.getPhone());
            pstmt.setString(5, customer.getAddress());
            pstmt.setDate(6, Date.valueOf(customer.getDateOfBirth()));
            pstmt.setInt(7, customer.getCustomerId());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("✅ Customer updated successfully");
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error updating customer: " + e.getMessage());
        } finally {
            dbConnection.releaseConnection(conn);
        }
        
        return false;
    }
    
    /**
     * Delete customer
     */
    public boolean deleteCustomer(int customerId) {
        String sql = "DELETE FROM customers WHERE customer_id = ?";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, customerId);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("✅ Customer deleted successfully");
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error deleting customer: " + e.getMessage());
        } finally {
            dbConnection.releaseConnection(conn);
        }
        
        return false;
    }
    
    /**
     * Map ResultSet to Customer object
     */
    private Customer mapResultSetToCustomer(ResultSet rs) throws SQLException {
        Customer customer = new Customer();
        customer.setCustomerId(rs.getInt("customer_id"));
        customer.setFirstName(rs.getString("first_name"));
        customer.setLastName(rs.getString("last_name"));
        customer.setEmail(rs.getString("email"));
        customer.setPhone(rs.getString("phone"));
        customer.setAddress(rs.getString("address"));
        
        Date dob = rs.getDate("date_of_birth");
        if (dob != null) {
            customer.setDateOfBirth(dob.toLocalDate());
        }
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            customer.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            customer.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return customer;
    }
}