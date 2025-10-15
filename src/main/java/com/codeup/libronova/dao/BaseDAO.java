package com.codeup.libronova.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Logger;

/**
 * Base DAO class providing common database operations
 * All DAO classes should extend this class
 */
public abstract class BaseDAO {
    protected static final Logger logger = Logger.getLogger(BaseDAO.class.getName());
    
    protected ResultSet executeQuery(String sql, Object... params) throws SQLException {
        Connection connection = null;
        PreparedStatement statement = null;
        
        try {
            connection = getConnection();
            statement = connection.prepareStatement(sql);

            for (int i = 0; i < params.length; i++) {
                statement.setObject(i + 1, params[i]);
            }
            
            logger.info("Executing query: " + sql);
            return statement.executeQuery();
            
        } catch (SQLException e) {
            logger.severe("Query execution failed: " + e.getMessage());
            closeResources(null, statement, connection);
            throw e;
        }
    }

    protected int executeUpdate(String sql, Object... params) throws SQLException {
        Connection connection = null;
        PreparedStatement statement = null;
        
        try {
            connection = getConnection();
            statement = connection.prepareStatement(sql);
       
            for (int i = 0; i < params.length; i++) {
                statement.setObject(i + 1, params[i]);
            }
            
            logger.info("Executing update: " + sql);
            int result = statement.executeUpdate();
            logger.info("Update affected " + result + " rows");
            
            return result;
            
        } catch (SQLException e) {
            logger.severe("Update execution failed: " + e.getMessage());
            throw e;
        } finally {
            closeResources(null, statement, connection);
        }
    }
    

    protected int executeUpdateWithKeys(String sql, Object... params) throws SQLException {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet generatedKeys = null;
        
        try {
            connection = getConnection();
            statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            
           
            for (int i = 0; i < params.length; i++) {
                statement.setObject(i + 1, params[i]);
            }
            
            logger.info("Executing update with keys: " + sql);
            int affectedRows = statement.executeUpdate();
            
            if (affectedRows > 0) {
                generatedKeys = statement.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    logger.info("Generated ID: " + generatedId);
                    return generatedId;
                }
            }
            
            return -1;
            
        } catch (SQLException e) {
            logger.severe("Update with keys execution failed: " + e.getMessage());
            throw e;
        } finally {
            closeResources(generatedKeys, statement, connection);
        }
    }
    

    protected void closeResources(ResultSet resultSet, PreparedStatement statement, Connection connection) {
        try {
            if (resultSet != null) {
                resultSet.close();
            }
        } catch (SQLException e) {
            logger.warning("Error closing ResultSet: " + e.getMessage());
        }
        
        try {
            if (statement != null) {
                statement.close();
            }
        } catch (SQLException e) {
            logger.warning("Error closing PreparedStatement: " + e.getMessage());
        }
        
        try {
            if (connection != null) {
                connection.close();
            }
        } catch (SQLException e) {
            logger.warning("Error closing Connection: " + e.getMessage());
        }
    }
    
    /**
     * Get database connection
     */
    protected abstract Connection getConnection() throws SQLException;
  
    protected boolean existsById(String tableName, String idField, Object id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + tableName + " WHERE " + idField + " = ?";
        
        try (ResultSet resultSet = executeQuery(sql, id)) {
            if (resultSet.next()) {
                return resultSet.getInt(1) > 0;
            }
            return false;
        }
    }
    
  
    protected int countRecords(String tableName) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + tableName;
        
        try (ResultSet resultSet = executeQuery(sql)) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
            return 0;
        }
    }
}
