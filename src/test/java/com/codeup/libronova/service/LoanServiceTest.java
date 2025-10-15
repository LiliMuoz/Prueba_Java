package com.codeup.libronova.service;

import com.codeup.libronova.service.impl.LoanServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for LoanService
 * Tests loan service business logic and validation
 */
public class LoanServiceTest {
    
    private LoanService loanService;
    

    @BeforeEach
    void setUp() {
        loanService = new LoanServiceImpl();
    }
    

    @Test
    void testValidateLoanCreationWithValidData() {
        LocalDate loanDate = LocalDate.now();
        LocalDate dueDate = loanDate.plusDays(30);
        
        String result = loanService.validateLoanCreation(1, 1, loanDate, dueDate);
        
        assertNull(result, "Valid loan creation should return null validation error");
    }
    
  
    @Test
    void testValidateLoanCreationWithInvalidBookId() {
        LocalDate loanDate = LocalDate.now();
        LocalDate dueDate = loanDate.plusDays(30);
        
        String result = loanService.validateLoanCreation(0, 1, loanDate, dueDate);
        
        assertNotNull(result);
        assertEquals("Invalid book ID", result);
    }
    

    @Test
    void testValidateLoanCreationWithNegativeBookId() {
        LocalDate loanDate = LocalDate.now();
        LocalDate dueDate = loanDate.plusDays(30);
        
        String result = loanService.validateLoanCreation(-1, 1, loanDate, dueDate);
        
        assertNotNull(result);
        assertEquals("Invalid book ID", result);
    }
    
   
    @Test
    void testValidateLoanCreationWithInvalidMemberId() {
        LocalDate loanDate = LocalDate.now();
        LocalDate dueDate = loanDate.plusDays(30);
        
        String result = loanService.validateLoanCreation(1, 0, loanDate, dueDate);
        
        assertNotNull(result);
        assertEquals("Invalid member ID", result);
    }
    
 
    @Test
    void testValidateLoanCreationWithNegativeMemberId() {
        LocalDate loanDate = LocalDate.now();
        LocalDate dueDate = loanDate.plusDays(30);
        
        String result = loanService.validateLoanCreation(1, -1, loanDate, dueDate);
        
        assertNotNull(result);
        assertEquals("Invalid member ID", result);
    }
    
   
    @Test
    void testValidateLoanCreationWithNullLoanDate() {
        LocalDate dueDate = LocalDate.now().plusDays(30);
        
        String result = loanService.validateLoanCreation(1, 1, null, dueDate);
        
        assertNotNull(result);
        assertEquals("Loan date is required", result);
    }
    
    
    @Test
    void testValidateLoanCreationWithNullDueDate() {
        LocalDate loanDate = LocalDate.now();
        
        String result = loanService.validateLoanCreation(1, 1, loanDate, null);
        
        assertNotNull(result);
        assertEquals("Due date is required", result);
    }
    

    @Test
    void testValidateLoanCreationWithDueDateBeforeLoanDate() {
        LocalDate loanDate = LocalDate.now();
        LocalDate dueDate = loanDate.minusDays(1);
        
        String result = loanService.validateLoanCreation(1, 1, loanDate, dueDate);
        
        assertNotNull(result);
        assertEquals("Due date cannot be before loan date", result);
    }
    
 
    @Test
    void testValidateLoanCreationWithLoanDateInFuture() {
        LocalDate loanDate = LocalDate.now().plusDays(1);
        LocalDate dueDate = loanDate.plusDays(30);
        
        String result = loanService.validateLoanCreation(1, 1, loanDate, dueDate);
        
        assertNotNull(result);
        assertEquals("Loan date cannot be in the future", result);
    }
    
 
    @Test
    void testValidateLoanCreationWithSameLoanAndDueDate() {
        LocalDate loanDate = LocalDate.now();
        LocalDate dueDate = loanDate;
        
        String result = loanService.validateLoanCreation(1, 1, loanDate, dueDate);
        
        assertNull(result, "Same loan and due date should be valid");
    }
    
 
    @Test
    void testValidateLoanCreationWithLoanDateYesterday() {
        LocalDate loanDate = LocalDate.now().minusDays(1);
        LocalDate dueDate = loanDate.plusDays(30);
        
        String result = loanService.validateLoanCreation(1, 1, loanDate, dueDate);
        
        assertNull(result, "Loan date yesterday should be valid");
    }
    
  
    @Test
    void testValidateLoanCreationWithDueDateFarInFuture() {
        LocalDate loanDate = LocalDate.now();
        LocalDate dueDate = loanDate.plusDays(365);
        
        String result = loanService.validateLoanCreation(1, 1, loanDate, dueDate);
        
        assertNull(result, "Due date far in the future should be valid");
    }
    

    @Test
    void testValidateLoanCreationWithLargeBookId() {
        LocalDate loanDate = LocalDate.now();
        LocalDate dueDate = loanDate.plusDays(30);
        
        String result = loanService.validateLoanCreation(999999, 1, loanDate, dueDate);
        
        assertNull(result, "Large book ID should be valid");
    }
    
   
    @Test
    void testValidateLoanCreationWithLargeMemberId() {
        LocalDate loanDate = LocalDate.now();
        LocalDate dueDate = loanDate.plusDays(30);
        
        String result = loanService.validateLoanCreation(1, 999999, loanDate, dueDate);
        
        assertNull(result, "Large member ID should be valid");
    }
    
    
    @Test
    void testValidateLoanCreationWithMultipleInvalidParameters() {
        String result = loanService.validateLoanCreation(0, 0, null, null);
        
        assertNotNull(result);
        // Should return the first error found
        assertEquals("Invalid book ID", result);
    }
    
   
    @Test
    void testValidateLoanCreationWithEdgeCaseDates() {
        LocalDate loanDate = LocalDate.of(2024, 1, 1);
        LocalDate dueDate = LocalDate.of(2024, 12, 31);
        
        String result = loanService.validateLoanCreation(1, 1, loanDate, dueDate);
        
        assertNull(result, "Edge case dates should be valid");
    }
    
 
    @Test
    void testValidateLoanCreationWithMinimumValidIds() {
        LocalDate loanDate = LocalDate.now();
        LocalDate dueDate = loanDate.plusDays(30);
        
        String result = loanService.validateLoanCreation(1, 1, loanDate, dueDate);
        
        assertNull(result, "Minimum valid IDs should be valid");
    }
}
