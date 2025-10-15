package com.codeup.libronova.service;

import com.codeup.libronova.model.Loan;
import java.time.LocalDate;
import java.util.List;

/**
 * Service interface for Loan operations
 * Defines business logic for loan management
 */
public interface LoanService {
    

    boolean createLoan(int bookId, int memberId, LocalDate loanDate, LocalDate dueDate);

    boolean returnBook(int loanId, LocalDate returnDate);
 
    Loan findLoanById(int id);

    List<Loan> getAllLoans();
    
    List<Loan> getActiveLoans();

    List<Loan> getActiveLoansByMember(int memberId);

    List<Loan> getAllLoansByMember(int memberId);
   
    List<Loan> getActiveLoansByBook(int bookId);
  
    List<Loan> getOverdueLoans();
  
    List<Loan> getLoansDueSoon(int days);
 
    boolean updateLoan(Loan loan);
  
    boolean deleteLoan(int id);

    boolean hasActiveLoan(int memberId, int bookId);
  
    int[] getLoanStatistics();

    java.math.BigDecimal calculateFine(int loanId);

    String validateLoanCreation(int bookId, int memberId, LocalDate loanDate, LocalDate dueDate);
}
