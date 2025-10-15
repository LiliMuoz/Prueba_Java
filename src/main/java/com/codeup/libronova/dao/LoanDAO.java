package com.codeup.libronova.dao;

import com.codeup.libronova.config.DatabaseConnection;
import com.codeup.libronova.model.Loan;
import java.sql.Connection;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Loan entity
 * Handles all database operations related to book loans
 */
public class LoanDAO extends BaseDAO {
    
    @Override
    protected Connection getConnection() throws SQLException {
        return DatabaseConnection.getConnection();
    }
    
    /**
     * Insert a new loan into database
     */
    public int insert(Loan loan) throws SQLException {
        String sql = "INSERT INTO loan (book_id, member_id, loan_date, due_date, returned, fine_amount) VALUES (?, ?, ?, ?, ?, ?)";
        
        try {
            int generatedId = executeUpdateWithKeys(sql, 
                loan.getBookId(), 
                loan.getMemberId(), 
                loan.getLoanDate(), 
                loan.getDueDate(), 
                loan.isReturned(), 
                loan.getFineAmount()
            );
            
            DatabaseConnection.logOperation("Insert Loan", generatedId > 0);
            return generatedId;
            
        } catch (SQLException e) {
            DatabaseConnection.logError("Insert Loan", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Find loan by ID
     */
    public Loan findById(int id) throws SQLException {
        String sql = "SELECT * FROM loan WHERE id = ?";
        
        try (ResultSet resultSet = executeQuery(sql, id)) {
            if (resultSet.next()) {
                return mapResultSetToLoan(resultSet);
            }
            return null;
        } catch (SQLException e) {
            DatabaseConnection.logError("Find Loan by ID", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Find all active loans (not returned)
     */
    public List<Loan> findActiveLoans() throws SQLException {
        String sql = "SELECT * FROM loan WHERE returned = FALSE ORDER BY due_date";
        List<Loan> loans = new ArrayList<>();
        
        try (ResultSet resultSet = executeQuery(sql)) {
            while (resultSet.next()) {
                loans.add(mapResultSetToLoan(resultSet));
            }
            return loans;
        } catch (SQLException e) {
            DatabaseConnection.logError("Find Active Loans", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Find active loans by member ID
     */
    public List<Loan> findActiveLoansByMember(int memberId) throws SQLException {
        String sql = "SELECT * FROM loan WHERE member_id = ? AND returned = FALSE ORDER BY due_date";
        List<Loan> loans = new ArrayList<>();
        
        try (ResultSet resultSet = executeQuery(sql, memberId)) {
            while (resultSet.next()) {
                loans.add(mapResultSetToLoan(resultSet));
            }
            return loans;
        } catch (SQLException e) {
            DatabaseConnection.logError("Find Active Loans by Member", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Find all loans by member ID
     */
    public List<Loan> findAllLoansByMember(int memberId) throws SQLException {
        String sql = "SELECT * FROM loan WHERE member_id = ? ORDER BY loan_date DESC";
        List<Loan> loans = new ArrayList<>();
        
        try (ResultSet resultSet = executeQuery(sql, memberId)) {
            while (resultSet.next()) {
                loans.add(mapResultSetToLoan(resultSet));
            }
            return loans;
        } catch (SQLException e) {
            DatabaseConnection.logError("Find All Loans by Member", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Find active loans by book ID
     */
    public List<Loan> findActiveLoansByBook(int bookId) throws SQLException {
        String sql = "SELECT * FROM loan WHERE book_id = ? AND returned = FALSE ORDER BY loan_date";
        List<Loan> loans = new ArrayList<>();
        
        try (ResultSet resultSet = executeQuery(sql, bookId)) {
            while (resultSet.next()) {
                loans.add(mapResultSetToLoan(resultSet));
            }
            return loans;
        } catch (SQLException e) {
            DatabaseConnection.logError("Find Active Loans by Book", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Get all loans from database
     */
    public List<Loan> findAll() throws SQLException {
        String sql = "SELECT * FROM loan ORDER BY loan_date DESC";
        List<Loan> loans = new ArrayList<>();
        
        try (ResultSet resultSet = executeQuery(sql)) {
            while (resultSet.next()) {
                loans.add(mapResultSetToLoan(resultSet));
            }
            return loans;
        } catch (SQLException e) {
            DatabaseConnection.logError("Find All Loans", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Find overdue loans
     */
    public List<Loan> findOverdueLoans() throws SQLException {
        String sql = "SELECT * FROM loan WHERE returned = FALSE AND due_date < CURDATE() ORDER BY due_date";
        List<Loan> loans = new ArrayList<>();
        
        try (ResultSet resultSet = executeQuery(sql)) {
            while (resultSet.next()) {
                loans.add(mapResultSetToLoan(resultSet));
            }
            return loans;
        } catch (SQLException e) {
            DatabaseConnection.logError("Find Overdue Loans", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Find loans due soon (within specified days)
     */
    public List<Loan> findLoansDueSoon(int days) throws SQLException {
        String sql = "SELECT * FROM loan WHERE returned = FALSE AND due_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL ? DAY) ORDER BY due_date";
        List<Loan> loans = new ArrayList<>();
        
        try (ResultSet resultSet = executeQuery(sql, days)) {
            while (resultSet.next()) {
                loans.add(mapResultSetToLoan(resultSet));
            }
            return loans;
        } catch (SQLException e) {
            DatabaseConnection.logError("Find Loans Due Soon", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Update loan information
     */
    public boolean update(Loan loan) throws SQLException {
        String sql = "UPDATE loan SET book_id = ?, member_id = ?, loan_date = ?, return_date = ?, due_date = ?, returned = ?, fine_amount = ? WHERE id = ?";
        
        try {
            int affectedRows = executeUpdate(sql, 
                loan.getBookId(), 
                loan.getMemberId(), 
                loan.getLoanDate(), 
                loan.getReturnDate(), 
                loan.getDueDate(), 
                loan.isReturned(), 
                loan.getFineAmount(), 
                loan.getId()
            );
            
            boolean success = affectedRows > 0;
            DatabaseConnection.logOperation("Update Loan", success);
            return success;
            
        } catch (SQLException e) {
            DatabaseConnection.logError("Update Loan", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Return a book (mark loan as returned)
     */
    public boolean returnBook(int loanId, LocalDate returnDate, java.math.BigDecimal fineAmount) throws SQLException {
        String sql = "UPDATE loan SET returned = TRUE, return_date = ?, fine_amount = ? WHERE id = ?";
        
        try {
            int affectedRows = executeUpdate(sql, returnDate, fineAmount, loanId);
            boolean success = affectedRows > 0;
            DatabaseConnection.logOperation("Return Book", success);
            return success;
            
        } catch (SQLException e) {
            DatabaseConnection.logError("Return Book", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Delete loan by ID
     */
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM loan WHERE id = ?";
        
        try {
            int affectedRows = executeUpdate(sql, id);
            boolean success = affectedRows > 0;
            DatabaseConnection.logOperation("Delete Loan", success);
            return success;
            
        } catch (SQLException e) {
            DatabaseConnection.logError("Delete Loan", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Check if member has active loan for specific book
     */
    public boolean hasActiveLoan(int memberId, int bookId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM loan WHERE member_id = ? AND book_id = ? AND returned = FALSE";
        
        try (ResultSet resultSet = executeQuery(sql, memberId, bookId)) {
            if (resultSet.next()) {
                return resultSet.getInt(1) > 0;
            }
            return false;
        } catch (SQLException e) {
            DatabaseConnection.logError("Check Active Loan", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Get loan statistics
     */
    public int[] getLoanStatistics() throws SQLException {
        int[] stats = new int[3];
        

        String totalSql = "SELECT COUNT(*) FROM loan";
        try (ResultSet resultSet = executeQuery(totalSql)) {
            if (resultSet.next()) {
                stats[0] = resultSet.getInt(1);
            }
        }
        

        String activeSql = "SELECT COUNT(*) FROM loan WHERE returned = FALSE";
        try (ResultSet resultSet = executeQuery(activeSql)) {
            if (resultSet.next()) {
                stats[1] = resultSet.getInt(1);
            }
        }

        String overdueSql = "SELECT COUNT(*) FROM loan WHERE returned = FALSE AND due_date < CURDATE()";
        try (ResultSet resultSet = executeQuery(overdueSql)) {
            if (resultSet.next()) {
                stats[2] = resultSet.getInt(1);
            }
        }
        
        return stats;
    }
    
    /**
     * Map ResultSet to Loan object
     */
    private Loan mapResultSetToLoan(ResultSet resultSet) throws SQLException {
        Loan loan = new Loan();
        loan.setId(resultSet.getInt("id"));
        loan.setBookId(resultSet.getInt("book_id"));
        loan.setMemberId(resultSet.getInt("member_id"));
        loan.setLoanDate(resultSet.getDate("loan_date").toLocalDate());
        
        if (resultSet.getDate("return_date") != null) {
            loan.setReturnDate(resultSet.getDate("return_date").toLocalDate());
        }
        
        loan.setDueDate(resultSet.getDate("due_date").toLocalDate());
        loan.setReturned(resultSet.getBoolean("returned"));
        loan.setFineAmount(resultSet.getBigDecimal("fine_amount"));
        
        // Handle timestamp fields
        if (resultSet.getTimestamp("created_date") != null) {
            loan.setCreatedDate(resultSet.getTimestamp("created_date").toLocalDateTime());
        }
        if (resultSet.getTimestamp("updated_date") != null) {
            loan.setUpdatedDate(resultSet.getTimestamp("updated_date").toLocalDateTime());
        }
        
        return loan;
    }
}
