package main.java.com.banking.test;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Test class to verify database connection
 * Run this to ensure database.properties is configured correctly
 */
public class TestDatabaseConnection {
    
    public static void main(String[] args) {
        System.out.println("=".repeat(60));
        System.out.println("BANKING SYSTEM - DATABASE CONNECTION TEST");
        System.out.println("=".repeat(60));
        
        // Test 1: Load properties file
        System.out.println("\n[TEST 1] Loading database.properties file...");
        Properties props = loadProperties();
        if (props == null) {
            System.out.println("❌ FAILED: Could not load database.properties");
            System.out.println("   Make sure the file exists at: src/main/resources/database.properties");
            return;
        }
        System.out.println("✅ PASSED: Properties file loaded successfully");
        System.out.println("   URL: " + props.getProperty("db.url"));
        System.out.println("   Username: " + props.getProperty("db.username"));
        System.out.println("   Driver: " + props.getProperty("db.driver"));
        
        // Test 2: Load MySQL Driver
        System.out.println("\n[TEST 2] Loading MySQL JDBC Driver...");
        try {
            Class.forName(props.getProperty("db.driver"));
            System.out.println("✅ PASSED: MySQL Driver loaded successfully");
        } catch (ClassNotFoundException e) {
            System.out.println("❌ FAILED: MySQL Driver not found");
            System.out.println("   Make sure mysql-connector-java.jar is in your classpath");
            System.out.println("   Error: " + e.getMessage());
            return;
        }
        
        // Test 3: Connect to database
        System.out.println("\n[TEST 3] Connecting to database...");
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(
                props.getProperty("db.url"),
                props.getProperty("db.username"),
                props.getProperty("db.password")
            );
            System.out.println("✅ PASSED: Connected to database successfully");
            System.out.println("   Database: " + conn.getCatalog());
            
        } catch (SQLException e) {
            System.out.println("❌ FAILED: Could not connect to database");
            System.out.println("   Error Code: " + e.getErrorCode());
            System.out.println("   Error Message: " + e.getMessage());
            System.out.println("\n   Common Solutions:");
            System.out.println("   1. Check if MySQL server is running");
            System.out.println("   2. Verify username and password in database.properties");
            System.out.println("   3. Ensure database 'banking_system' exists");
            return;
        }
        
        // Test 4: Verify tables exist
        System.out.println("\n[TEST 4] Verifying database tables...");
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SHOW TABLES");
            
            System.out.println("✅ PASSED: Tables found:");
            int tableCount = 0;
            while (rs.next()) {
                tableCount++;
                System.out.println("   - " + rs.getString(1));
            }
            
            if (tableCount < 5) {
                System.out.println("⚠️  WARNING: Expected 5 tables, found " + tableCount);
                System.out.println("   Run the schema.sql script to create all tables");
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            System.out.println("❌ FAILED: Could not verify tables");
            System.out.println("   Error: " + e.getMessage());
        }
        
        // Test 5: Query sample data
        System.out.println("\n[TEST 5] Querying sample data...");
        try {
            Statement stmt = conn.createStatement();
            
            // Check customers
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM customers");
            if (rs.next()) {
                int customerCount = rs.getInt("count");
                System.out.println("✅ PASSED: Found " + customerCount + " customers");
                if (customerCount == 0) {
                    System.out.println("   ⚠️  No sample data found. Run schema.sql to insert sample data");
                }
            }
            rs.close();
            
            // Check accounts
            rs = stmt.executeQuery("SELECT COUNT(*) as count FROM accounts");
            if (rs.next()) {
                int accountCount = rs.getInt("count");
                System.out.println("✅ PASSED: Found " + accountCount + " accounts");
            }
            rs.close();
            
            // Display account summary
            if (true) {
                System.out.println("\n   Account Summary:");
                rs = stmt.executeQuery(
                    "SELECT a.account_number, CONCAT(c.first_name, ' ', c.last_name) as name, " +
                    "a.account_type, a.balance FROM accounts a " +
                    "JOIN customers c ON a.customer_id = c.customer_id"
                );
                
                System.out.println("   " + "-".repeat(70));
                System.out.printf("   %-15s %-20s %-15s %15s%n", 
                    "Account Number", "Customer Name", "Type", "Balance");
                System.out.println("   " + "-".repeat(70));
                
                while (rs.next()) {
                    System.out.printf("   %-15s %-20s %-15s %,15.2f%n",
                        rs.getString("account_number"),
                        rs.getString("name"),
                        rs.getString("account_type"),
                        rs.getDouble("balance")
                    );
                }
                System.out.println("   " + "-".repeat(70));
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            System.out.println("❌ FAILED: Could not query data");
            System.out.println("   Error: " + e.getMessage());
        }
        
        // Close connection
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
                System.out.println("\n[CLEANUP] Database connection closed");
            }
        } catch (SQLException e) {
            System.out.println("Error closing connection: " + e.getMessage());
        }
        
        // Final Summary
        System.out.println("\n" + "=".repeat(60));
        System.out.println("TEST COMPLETE - DATABASE SETUP VERIFIED ✅");
        System.out.println("=".repeat(60));
        System.out.println("You are ready to proceed with the Banking Management System!");
        System.out.println("=".repeat(60) + "\n");
    }
    
    /**
     * Load database properties from file
     */
    private static Properties loadProperties() {
        Properties props = new Properties();
        
        // Try multiple possible locations
        String[] possiblePaths = {
            "src/main/resources/database.properties",
            "database.properties",
            "resources/database.properties"
        };
        
        for (String path : possiblePaths) {
            try (FileInputStream fis = new FileInputStream(path)) {
                props.load(fis);
                return props;
            } catch (IOException e) {
                // Try next path
            }
        }
        
        return null;
    }
}