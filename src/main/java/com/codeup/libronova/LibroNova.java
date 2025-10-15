package com.codeup.libronova;

import com.codeup.libronova.ui.LibraryUI;
import com.codeup.libronova.config.DatabaseConnection;
import com.codeup.libronova.config.LoggerConfig;
import javax.swing.JOptionPane;
import java.util.logging.Logger;

/**
 * Main class for LibroNova Library Management System
 * Entry point of the application
 */
public class LibroNova {

    /**
     * Main method - entry point of the application
     */
    public static void main(String[] args) {
        // Configure logging system
        LoggerConfig.configureLogging();
        Logger logger = LoggerConfig.getLogger(LibroNova.class);
        
        try {
            logger.info("Starting LibroNova Library Management System");
            
            // Test database connection
            if (!DatabaseConnection.testConnection()) {
                logger.severe("Database connection failed");

                JOptionPane.showMessageDialog(null, 
                    "Error: No se puede conectar a la base de datos.\n" +
                    "Por favor verifique que MySQL esté ejecutándose y que la base de datos esté configurada correctamente.",
                    "Error de Conexión", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            logger.info("Database connection successful");
            
            // Start the application UI
            LibraryUI libraryUI = new LibraryUI();
            libraryUI.start();
            
            logger.info("Application closed normally");
            
        } catch (Exception e) {
            logger.severe("Unexpected error starting application: " + e.getMessage());
            JOptionPane.showMessageDialog(null, 
                "Error inesperado al iniciar la aplicación: " + e.getMessage(),
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            System.err.println("Error starting application: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
