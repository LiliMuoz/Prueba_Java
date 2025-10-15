package com.codeup.libronova.util;

/**
 * Application-wide constants
 * Centralizes all magic strings and numbers
 */
public final class Constants {
    
    // Application Info
    public static final String APP_NAME = "LibroNova";
    public static final String APP_VERSION = "1.0.0";
    public static final String APP_TITLE = "LibroNova - Sistema de Gestión de Biblioteca";
    
    // File Extensions
    public static final String CSV_EXTENSION = ".csv";
    public static final String LOG_EXTENSION = ".log";
    
    // Default File Names
    public static final String BOOKS_EXPORT_FILE = "libros_export.csv";
    public static final String OVERDUE_LOANS_EXPORT_FILE = "prestamos_vencidos.csv";
    public static final String LOG_FILE = "app.log";
    
    // Date Formats
    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    public static final String LOG_DATE_FORMAT = "[%1$tF %1$tT]";
    
    // Default Values
    public static final int DEFAULT_LOAN_DAYS = 30;
    public static final int MAX_ACTIVE_LOANS_PER_MEMBER = 5;
    
    // Field Length Limits
    public static final int MAX_TITLE_LENGTH = 100;
    public static final int MAX_AUTHOR_LENGTH = 100;
    public static final int MAX_ISBN_LENGTH = 30;
    public static final int MAX_NAME_LENGTH = 100;
    public static final int MAX_EMAIL_LENGTH = 100;
    public static final int MAX_PHONE_LENGTH = 20;
    public static final int MAX_USERNAME_LENGTH = 50;
    public static final int MAX_PASSWORD_LENGTH = 100;
    
    // Validation Patterns
    public static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    
    // UI Messages
    public static final String MSG_SUCCESS = "Éxito";
    public static final String MSG_ERROR = "Error";
    public static final String MSG_WARNING = "Advertencia";
    public static final String MSG_CONFIRM = "Confirmar";
    public static final String MSG_INFO = "Información";
    
    // Log Messages
    public static final String LOG_APP_START = "Starting LibroNova Library Management System";
    public static final String LOG_APP_STOP = "Application closed normally";
    public static final String LOG_DB_CONNECTED = "Database connection successful";
    public static final String LOG_DB_FAILED = "Database connection failed";
    
    // Private constructor to prevent instantiation
    private Constants() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}

