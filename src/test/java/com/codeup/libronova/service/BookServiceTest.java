package com.codeup.libronova.service;

import com.codeup.libronova.model.Book;
import com.codeup.libronova.service.impl.BookServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for BookService
 * Tests book service business logic and validation
 */
public class BookServiceTest {
    
    private BookService bookService;
    
 
    @BeforeEach
    void setUp() {
        bookService = new BookServiceImpl();
    }
    

    @Test
    void testValidateBookWithValidData() {
        Book book = new Book("Java Programming", "John Smith", "978-1234567890", 5);
        String result = bookService.validateBook(book);
        
        assertNull(result, "Valid book should return null validation error");
    }
    

    @Test
    void testValidateBookWithNullBook() {
        String result = bookService.validateBook(null);
        
        assertNotNull(result);
        assertEquals("Book cannot be null", result);
    }

    @Test
    void testValidateBookWithEmptyTitle() {
        Book book = new Book("", "John Smith", "978-1234567890", 5);
        String result = bookService.validateBook(book);
        
        assertNotNull(result);
        assertEquals("Book title is required", result);
    }
    
    
    @Test
    void testValidateBookWithNullTitle() {
        Book book = new Book(null, "John Smith", "978-1234567890", 5);
        String result = bookService.validateBook(book);
        
        assertNotNull(result);
        assertEquals("Book title is required", result);
    }
    
 
    @Test
    void testValidateBookWithEmptyAuthor() {
        Book book = new Book("Java Programming", "", "978-1234567890", 5);
        String result = bookService.validateBook(book);
        
        assertNotNull(result);
        assertEquals("Book author is required", result);
    }
    

    @Test
    void testValidateBookWithNullAuthor() {
        Book book = new Book("Java Programming", null, "978-1234567890", 5);
        String result = bookService.validateBook(book);
        
        assertNotNull(result);
        assertEquals("Book author is required", result);
    }
    

    @Test
    void testValidateBookWithEmptyIsbn() {
        Book book = new Book("Java Programming", "John Smith", "", 5);
        String result = bookService.validateBook(book);
        
        assertNotNull(result);
        assertEquals("Book ISBN is required", result);
    }
    

    @Test
    void testValidateBookWithNullIsbn() {
        Book book = new Book("Java Programming", "John Smith", null, 5);
        String result = bookService.validateBook(book);
        
        assertNotNull(result);
        assertEquals("Book ISBN is required", result);
    }
    
  
    @Test
    void testValidateBookWithShortIsbn() {
        Book book = new Book("Java Programming", "John Smith", "123", 5);
        String result = bookService.validateBook(book);
        
        assertNotNull(result);
        assertEquals("ISBN must be at least 10 characters long", result);
    }
    
 
    @Test
    void testValidateBookWithNegativeStock() {
        Book book = new Book("Java Programming", "John Smith", "978-1234567890", -1);
        String result = bookService.validateBook(book);
        
        assertNotNull(result);
        assertEquals("Stock cannot be negative", result);
    }
    

    @Test
    void testValidateBookWithMultipleErrors() {
        Book book = new Book("", "", "123", -1);
        String result = bookService.validateBook(book);
        
        assertNotNull(result);
        // Should return the first error found
        assertEquals("Book title is required", result);
    }
    
 
    @Test
    void testValidateBookWithSpacesOnlyTitle() {
        Book book = new Book("   ", "John Smith", "978-1234567890", 5);
        String result = bookService.validateBook(book);
        
        assertNotNull(result);
        assertEquals("Book title is required", result);
    }
    

    @Test
    void testValidateBookWithSpacesOnlyAuthor() {
        Book book = new Book("Java Programming", "   ", "978-1234567890", 5);
        String result = bookService.validateBook(book);
        
        assertNotNull(result);
        assertEquals("Book author is required", result);
    }
    

    @Test
    void testValidateBookWithSpacesOnlyIsbn() {
        Book book = new Book("Java Programming", "John Smith", "   ", 5);
        String result = bookService.validateBook(book);
        
        assertNotNull(result);
        assertEquals("Book ISBN is required", result);
    }
    

    @Test
    void testValidateBookWithZeroStock() {
        Book book = new Book("Java Programming", "John Smith", "978-1234567890", 0);
        String result = bookService.validateBook(book);
        
        assertNull(result, "Zero stock should be valid");
    }
  
    @Test
    void testValidateBookWithLargeStock() {
        Book book = new Book("Java Programming", "John Smith", "978-1234567890", 1000);
        String result = bookService.validateBook(book);
        
        assertNull(result, "Large stock should be valid");
    }
    

    @Test
    void testValidateBookWithLongTitle() {
        String longTitle = "A Very Long Book Title That Exceeds Normal Length But Should Still Be Valid For Testing Purposes";
        Book book = new Book(longTitle, "John Smith", "978-1234567890", 5);
        String result = bookService.validateBook(book);
        
        assertNull(result, "Long title should be valid");
    }
    
 
    @Test
    void testValidateBookWithLongAuthorName() {
        String longAuthor = "A Very Long Author Name That Exceeds Normal Length But Should Still Be Valid For Testing Purposes";
        Book book = new Book("Java Programming", longAuthor, "978-1234567890", 5);
        String result = bookService.validateBook(book);
        
        assertNull(result, "Long author name should be valid");
    }

    @Test
    void testValidateBookWithExactMinimumIsbnLength() {
        Book book = new Book("Java Programming", "John Smith", "1234567890", 5);
        String result = bookService.validateBook(book);
        
        assertNull(result, "ISBN with exactly 10 characters should be valid");
    }
   
    @Test
    void testValidateBookWithSpecialCharactersInIsbn() {
        Book book = new Book("Java Programming", "John Smith", "978-1-234-56789-0", 5);
        String result = bookService.validateBook(book);
        
        assertNull(result, "ISBN with special characters should be valid");
    }
}
