package com.codeup.libronova.util;

import java.util.regex.Pattern;

/**
 * Utility class for common validation operations
 * Provides reusable validation methods across the application
 */
public final class ValidationUtils {
    
    private static final Pattern EMAIL_PATTERN = Pattern.compile(Constants.EMAIL_REGEX);
    
    private ValidationUtils() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static boolean isNullOrEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }
   
    public static boolean isNotEmpty(String value) {
        return !isNullOrEmpty(value);
    }
    
    
    public static boolean isValidEmail(String email) {
        if (isNullOrEmpty(email)) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }
    
    public static boolean isValidLength(String value, int maxLength) {
        if (value == null) {
            return true;
        }
        return value.length() <= maxLength;
    }
    

    public static boolean isPositive(int value) {
        return value > 0;
    }
    

    public static boolean isNonNegative(int value) {
        return value >= 0;
    }
    
  
    public static String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }
}

