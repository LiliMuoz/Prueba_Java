package com.codeup.libronova.dao;

import com.codeup.libronova.config.DatabaseConnection;
import com.codeup.libronova.model.User;
import java.sql.Connection;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for User entity
 * Handles all database operations related to system users
 */
public class UserDAO extends BaseDAO {
    
    @Override
    protected Connection getConnection() throws SQLException {
        return DatabaseConnection.getConnection();
    }
    

    public int insert(User user) throws SQLException {
        String sql = "INSERT INTO user (username, password, role, member_id) VALUES (?, ?, ?, ?)";
        
        try {
            int generatedId = executeUpdateWithKeys(sql, 
                user.getUsername(), 
                user.getPassword(), 
                user.getRole(),
                user.getMemberId()
            );
            
            DatabaseConnection.logOperation("Insert User", generatedId > 0);
            return generatedId;
            
        } catch (SQLException e) {
            DatabaseConnection.logError("Insert User", e.getMessage());
            throw e;
        }
    }
    
  
    public User findById(int id) throws SQLException {
        String sql = "SELECT * FROM user WHERE id = ?";
        
        try (ResultSet resultSet = executeQuery(sql, id)) {
            if (resultSet.next()) {
                return mapResultSetToUser(resultSet);
            }
            return null;
        } catch (SQLException e) {
            DatabaseConnection.logError("Find User by ID", e.getMessage());
            throw e;
        }
    }
    

    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM user WHERE username = ?";
        
        try (ResultSet resultSet = executeQuery(sql, username)) {
            if (resultSet.next()) {
                return mapResultSetToUser(resultSet);
            }
            return null;
        } catch (SQLException e) {
            DatabaseConnection.logError("Find User by Username", e.getMessage());
            throw e;
        }
    }
    

    public User authenticate(String username, String password) throws SQLException {
        String sql = "SELECT * FROM user WHERE username = ? AND password = ?";
        
        try (ResultSet resultSet = executeQuery(sql, username, password)) {
            if (resultSet.next()) {
                return mapResultSetToUser(resultSet);
            }
            return null;
        } catch (SQLException e) {
            DatabaseConnection.logError("Authenticate User", e.getMessage());
            throw e;
        }
    }
    

    public List<User> findAll() throws SQLException {
        String sql = "SELECT * FROM user ORDER BY username";
        List<User> users = new ArrayList<>();
        
        try (ResultSet resultSet = executeQuery(sql)) {
            while (resultSet.next()) {
                users.add(mapResultSetToUser(resultSet));
            }
            return users;
        } catch (SQLException e) {
            DatabaseConnection.logError("Find All Users", e.getMessage());
            throw e;
        }
    }
    

    public List<User> findByRole(String role) throws SQLException {
        String sql = "SELECT * FROM user WHERE role = ? ORDER BY username";
        List<User> users = new ArrayList<>();
        
        try (ResultSet resultSet = executeQuery(sql, role)) {
            while (resultSet.next()) {
                users.add(mapResultSetToUser(resultSet));
            }
            return users;
        } catch (SQLException e) {
            DatabaseConnection.logError("Find Users by Role", e.getMessage());
            throw e;
        }
    }
    

    public boolean update(User user) throws SQLException {
        String sql = "UPDATE user SET username = ?, password = ?, role = ? WHERE id = ?";
        
        try {
            int affectedRows = executeUpdate(sql, 
                user.getUsername(), 
                user.getPassword(), 
                user.getRole(), 
                user.getId()
            );
            
            boolean success = affectedRows > 0;
            DatabaseConnection.logOperation("Update User", success);
            return success;
            
        } catch (SQLException e) {
            DatabaseConnection.logError("Update User", e.getMessage());
            throw e;
        }
    }
    

    public boolean updatePassword(int userId, String newPassword) throws SQLException {
        String sql = "UPDATE user SET password = ? WHERE id = ?";
        
        try {
            int affectedRows = executeUpdate(sql, newPassword, userId);
            boolean success = affectedRows > 0;
            DatabaseConnection.logOperation("Update User Password", success);
            return success;
            
        } catch (SQLException e) {
            DatabaseConnection.logError("Update User Password", e.getMessage());
            throw e;
        }
    }
    

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM user WHERE id = ?";
        
        try {
            int affectedRows = executeUpdate(sql, id);
            boolean success = affectedRows > 0;
            DatabaseConnection.logOperation("Delete User", success);
            return success;
            
        } catch (SQLException e) {
            DatabaseConnection.logError("Delete User", e.getMessage());
            throw e;
        }
    }
    

    public boolean usernameExists(String username, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM user WHERE username = ? AND id != ?";
        
        try (ResultSet resultSet = executeQuery(sql, username, excludeId)) {
            if (resultSet.next()) {
                return resultSet.getInt(1) > 0;
            }
            return false;
        } catch (SQLException e) {
            DatabaseConnection.logError("Check Username Exists", e.getMessage());
            throw e;
        }
    }
    

    public boolean usernameExists(String username) throws SQLException {
        String sql = "SELECT COUNT(*) FROM user WHERE username = ?";
        
        try (ResultSet resultSet = executeQuery(sql, username)) {
            if (resultSet.next()) {
                return resultSet.getInt(1) > 0;
            }
            return false;
        } catch (SQLException e) {
            DatabaseConnection.logError("Check Username Exists", e.getMessage());
            throw e;
        }
    }
    

    public int getUserCountByRole(String role) throws SQLException {
        String sql = "SELECT COUNT(*) FROM user WHERE role = ?";
        
        try (ResultSet resultSet = executeQuery(sql, role)) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            DatabaseConnection.logError("Get User Count by Role", e.getMessage());
            throw e;
        }
    }
    

    private User mapResultSetToUser(ResultSet resultSet) throws SQLException {
        User user = new User();
        user.setId(resultSet.getInt("id"));
        user.setUsername(resultSet.getString("username"));
        user.setPassword(resultSet.getString("password"));
        user.setRole(resultSet.getString("role"));
        
        // Handle member_id (could be NULL)
        int memberId = resultSet.getInt("member_id");
        if (!resultSet.wasNull()) {
            user.setMemberId(memberId);
        }
     
        if (resultSet.getTimestamp("created_date") != null) {
            user.setCreatedDate(resultSet.getTimestamp("created_date").toLocalDateTime());
        }
        if (resultSet.getTimestamp("updated_date") != null) {
            user.setUpdatedDate(resultSet.getTimestamp("updated_date").toLocalDateTime());
        }
        
        return user;
    }
}
