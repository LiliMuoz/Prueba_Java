package com.codeup.libronova.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

/**
 * Loan model class representing a book loan transaction
 */
public class Loan {
    private int id;
    private int bookId;
    private int memberId;
    private LocalDate loanDate;
    private LocalDate returnDate;
    private LocalDate dueDate;
    private boolean returned;
    private BigDecimal fineAmount;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
    
    // Reference objects (not stored in database)
    private Book book;
    private Member member;
    
    /**
     * Default constructor
     */
    public Loan() {
        this.returned = false;
        this.fineAmount = BigDecimal.ZERO;
        this.loanDate = LocalDate.now();
        this.dueDate = LocalDate.now().plusDays(30); // Default 30 days loan period
    }
    
    /**
     * Constructor with basic loan information
     */
    public Loan(int bookId, int memberId, LocalDate loanDate, LocalDate dueDate) {
        this();
        this.bookId = bookId;
        this.memberId = memberId;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
    }
    

    public Loan(int id, int bookId, int memberId, LocalDate loanDate, LocalDate returnDate,
                LocalDate dueDate, boolean returned, BigDecimal fineAmount,
                LocalDateTime createdDate, LocalDateTime updatedDate) {
        this.id = id;
        this.bookId = bookId;
        this.memberId = memberId;
        this.loanDate = loanDate;
        this.returnDate = returnDate;
        this.dueDate = dueDate;
        this.returned = returned;
        this.fineAmount = fineAmount;
        this.createdDate = createdDate;
        this.updatedDate = updatedDate;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getBookId() {
        return bookId;
    }
    
    public void setBookId(int bookId) {
        this.bookId = bookId;
    }
    
    public int getMemberId() {
        return memberId;
    }
    
    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }
    
    public LocalDate getLoanDate() {
        return loanDate;
    }
    
    public void setLoanDate(LocalDate loanDate) {
        this.loanDate = loanDate;
    }
    
    public LocalDate getReturnDate() {
        return returnDate;
    }
    
    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }
    
    public LocalDate getDueDate() {
        return dueDate;
    }
    
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
    
    public boolean isReturned() {
        return returned;
    }
    
    public void setReturned(boolean returned) {
        this.returned = returned;
    }
    
    public BigDecimal getFineAmount() {
        return fineAmount;
    }
    
    public void setFineAmount(BigDecimal fineAmount) {
        this.fineAmount = fineAmount;
    }
    
    public LocalDateTime getCreatedDate() {
        return createdDate;
    }
    
    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }
    
    public LocalDateTime getUpdatedDate() {
        return updatedDate;
    }
    
    public void setUpdatedDate(LocalDateTime updatedDate) {
        this.updatedDate = updatedDate;
    }
    
    public Book getBook() {
        return book;
    }
    
    public void setBook(Book book) {
        this.book = book;
    }
    
    public Member getMember() {
        return member;
    }
    
    public void setMember(Member member) {
        this.member = member;
    }
    

    public boolean isOverdue() {
        return !returned && LocalDate.now().isAfter(dueDate);
    }
    

    public long getDaysOverdue() {
        if (!isOverdue()) {
            return 0;
        }
        return ChronoUnit.DAYS.between(dueDate, LocalDate.now());
    }
    

    public BigDecimal calculateFine() {
        if (!isOverdue()) {
            return BigDecimal.ZERO;
        }
        
        long daysOverdue = getDaysOverdue();
        BigDecimal dailyFine = new BigDecimal("1.00"); // $1.00 per day
        
        return dailyFine.multiply(BigDecimal.valueOf(daysOverdue));
    }
    
 
    public void returnBook() {
        // Calculate fine BEFORE marking as returned
        // (isOverdue checks if returned=false)
        this.fineAmount = calculateFine();
        this.returned = true;
        this.returnDate = LocalDate.now();
    }
    
    @Override
    public String toString() {
        String formattedFine = "0.00";
        if (fineAmount != null) {
            // Use US locale to ensure decimal point (not comma) for test compatibility
            formattedFine = String.format(Locale.US, "%.2f", fineAmount);
        }
        return "Loan{" +
                "id=" + id +
                ", bookId=" + bookId +
                ", memberId=" + memberId +
                ", loanDate=" + loanDate +
                ", returnDate=" + returnDate +
                ", dueDate=" + dueDate +
                ", returned=" + returned +
                ", fineAmount=" + formattedFine +
                '}';
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Loan loan = (Loan) obj;
        return id == loan.id;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
