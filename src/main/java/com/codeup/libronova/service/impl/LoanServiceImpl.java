package com.codeup.libronova.service.impl;

import com.codeup.libronova.dao.BookDAO;
import com.codeup.libronova.dao.LoanDAO;
import com.codeup.libronova.dao.MemberDAO;
import com.codeup.libronova.model.Book;
import com.codeup.libronova.model.Loan;
import com.codeup.libronova.model.Member;
import com.codeup.libronova.service.LoanService;
import com.codeup.libronova.config.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.logging.Logger;

/**
 * Implementation of LoanService interface
 * Handles business logic for loan operations with transaction support
 */
public class LoanServiceImpl implements LoanService {
    private static final Logger logger = Logger.getLogger(LoanServiceImpl.class.getName());
    private final LoanDAO loanDAO;
    private final BookDAO bookDAO;
    private final MemberDAO memberDAO;
    

    private static final int MAX_LOANS_PER_MEMBER = 5;
    private static final BigDecimal DAILY_FINE_RATE = new BigDecimal("1.00");
    

    public LoanServiceImpl(LoanDAO loanDAO, BookDAO bookDAO, MemberDAO memberDAO) {
        this.loanDAO = loanDAO;
        this.bookDAO = bookDAO;
        this.memberDAO = memberDAO;
    }
    

    public LoanServiceImpl() {
        this.loanDAO = new LoanDAO();
        this.bookDAO = new BookDAO();
        this.memberDAO = new MemberDAO();
    }
    
    @Override
    public boolean createLoan(int bookId, int memberId, LocalDate loanDate, LocalDate dueDate) {
        Connection connection = null;
        
        try {

            String validationError = validateLoanCreation(bookId, memberId, loanDate, dueDate);
            if (validationError != null) {
                logger.warning("Loan validation failed: " + validationError);
                return false;
            }
            
            connection = DatabaseConnection.getConnection();
            connection.setAutoCommit(false);
            

            Book book = bookDAO.findById(bookId);
            if (book == null || !book.isAvailable()) {
                connection.rollback();
                logger.warning("Book is not available for loan");
                return false;
            }
            

            Member member = memberDAO.findById(memberId);
            if (member == null || !member.isActive()) {
                connection.rollback();
                logger.warning("Member is not active");
                return false;
            }
            

            if (hasActiveLoan(memberId, bookId)) {
                connection.rollback();
                logger.warning("Member already has this book on loan");
                return false;
            }
            

            Loan loan = new Loan(bookId, memberId, loanDate, dueDate);
            int loanId = loanDAO.insert(loan);
            
            if (loanId > 0) {
                // Update book stock
                book.loanBook();
                boolean stockUpdated = bookDAO.updateStock(bookId, book.getStock());
                
                if (stockUpdated) {
                    connection.commit();
                    logger.info("Loan created successfully with ID: " + loanId);
                    return true;
                } else {
                    connection.rollback();
                    logger.warning("Failed to update book stock");
                    return false;
                }
            } else {
                connection.rollback();
                logger.warning("Failed to create loan");
                return false;
            }
            
        } catch (SQLException e) {
            DatabaseConnection.rollbackTransaction(connection);
            DatabaseConnection.logError("Create Loan", e.getMessage());
            return false;
        } finally {
            DatabaseConnection.closeConnection(connection);
        }
    }
    
    @Override
    public boolean returnBook(int loanId, LocalDate returnDate) {
        Connection connection = null;
        
        try {
            connection = DatabaseConnection.getConnection();
            connection.setAutoCommit(false); // Start transaction
            

            Loan loan = loanDAO.findById(loanId);
            if (loan == null || loan.isReturned()) {
                connection.rollback();
                logger.warning("Loan not found or already returned");
                return false;
            }

            BigDecimal fineAmount = BigDecimal.ZERO;
            if (returnDate.isAfter(loan.getDueDate())) {
                long daysOverdue = ChronoUnit.DAYS.between(loan.getDueDate(), returnDate);
                fineAmount = DAILY_FINE_RATE.multiply(BigDecimal.valueOf(daysOverdue));
            }
            

            boolean loanUpdated = loanDAO.returnBook(loanId, returnDate, fineAmount);
            
            if (loanUpdated) {

                Book book = bookDAO.findById(loan.getBookId());
                if (book != null) {
                    book.returnBook();
                    boolean stockUpdated = bookDAO.updateStock(loan.getBookId(), book.getStock());
                    
                    if (stockUpdated) {
                        connection.commit();
                        logger.info("Book returned successfully. Fine amount: " + fineAmount);
                        return true;
                    } else {
                        connection.rollback();
                        logger.warning("Failed to update book stock");
                        return false;
                    }
                } else {
                    connection.rollback();
                    logger.warning("Book not found");
                    return false;
                }
            } else {
                connection.rollback();
                logger.warning("Failed to update loan record");
                return false;
            }
            
        } catch (SQLException e) {
            DatabaseConnection.rollbackTransaction(connection);
            DatabaseConnection.logError("Return Book", e.getMessage());
            return false;
        } finally {
            DatabaseConnection.closeConnection(connection);
        }
    }
    
    @Override
    public Loan findLoanById(int id) {
        try {
            return loanDAO.findById(id);
        } catch (SQLException e) {
            DatabaseConnection.logError("Find Loan by ID", e.getMessage());
            return null;
        }
    }
    
    @Override
    public List<Loan> getAllLoans() {
        try {
            return loanDAO.findAll();
        } catch (SQLException e) {
            DatabaseConnection.logError("Get All Loans", e.getMessage());
            return null;
        }
    }
    
    @Override
    public List<Loan> getActiveLoans() {
        try {
            return loanDAO.findActiveLoans();
        } catch (SQLException e) {
            DatabaseConnection.logError("Get Active Loans", e.getMessage());
            return null;
        }
    }
    
    @Override
    public List<Loan> getActiveLoansByMember(int memberId) {
        try {
            return loanDAO.findActiveLoansByMember(memberId);
        } catch (SQLException e) {
            DatabaseConnection.logError("Get Active Loans by Member", e.getMessage());
            return null;
        }
    }
    
    @Override
    public List<Loan> getAllLoansByMember(int memberId) {
        try {
            return loanDAO.findAllLoansByMember(memberId);
        } catch (SQLException e) {
            DatabaseConnection.logError("Get All Loans by Member", e.getMessage());
            return null;
        }
    }
    
    @Override
    public List<Loan> getActiveLoansByBook(int bookId) {
        try {
            return loanDAO.findActiveLoansByBook(bookId);
        } catch (SQLException e) {
            DatabaseConnection.logError("Get Active Loans by Book", e.getMessage());
            return null;
        }
    }
    
    @Override
    public List<Loan> getOverdueLoans() {
        try {
            return loanDAO.findOverdueLoans();
        } catch (SQLException e) {
            DatabaseConnection.logError("Get Overdue Loans", e.getMessage());
            return null;
        }
    }
    
    @Override
    public List<Loan> getLoansDueSoon(int days) {
        try {
            return loanDAO.findLoansDueSoon(days);
        } catch (SQLException e) {
            DatabaseConnection.logError("Get Loans Due Soon", e.getMessage());
            return null;
        }
    }
    
    @Override
    public boolean updateLoan(Loan loan) {
        Connection connection = null;
        
        try {
            connection = DatabaseConnection.getConnection();
            connection.setAutoCommit(false); // Start transaction
            
            boolean success = loanDAO.update(loan);
            
            if (success) {
                connection.commit();
                logger.info("Loan updated successfully");
                return true;
            } else {
                connection.rollback();
                logger.warning("Failed to update loan");
                return false;
            }
            
        } catch (SQLException e) {
            DatabaseConnection.rollbackTransaction(connection);
            DatabaseConnection.logError("Update Loan", e.getMessage());
            return false;
        } finally {
            DatabaseConnection.closeConnection(connection);
        }
    }
    
    @Override
    public boolean deleteLoan(int id) {
        Connection connection = null;
        
        try {
            connection = DatabaseConnection.getConnection();
            connection.setAutoCommit(false);
            
            boolean success = loanDAO.delete(id);
            
            if (success) {
                connection.commit();
                logger.info("Loan deleted successfully");
                return true;
            } else {
                connection.rollback();
                logger.warning("Failed to delete loan");
                return false;
            }
            
        } catch (SQLException e) {
            DatabaseConnection.rollbackTransaction(connection);
            DatabaseConnection.logError("Delete Loan", e.getMessage());
            return false;
        } finally {
            DatabaseConnection.closeConnection(connection);
        }
    }
    
    @Override
    public boolean hasActiveLoan(int memberId, int bookId) {
        try {
            return loanDAO.hasActiveLoan(memberId, bookId);
        } catch (SQLException e) {
            DatabaseConnection.logError("Check Active Loan", e.getMessage());
            return false;
        }
    }
    
    @Override
    public int[] getLoanStatistics() {
        try {
            return loanDAO.getLoanStatistics();
        } catch (SQLException e) {
            DatabaseConnection.logError("Get Loan Statistics", e.getMessage());
            return new int[]{0, 0, 0};
        }
    }
    
    @Override
    public BigDecimal calculateFine(int loanId) {
        try {
            Loan loan = loanDAO.findById(loanId);
            if (loan == null || loan.isReturned()) {
                return BigDecimal.ZERO;
            }
            
            if (loan.isOverdue()) {
                long daysOverdue = loan.getDaysOverdue();
                return DAILY_FINE_RATE.multiply(BigDecimal.valueOf(daysOverdue));
            }
            
            return BigDecimal.ZERO;
        } catch (SQLException e) {
            DatabaseConnection.logError("Calculate Fine", e.getMessage());
            return BigDecimal.ZERO;
        }
    }
    
    @Override
    public String validateLoanCreation(int bookId, int memberId, LocalDate loanDate, LocalDate dueDate) {
        if (bookId <= 0) {
            return "Invalid book ID";
        }
        
        if (memberId <= 0) {
            return "Invalid member ID";
        }
        
        if (loanDate == null) {
            return "Loan date is required";
        }
        
        if (dueDate == null) {
            return "Due date is required";
        }
        
        if (dueDate.isBefore(loanDate)) {
            return "Due date cannot be before loan date";
        }
        
        if (loanDate.isAfter(LocalDate.now())) {
            return "Loan date cannot be in the future";
        }
        
        try {
            // Check if member has too many active loans
            int activeLoanCount = memberDAO.getActiveLoanCount(memberId);
            if (activeLoanCount >= MAX_LOANS_PER_MEMBER) {
                return "Member has reached maximum number of active loans";
            }
        } catch (SQLException e) {
            return "Error validating member loan count";
        }
        
        return null; 
    }
}
