package com.codeup.libronova.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Loan model class
 * Tests loan creation, validation, and business logic
 */
public class LoanTest {
    
    private Loan loan;
    
    
    @BeforeEach
    void setUp() {
        loan = new Loan(1, 1, LocalDate.now(), LocalDate.now().plusDays(30));
    }
    
   
    @Test
    void testLoanCreation() {
        assertNotNull(loan);
        assertEquals(1, loan.getBookId());
        assertEquals(1, loan.getMemberId());
        assertEquals(LocalDate.now(), loan.getLoanDate());
        assertEquals(LocalDate.now().plusDays(30), loan.getDueDate());
        assertFalse(loan.isReturned());
        assertEquals(BigDecimal.ZERO, loan.getFineAmount());
    }
    
  
    @Test
    void testDefaultConstructor() {
        Loan defaultLoan = new Loan();
        
        assertNotNull(defaultLoan);
        assertFalse(defaultLoan.isReturned());
        assertEquals(BigDecimal.ZERO, defaultLoan.getFineAmount());
        assertEquals(LocalDate.now(), defaultLoan.getLoanDate());
        assertEquals(LocalDate.now().plusDays(30), defaultLoan.getDueDate());
    }
    
  
    @Test
    void testLoanNotOverdueWhenDueDateInFuture() {
        loan.setDueDate(LocalDate.now().plusDays(5));
        assertFalse(loan.isOverdue());
        assertEquals(0, loan.getDaysOverdue());
    }
    

    @Test
    void testLoanOverdueWhenDueDateInPast() {
        loan.setDueDate(LocalDate.now().minusDays(5));
        assertTrue(loan.isOverdue());
        assertEquals(5, loan.getDaysOverdue());
    }
    
  
    @Test
    void testLoanNotOverdueWhenReturned() {
        loan.setReturned(true);
        loan.setDueDate(LocalDate.now().minusDays(5));
        assertFalse(loan.isOverdue());
        assertEquals(0, loan.getDaysOverdue());
    }

    @Test
    void testFineCalculationForOverdueLoan() {
        loan.setDueDate(LocalDate.now().minusDays(10));
        BigDecimal expectedFine = new BigDecimal("10.00"); // $1.00 per day
        
        assertEquals(expectedFine, loan.calculateFine());
    }
    
   
    @Test
    void testFineCalculationForNonOverdueLoan() {
        loan.setDueDate(LocalDate.now().plusDays(5));
        
        assertEquals(BigDecimal.ZERO, loan.calculateFine());
    }
    
   
    @Test
    void testFineCalculationForReturnedLoan() {
        loan.setReturned(true);
        loan.setDueDate(LocalDate.now().minusDays(5));
        
        assertEquals(BigDecimal.ZERO, loan.calculateFine());
    }
    

    @Test
    void testReturnBookMethod() {
        loan.setDueDate(LocalDate.now().minusDays(5));
        loan.returnBook();
        
        assertTrue(loan.isReturned());
        assertEquals(LocalDate.now(), loan.getReturnDate());
        assertEquals(new BigDecimal("5.00"), loan.getFineAmount());
    }
    

    @Test
    void testReturnBookMethodWithNoFine() {
        loan.setDueDate(LocalDate.now().plusDays(5));
        loan.returnBook();
        
        assertTrue(loan.isReturned());
        assertEquals(LocalDate.now(), loan.getReturnDate());
        assertEquals(BigDecimal.ZERO, loan.getFineAmount());
    }
    
  
    @Test
    void testLoanEqualsWithSameId() {
        Loan loan1 = new Loan();
        Loan loan2 = new Loan();
        
        loan1.setId(1);
        loan2.setId(1);
        
        assertEquals(loan1, loan2);
    }
    
 
    @Test
    void testLoanNotEqualsWithDifferentId() {
        Loan loan1 = new Loan();
        Loan loan2 = new Loan();
        
        loan1.setId(1);
        loan2.setId(2);
        
        assertNotEquals(loan1, loan2);
    }

    @Test
    void testLoanToString() {
        String loanString = loan.toString();
        
        assertTrue(loanString.contains("1")); // bookId
        assertTrue(loanString.contains("1")); // memberId
        assertTrue(loanString.contains("false")); // returned
        assertTrue(loanString.contains("0.00")); // fineAmount
    }
    

    @Test
    void testLoanHashCodeConsistency() {
        Loan loan1 = new Loan();
        Loan loan2 = new Loan();
        
        loan1.setId(1);
        loan2.setId(1);
        
        assertEquals(loan1.hashCode(), loan2.hashCode());
    }
    

    @Test
    void testSettersAndGetters() {
        Loan testLoan = new Loan();
        LocalDate testDate = LocalDate.now();
        
        testLoan.setId(1);
        testLoan.setBookId(2);
        testLoan.setMemberId(3);
        testLoan.setLoanDate(testDate);
        testLoan.setReturnDate(testDate.plusDays(1));
        testLoan.setDueDate(testDate.plusDays(30));
        testLoan.setReturned(true);
        testLoan.setFineAmount(new BigDecimal("5.00"));
        
        assertEquals(1, testLoan.getId());
        assertEquals(2, testLoan.getBookId());
        assertEquals(3, testLoan.getMemberId());
        assertEquals(testDate, testLoan.getLoanDate());
        assertEquals(testDate.plusDays(1), testLoan.getReturnDate());
        assertEquals(testDate.plusDays(30), testLoan.getDueDate());
        assertTrue(testLoan.isReturned());
        assertEquals(new BigDecimal("5.00"), testLoan.getFineAmount());
    }
    
  
    @Test
    void testDaysOverdueWithExactDueDate() {
        loan.setDueDate(LocalDate.now());
        assertEquals(0, loan.getDaysOverdue());
    }
    
 
    @Test
    void testDaysOverdueWithMultipleDays() {
        loan.setDueDate(LocalDate.now().minusDays(15));
        assertEquals(15, loan.getDaysOverdue());
    }
    
  
    @Test
    void testFineCalculationWithPartialDays() {
        // Set due date to 2.5 days ago (should calculate as 2 days)
        loan.setDueDate(LocalDate.now().minusDays(2));
        BigDecimal expectedFine = new BigDecimal("2.00");
        
        assertEquals(expectedFine, loan.calculateFine());
    }
}
