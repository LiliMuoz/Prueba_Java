package com.codeup.libronova.dao;

import com.codeup.libronova.config.DatabaseConnection;
import com.codeup.libronova.model.Member;
import java.sql.Connection;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Member entity
 * Handles all database operations related to library members
 */
public class MemberDAO extends BaseDAO {
    
    @Override
    protected Connection getConnection() throws SQLException {
        return DatabaseConnection.getConnection();
    }
    
    /**
     * Insert a new member into database
     */
    public int insert(Member member) throws SQLException {
        String sql = "INSERT INTO member (name, email, phone, active) VALUES (?, ?, ?, ?)";
        
        try {
            int generatedId = executeUpdateWithKeys(sql, 
                member.getName(), 
                member.getEmail(), 
                member.getPhone(), 
                member.isActive()
            );
            
            DatabaseConnection.logOperation("Insert Member", generatedId > 0);
            return generatedId;
            
        } catch (SQLException e) {
            DatabaseConnection.logError("Insert Member", e.getMessage());
            throw e;
        }
    }
    

    public Member findById(int id) throws SQLException {
        String sql = "SELECT * FROM member WHERE id = ?";
        
        try (ResultSet resultSet = executeQuery(sql, id)) {
            if (resultSet.next()) {
                return mapResultSetToMember(resultSet);
            }
            return null;
        } catch (SQLException e) {
            DatabaseConnection.logError("Find Member by ID", e.getMessage());
            throw e;
        }
    }
    
   
    public Member findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM member WHERE email = ?";
        
        try (ResultSet resultSet = executeQuery(sql, email)) {
            if (resultSet.next()) {
                return mapResultSetToMember(resultSet);
            }
            return null;
        } catch (SQLException e) {
            DatabaseConnection.logError("Find Member by Email", e.getMessage());
            throw e;
        }
    }
 
    public List<Member> findAll() throws SQLException {
        String sql = "SELECT * FROM member ORDER BY name";
        List<Member> members = new ArrayList<>();
        
        try (ResultSet resultSet = executeQuery(sql)) {
            while (resultSet.next()) {
                members.add(mapResultSetToMember(resultSet));
            }
            return members;
        } catch (SQLException e) {
            DatabaseConnection.logError("Find All Members", e.getMessage());
            throw e;
        }
    }
    
 
    public List<Member> findActiveMembers() throws SQLException {
        String sql = "SELECT * FROM member WHERE active = TRUE ORDER BY name";
        List<Member> members = new ArrayList<>();
        
        try (ResultSet resultSet = executeQuery(sql)) {
            while (resultSet.next()) {
                members.add(mapResultSetToMember(resultSet));
            }
            return members;
        } catch (SQLException e) {
            DatabaseConnection.logError("Find Active Members", e.getMessage());
            throw e;
        }
    }
    
 
    public List<Member> findByName(String name) throws SQLException {
        String sql = "SELECT * FROM member WHERE name LIKE ? ORDER BY name";
        List<Member> members = new ArrayList<>();
        
        try (ResultSet resultSet = executeQuery(sql, "%" + name + "%")) {
            while (resultSet.next()) {
                members.add(mapResultSetToMember(resultSet));
            }
            return members;
        } catch (SQLException e) {
            DatabaseConnection.logError("Find Members by Name", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Find members by phone (partial match)
     */
    public List<Member> findByPhone(String phone) throws SQLException {
        String sql = "SELECT * FROM member WHERE phone LIKE ? ORDER BY name";
        List<Member> members = new ArrayList<>();
        
        try (ResultSet resultSet = executeQuery(sql, "%" + phone + "%")) {
            while (resultSet.next()) {
                members.add(mapResultSetToMember(resultSet));
            }
            return members;
        } catch (SQLException e) {
            DatabaseConnection.logError("Find Members by Phone", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Search members by keyword (searches in name, email, and phone)
     */
    public List<Member> searchMembers(String keyword) throws SQLException {
        String sql = "SELECT * FROM member WHERE name LIKE ? OR email LIKE ? OR phone LIKE ? ORDER BY name";
        List<Member> members = new ArrayList<>();
        String searchPattern = "%" + keyword + "%";
        
        try (ResultSet resultSet = executeQuery(sql, searchPattern, searchPattern, searchPattern)) {
            while (resultSet.next()) {
                members.add(mapResultSetToMember(resultSet));
            }
            return members;
        } catch (SQLException e) {
            DatabaseConnection.logError("Search Members", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Find members by name and email
     */
    public List<Member> findByNameAndEmail(String name, String email) throws SQLException {
        String sql = "SELECT * FROM member WHERE name LIKE ? AND email LIKE ? ORDER BY name";
        List<Member> members = new ArrayList<>();
        
        try (ResultSet resultSet = executeQuery(sql, "%" + name + "%", "%" + email + "%")) {
            while (resultSet.next()) {
                members.add(mapResultSetToMember(resultSet));
            }
            return members;
        } catch (SQLException e) {
            DatabaseConnection.logError("Find Members by Name and Email", e.getMessage());
            throw e;
        }
    }
    
 
    public boolean update(Member member) throws SQLException {
        String sql = "UPDATE member SET name = ?, email = ?, phone = ?, active = ? WHERE id = ?";
        
        try {
            int affectedRows = executeUpdate(sql, 
                member.getName(), 
                member.getEmail(), 
                member.getPhone(), 
                member.isActive(), 
                member.getId()
            );
            
            boolean success = affectedRows > 0;
            DatabaseConnection.logOperation("Update Member", success);
            return success;
            
        } catch (SQLException e) {
            DatabaseConnection.logError("Update Member", e.getMessage());
            throw e;
        }
    }
    
   
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM member WHERE id = ?";
        
        try {
            int affectedRows = executeUpdate(sql, id);
            boolean success = affectedRows > 0;
            DatabaseConnection.logOperation("Delete Member", success);
            return success;
            
        } catch (SQLException e) {
            DatabaseConnection.logError("Delete Member", e.getMessage());
            throw e;
        }
    }
    

    public boolean activateMember(int id) throws SQLException {
        String sql = "UPDATE member SET active = TRUE WHERE id = ?";
        
        try {
            int affectedRows = executeUpdate(sql, id);
            boolean success = affectedRows > 0;
            DatabaseConnection.logOperation("Activate Member", success);
            return success;
            
        } catch (SQLException e) {
            DatabaseConnection.logError("Activate Member", e.getMessage());
            throw e;
        }
    }
    
  
    public boolean deactivateMember(int id) throws SQLException {
        String sql = "UPDATE member SET active = FALSE WHERE id = ?";
        
        try {
            int affectedRows = executeUpdate(sql, id);
            boolean success = affectedRows > 0;
            DatabaseConnection.logOperation("Deactivate Member", success);
            return success;
            
        } catch (SQLException e) {
            DatabaseConnection.logError("Deactivate Member", e.getMessage());
            throw e;
        }
    }

    public boolean emailExists(String email, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM member WHERE email = ? AND id != ?";
        
        try (ResultSet resultSet = executeQuery(sql, email, excludeId)) {
            if (resultSet.next()) {
                return resultSet.getInt(1) > 0;
            }
            return false;
        } catch (SQLException e) {
            DatabaseConnection.logError("Check Email Exists", e.getMessage());
            throw e;
        }
    }
    

    public int getActiveLoanCount(int memberId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM loan WHERE member_id = ? AND returned = FALSE";
        
        try (ResultSet resultSet = executeQuery(sql, memberId)) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            DatabaseConnection.logError("Get Active Loan Count", e.getMessage());
            throw e;
        }
    }
    

    private Member mapResultSetToMember(ResultSet resultSet) throws SQLException {
        Member member = new Member();
        member.setId(resultSet.getInt("id"));
        member.setName(resultSet.getString("name"));
        member.setEmail(resultSet.getString("email"));
        member.setPhone(resultSet.getString("phone"));
        member.setActive(resultSet.getBoolean("active"));
        
        
        if (resultSet.getTimestamp("created_date") != null) {
            member.setCreatedDate(resultSet.getTimestamp("created_date").toLocalDateTime());
        }
        if (resultSet.getTimestamp("updated_date") != null) {
            member.setUpdatedDate(resultSet.getTimestamp("updated_date").toLocalDateTime());
        }
        
        return member;
    }
}
