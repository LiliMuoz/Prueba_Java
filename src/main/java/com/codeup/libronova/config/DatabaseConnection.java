package com.codeup.libronova.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * Database connection manager using JDBC
 * Handles connection creation, configuration loading, and logging
 */
public class DatabaseConnection {
    private static final Logger logger = Logger.getLogger(DatabaseConnection.class.getName());
    private static final String CONFIG_FILE = "config.properties";
    
    private static String dbUrl;
    private static String dbUser;
    private static String dbPassword;
    private static String dbDriver;
    
    // Static block to initialize configuration
    static {
        loadConfiguration();
        setupLogger();
    }
    
    /**
     * Load database configuration from properties file
     */
    private static void loadConfiguration() {
        Properties props = new Properties();
        
        try (InputStream input = DatabaseConnection.class.getClassLoader()
                .getResourceAsStream(CONFIG_FILE)) {
            
            if (input == null) {
                logger.severe("Configuration file not found: " + CONFIG_FILE);
                setDefaultConfiguration();
                return;
            }
            
            props.load(input);
            
            // Load database configuration
            dbUrl = props.getProperty("db.url", "jdbc:mysql://localhost:3306/libronova_db");
            dbUser = props.getProperty("db.user", "lili");
            dbPassword = props.getProperty("db.password", "lili123");
            dbDriver = props.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");
            
            logger.info("Database configuration loaded successfully");
            
        } catch (IOException e) {
            logger.severe("Error loading configuration file: " + e.getMessage());
            setDefaultConfiguration();
        }
    }
    
    /**
     * Set default configuration values
     */
    private static void setDefaultConfiguration() {
        dbUrl = "jdbc:mysql://localhost:3306/libronova_db";
        dbUser = "lili";
        dbPassword = "lili123";
        dbDriver = "com.mysql.cj.jdbc.Driver";
        logger.info("Using default database configuration");
    }
    
    /**
     * Setup file logging for database operations
     */
    private static void setupLogger() {
        try {
            FileHandler fileHandler = new FileHandler("app.log", true);
            SimpleFormatter formatter = new SimpleFormatter();
            fileHandler.setFormatter(formatter);
            logger.addHandler(fileHandler);
            logger.setUseParentHandlers(false); // Disable console output
        } catch (IOException e) {
            logger.severe("Could not setup file logging: " + e.getMessage());
        }
    }
    
    /**
     * Get a new database connection
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Load MySQL driver
            Class.forName(dbDriver);
            
            // Create connection with auto-commit enabled by default
            Connection connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            
            logger.info("Database connection established successfully");
            return connection;
            
        } catch (ClassNotFoundException e) {
            logger.severe("MySQL driver not found: " + e.getMessage());
            throw new SQLException("Database driver not found", e);
        } catch (SQLException e) {
            logger.severe("Failed to establish database connection: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Test database connection
     */
    public static boolean testConnection() {
        try (Connection connection = getConnection()) {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            logger.severe("Database connection test failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Close database connection safely
     */
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    logger.info("Database connection closed successfully");
                }
            } catch (SQLException e) {
                logger.severe("Error closing database connection: " + e.getMessage());
            }
        }
    }
    
    /**
     * Rollback transaction safely
     */
    public static void rollbackTransaction(Connection connection) {
        if (connection != null) {
            try {
                connection.rollback();
                logger.info("Transaction rolled back successfully");
            } catch (SQLException e) {
                logger.severe("Error rolling back transaction: " + e.getMessage());
            }
        }
    }
    
    /**
     * Get database URL for logging purposes
     */
    public static String getDatabaseUrl() {
        return dbUrl;
    }
    
    /**
     * Get database user for logging purposes
     */
    public static String getDatabaseUser() {
        return dbUser;
    }
    
    /**
     * Log database operation
     */
    public static void logOperation(String operation, boolean success) {
        String message = String.format("Operation: %s - %s", operation, 
                success ? "SUCCESS" : "FAILED");
        
        if (success) {
            logger.info(message);
        } else {
            logger.warning(message);
        }
    }
    
    /**
     * Log database error with details
     */
    public static void logError(String operation, String error) {
        logger.severe(String.format("Operation: %s - ERROR: %s", operation, error));
    }
}
