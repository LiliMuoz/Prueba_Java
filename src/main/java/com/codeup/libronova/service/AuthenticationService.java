package com.codeup.libronova.service;

import com.codeup.libronova.model.User;

/**
 * Service interface for authentication operations
 * Handles user login and authorization
 */
public interface AuthenticationService {
    
    
    User login(String username, String password);
   
    boolean logout();
 
    User getCurrentUser();
    
    
    boolean isLoggedIn();
    
   
    boolean hasAdminPrivileges();
   
    boolean createUser(String username, String password, String role);
    
    /**
     * Create a new user with complete member information
     */
    boolean createUserWithMember(String username, String password, String role, 
                                  String memberName, String email, String phone);
  
    boolean changePassword(int userId, String oldPassword, String newPassword);
    
    
    String validateCredentials(String username, String password);
    
    /**
     * Get the last error message from authentication operations
     */
    String getLastError();
}
