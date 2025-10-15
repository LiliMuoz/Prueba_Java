package com.codeup.libronova.service.impl;

import com.codeup.libronova.dao.UserDAO;
import com.codeup.libronova.dao.MemberDAO;
import com.codeup.libronova.model.User;
import com.codeup.libronova.model.Member;
import com.codeup.libronova.service.AuthenticationService;
import com.codeup.libronova.config.DatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Logger;

/**
 * Implementation of AuthenticationService interface
 * Handles user authentication and authorization with transaction support
 */
public class AuthenticationServiceImpl implements AuthenticationService {
    private static final Logger logger = Logger.getLogger(AuthenticationServiceImpl.class.getName());
    private final UserDAO userDAO;
    private final MemberDAO memberDAO;
    private User currentUser;
    private String lastError;
    
    /**
     * Constructor with dependency injection
     */
    public AuthenticationServiceImpl(UserDAO userDAO) {
        this.userDAO = userDAO;
        this.memberDAO = new MemberDAO();
    }
    
    /**
     * Default constructor
     */
    public AuthenticationServiceImpl() {
        this.userDAO = new UserDAO();
        this.memberDAO = new MemberDAO();
    }
    
    @Override
    public User login(String username, String password) {
        try {
            // Validate credentials format
            String validationError = validateCredentials(username, password);
            if (validationError != null) {
                logger.warning("Credential validation failed: " + validationError);
                return null;
            }
            
            // Authenticate user
            User user = userDAO.authenticate(username, password);
            
            if (user != null) {
                currentUser = user;
                logger.info("User logged in successfully: " + username);
                return user;
            } else {
                logger.warning("Login failed for username: " + username);
                return null;
            }
            
        } catch (SQLException e) {
            DatabaseConnection.logError("User Login", e.getMessage());
            return null;
        }
    }
    
    @Override
    public boolean logout() {
        if (currentUser != null) {
            String username = currentUser.getUsername();
            currentUser = null;
            logger.info("User logged out successfully: " + username);
            return true;
        }
        return false;
    }
    
    @Override
    public User getCurrentUser() {
        return currentUser;
    }
    
    @Override
    public boolean isLoggedIn() {
        return currentUser != null;
    }
    
    @Override
    public boolean hasAdminPrivileges() {
        if (currentUser == null) {
            return false;
        }
        return currentUser.hasAdminPrivileges();
    }
    
    @Override
    public boolean createUser(String username, String password, String role) {
        Connection connection = null;
        lastError = null; // Reset error message
        
        try {
            // Validate credentials format
            String validationError = validateCredentials(username, password);
            if (validationError != null) {
                logger.warning("Credential validation failed: " + validationError);
                lastError = validationError;
                return false;
            }
            
            // Validate role
            if (role == null || (!role.equals("ADMIN") && !role.equals("USER") && !role.equals("LIBRARIAN"))) {
                logger.warning("Invalid role: " + role);
                lastError = "Rol inválido";
                return false;
            }
            
            // Check if username already exists
            if (userDAO.usernameExists(username)) {
                logger.warning("Username already exists: " + username);
                lastError = "El nombre de usuario ya está en uso. Por favor, elija otro.";
                return false;
            }
            
            connection = DatabaseConnection.getConnection();
            connection.setAutoCommit(false); 
            
            User newUser = new User(username, password, role);
            int userId = userDAO.insert(newUser);
            
            if (userId > 0) {
                connection.commit();
                logger.info("User created successfully with ID: " + userId);
                lastError = null;
                return true;
            } else {
                connection.rollback();
                logger.warning("Failed to create user");
                lastError = "No se pudo crear el usuario. Intente nuevamente.";
                return false;
            }
            
        } catch (SQLException e) {
            DatabaseConnection.rollbackTransaction(connection);
            DatabaseConnection.logError("Create User", e.getMessage());
            lastError = "Error de base de datos: " + e.getMessage();
            return false;
        } finally {
            DatabaseConnection.closeConnection(connection);
        }
    }
    
    @Override
    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        Connection connection = null;
        
        try {
            // Validate new password
            if (newPassword == null || newPassword.trim().length() < 3) {
                logger.warning("New password is too short");
                return false;
            }
            
            // Get current user
            User user = userDAO.findById(userId);
            if (user == null) {
                logger.warning("User not found");
                return false;
            }
            
            // Verify old password
            if (!user.getPassword().equals(oldPassword)) {
                logger.warning("Old password is incorrect");
                return false;
            }
            
            connection = DatabaseConnection.getConnection();
            connection.setAutoCommit(false); // Start transaction
            
            boolean success = userDAO.updatePassword(userId, newPassword);
            
            if (success) {
                connection.commit();
                logger.info("Password changed successfully for user ID: " + userId);
                return true;
            } else {
                connection.rollback();
                logger.warning("Failed to change password");
                return false;
            }
            
        } catch (SQLException e) {
            DatabaseConnection.rollbackTransaction(connection);
            DatabaseConnection.logError("Change Password", e.getMessage());
            return false;
        } finally {
            DatabaseConnection.closeConnection(connection);
        }
    }
    
    @Override
    public String validateCredentials(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            return "Username is required";
        }
        
        if (username.trim().length() < 3) {
            return "Username must be at least 3 characters long";
        }
        
        if (password == null || password.trim().isEmpty()) {
            return "Password is required";
        }
        
        if (password.trim().length() < 3) {
            return "Password must be at least 3 characters long";
        }
        
        // Check for valid characters (alphanumeric and underscore only)
        if (!username.matches("^[a-zA-Z0-9_]+$")) {
            return "Username can only contain letters, numbers, and underscores";
        }
        
        return null; // Credentials are valid
    }
    
    @Override
    public boolean createUserWithMember(String username, String password, String role,
                                         String memberName, String email, String phone) {
        Connection connection = null;
        lastError = null;
        
        try {
            // Validate credentials
            String validationError = validateCredentials(username, password);
            if (validationError != null) {
                logger.warning("Credential validation failed: " + validationError);
                lastError = validationError;
                return false;
            }
            
            // Validate member information
            if (memberName == null || memberName.trim().isEmpty()) {
                lastError = "El nombre completo es requerido";
                return false;
            }
            
            if (email == null || email.trim().isEmpty()) {
                lastError = "El correo electrónico es requerido";
                return false;
            }
            
            // Basic email validation
            if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                lastError = "El formato del correo electrónico no es válido";
                return false;
            }
            
            // Validate role
            if (role == null || (!role.equals("ADMIN") && !role.equals("USER") && !role.equals("LIBRARIAN"))) {
                logger.warning("Invalid role: " + role);
                lastError = "Rol inválido";
                return false;
            }
            
            // Check if username already exists
            if (userDAO.usernameExists(username)) {
                logger.warning("Username already exists: " + username);
                lastError = "El nombre de usuario ya está en uso. Por favor, elija otro.";
                return false;
            }
            
            connection = DatabaseConnection.getConnection();
            connection.setAutoCommit(false);
            
            // Step 1: Create Member first
            Member newMember = new Member(memberName, email, phone);
            int memberId = memberDAO.insert(newMember);
            
            if (memberId <= 0) {
                connection.rollback();
                lastError = "No se pudo crear el perfil de socio";
                return false;
            }
            
            // Step 2: Create User with member_id link
            User newUser = new User(username, password, role);
            newUser.setMemberId(memberId);
            int userId = userDAO.insert(newUser);
            
            if (userId > 0) {
                connection.commit();
                logger.info("User created successfully with ID: " + userId + " linked to member: " + memberId);
                lastError = null;
                return true;
            } else {
                connection.rollback();
                lastError = "No se pudo crear el usuario. Intente nuevamente.";
                return false;
            }
            
        } catch (SQLException e) {
            DatabaseConnection.rollbackTransaction(connection);
            DatabaseConnection.logError("Create User With Member", e.getMessage());
            lastError = "Error de base de datos: " + e.getMessage();
            return false;
        } finally {
            DatabaseConnection.closeConnection(connection);
        }
    }
    
    @Override
    public String getLastError() {
        return lastError;
    }
}
