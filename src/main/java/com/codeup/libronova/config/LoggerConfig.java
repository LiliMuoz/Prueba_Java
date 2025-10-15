package com.codeup.libronova.config;

import java.io.IOException;
import java.util.logging.*;

/**
 * Configuration class for application logging
 */
public class LoggerConfig {
    
    private static final String LOG_FILE = "app.log";
    private static boolean configured = false;
    
    /**
     * Configure logging system
     */
    public static void configureLogging() {
        if (configured) {
            return;
        }
        
        try {
            Logger rootLogger = Logger.getLogger("");
            

            Handler[] handlers = rootLogger.getHandlers();
            for (Handler handler : handlers) {
                if (handler instanceof ConsoleHandler) {
                    rootLogger.removeHandler(handler);
                }
            }
            
      
            FileHandler fileHandler = new FileHandler(LOG_FILE, true);
            fileHandler.setLevel(Level.ALL);
            

            SimpleFormatter formatter = new SimpleFormatter() {
                private static final String format = "[%1$tF %1$tT] [%2$s] %3$s - %4$s %n";
                
                @Override
                public synchronized String format(LogRecord lr) {
                    return String.format(format,
                            new java.util.Date(lr.getMillis()),
                            lr.getLevel().getName(),
                            lr.getLoggerName(),
                            lr.getMessage()
                    );
                }
            };
            
            fileHandler.setFormatter(formatter);
            

            rootLogger.addHandler(fileHandler);
            rootLogger.setLevel(Level.INFO);
            

            ConsoleHandler consoleHandler = new ConsoleHandler();
            consoleHandler.setLevel(Level.WARNING);
            consoleHandler.setFormatter(formatter);
            rootLogger.addHandler(consoleHandler);
            
            configured = true;
            
            Logger logger = Logger.getLogger(LoggerConfig.class.getName());
            logger.info("Logging system configured successfully. Logs will be written to " + LOG_FILE);
            
        } catch (IOException e) {
            System.err.println("Error configuring logging system: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Get logger for a specific class
     */
    public static Logger getLogger(Class<?> clazz) {
        configureLogging();
        return Logger.getLogger(clazz.getName());
    }
}

