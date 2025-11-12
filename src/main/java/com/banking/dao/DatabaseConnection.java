package main.java.com.banking.dao;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/**
 * Database Connection Manager with Connection Pooling
 * Demonstrates: Singleton Pattern, Thread-Safe Connection Pooling
 */
public class DatabaseConnection {
    
    private static DatabaseConnection instance;
    private BlockingQueue<Connection> connectionPool;
    private String url;
    private String username;
    private String password;
    private int poolSize = 10;
    
    // Private constructor for Singleton
    private DatabaseConnection() {
        loadProperties();
        initializeConnectionPool();
    }
    
    /**
     * Get singleton instance (Thread-safe with double-checked locking)
     */
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }
    
    /**
     * Load database properties from configuration file
     */
    private void loadProperties() {
        Properties props = new Properties();
        String[] possiblePaths = {
            "src/main/resources/database.properties",
            "database.properties",
            "resources/database.properties"
        };
        
        for (String path : possiblePaths) {
            try (FileInputStream fis = new FileInputStream(path)) {
                props.load(fis);
                this.url = props.getProperty("db.url");
                this.username = props.getProperty("db.username");
                this.password = props.getProperty("db.password");
                
                // Load pool size if specified
                String poolSizeStr = props.getProperty("db.pool.initialSize");
                if (poolSizeStr != null) {
                    this.poolSize = Integer.parseInt(poolSizeStr);
                }
                
                // Load JDBC driver
                Class.forName(props.getProperty("db.driver"));
                
                System.out.println("✅ Database configuration loaded from: " + path);
                return;
            } catch (IOException | ClassNotFoundException e) {
                // Try next path
            }
        }
        
        throw new RuntimeException("❌ Could not load database.properties file");
    }
    
    /**
     * Initialize connection pool with specified size
     */
    private void initializeConnectionPool() {
        connectionPool = new ArrayBlockingQueue<>(poolSize);
        
        try {
            for (int i = 0; i < poolSize; i++) {
                Connection conn = createNewConnection();
                connectionPool.offer(conn);
            }
            System.out.println("✅ Connection pool initialized with " + poolSize + " connections");
        } catch (SQLException e) {
            throw new RuntimeException("❌ Failed to initialize connection pool: " + e.getMessage());
        }
    }
    
    /**
     * Create a new database connection
     */
    private Connection createNewConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }
    
    /**
     * Get a connection from the pool (blocking if pool is empty)
     * This is thread-safe
     */
    public Connection getConnection() throws SQLException {
        try {
            Connection conn = connectionPool.take(); // Blocks if no connection available
            
            // Check if connection is still valid
            if (conn.isClosed() || !conn.isValid(2)) {
                conn = createNewConnection();
            }
            
            return conn;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SQLException("Failed to get connection from pool: " + e.getMessage());
        }
    }
    
    /**
     * Return connection to the pool
     * IMPORTANT: Always call this in a finally block
     */
    public void releaseConnection(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    connectionPool.offer(conn);
                }
            } catch (SQLException e) {
                System.err.println("Error releasing connection: " + e.getMessage());
            }
        }
    }
    
    /**
     * Get a direct connection (not from pool) - use sparingly
     */
    public Connection getDirectConnection() throws SQLException {
        return createNewConnection();
    }
    
    /**
     * Close all connections in the pool
     */
    public void closeAllConnections() {
        System.out.println("Closing all database connections...");
        
        for (Connection conn : connectionPool) {
            try {
                if (conn != null && !conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
        
        connectionPool.clear();
        System.out.println("✅ All connections closed");
    }
    
    /**
     * Get current pool statistics
     */
    public String getPoolStats() {
        return String.format("Connection Pool Stats - Available: %d/%d", 
            connectionPool.size(), poolSize);
    }
    
    /**
     * Test database connection
     */
    public boolean testConnection() {
        Connection conn = null;
        try {
            conn = getConnection();
            return conn != null && !conn.isClosed() && conn.isValid(2);
        } catch (SQLException e) {
            System.err.println("Connection test failed: " + e.getMessage());
            return false;
        } finally {
            if (conn != null) {
                releaseConnection(conn);
            }
        }
    }
}