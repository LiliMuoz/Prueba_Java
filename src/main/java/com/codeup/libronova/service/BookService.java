package com.codeup.libronova.service;

import com.codeup.libronova.model.Book;
import java.util.List;

/**
 * Service interface for Book operations
 * Defines business logic for book management
 */
public interface BookService {
    
    boolean addBook(Book book);
    
    Book findBookById(int id);
    
    Book findBookByIsbn(String isbn);
    
    List<Book> getAllBooks();
    
    List<Book> findBooksByTitle(String title);
    
    List<Book> findBooksByAuthor(String author);
    
    List<Book> findBooksByTitleAndAuthor(String title, String author);
    
    List<Book> searchBooks(String keyword);
    
    boolean updateBook(Book book);
    
    boolean deleteBook(int id);
    
    List<Book> getAvailableBooks();
   
    boolean isIsbnUnique(String isbn, int excludeId);

    boolean updateStock(int bookId, int newStock);
  
    String validateBook(Book book);
}
