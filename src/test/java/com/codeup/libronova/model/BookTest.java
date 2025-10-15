package com.codeup.libronova.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Book model class
 * Tests book creation, validation, and business logic
 */
public class BookTest {
    
    private Book book;
    
    @BeforeEach
    void setUp() {
        book = new Book("Java Programming", "John Smith", "978-1234567890", 5);
    }
    
    @Test
    void testBookCreation() {
        assertNotNull(book);
        assertEquals("Java Programming", book.getTitle());
        assertEquals("John Smith", book.getAuthor());
        assertEquals("978-1234567890", book.getIsbn());
        assertEquals(5, book.getStock());
    }
    
    @Test
    void testBookAvailabilityWithStock() {
        book.setStock(3);
        assertTrue(book.isAvailable());
        
        book.setStock(1);
        assertTrue(book.isAvailable());
    }
    
    @Test
    void testBookUnavailabilityWithZeroStock() {
        book.setStock(0);
        assertFalse(book.isAvailable());
    }
    
    @Test
    void testBookUnavailabilityWithNegativeStock() {
        book.setStock(-1);
        assertFalse(book.isAvailable());
    }
    
    
    @Test
    void testLoanBookDecreasesStock() {
        int initialStock = book.getStock();
        book.loanBook();
        
        assertEquals(initialStock - 1, book.getStock());
    }
    
   
    @Test
    void testLoanBookWithZeroStock() {
        book.setStock(0);
        book.loanBook();
        
        assertEquals(0, book.getStock());
    }
    
  
    @Test
    void testReturnBookIncreasesStock() {
        int initialStock = book.getStock();
        book.returnBook();
        
        assertEquals(initialStock + 1, book.getStock());
    }
    
  
    @Test
    void testBookEqualsWithSameIsbn() {
        Book book1 = new Book("Title 1", "Author 1", "978-1234567890", 1);
        Book book2 = new Book("Title 2", "Author 2", "978-1234567890", 2);
        
        assertEquals(book1, book2);
    }
  
    @Test
    void testBookNotEqualsWithDifferentIsbn() {
        Book book1 = new Book("Title 1", "Author 1", "978-1234567890", 1);
        Book book2 = new Book("Title 1", "Author 1", "978-9876543210", 1);
        
        assertNotEquals(book1, book2);
    }
    

    @Test
    void testBookEqualsWithSameId() {
        Book book1 = new Book();
        Book book2 = new Book();
        
        book1.setId(1);
        book2.setId(1);
        
        assertEquals(book1, book2);
    }
    
  
    @Test
    void testBookNotEqualsWithDifferentId() {
        Book book1 = new Book();
        Book book2 = new Book();
        
        book1.setId(1);
        book2.setId(2);
        
        assertNotEquals(book1, book2);
    }
    
   
    @Test
    void testBookToString() {
        String bookString = book.toString();
        
        assertTrue(bookString.contains("Java Programming"));
        assertTrue(bookString.contains("John Smith"));
        assertTrue(bookString.contains("978-1234567890"));
        assertTrue(bookString.contains("5"));
    }
    
  
    @Test
    void testBookHashCodeConsistency() {
        Book book1 = new Book("Title", "Author", "978-1234567890", 1);
        Book book2 = new Book("Title", "Author", "978-1234567890", 1);
        
        assertEquals(book1.hashCode(), book2.hashCode());
    }
    

    @Test
    void testSettersAndGetters() {
        Book testBook = new Book();
        
        testBook.setId(1);
        testBook.setTitle("Test Title");
        testBook.setAuthor("Test Author");
        testBook.setIsbn("978-1111111111");
        testBook.setStock(10);
        
        assertEquals(1, testBook.getId());
        assertEquals("Test Title", testBook.getTitle());
        assertEquals("Test Author", testBook.getAuthor());
        assertEquals("978-1111111111", testBook.getIsbn());
        assertEquals(10, testBook.getStock());
    }
    

    @Test
    void testDefaultConstructor() {
        Book defaultBook = new Book();
        
        assertNotNull(defaultBook);
        assertEquals(0, defaultBook.getId());
        assertNull(defaultBook.getTitle());
        assertNull(defaultBook.getAuthor());
        assertNull(defaultBook.getIsbn());
        assertEquals(0, defaultBook.getStock());
    }
}
