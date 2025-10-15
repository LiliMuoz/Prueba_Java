package com.codeup.libronova.service.impl;

import com.codeup.libronova.dao.BookDAO;
import com.codeup.libronova.model.Book;
import com.codeup.libronova.service.BookService;
import com.codeup.libronova.config.DatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

/**
 * Implementation of BookService interface
 * Handles business logic for book operations with transaction support
 */
public class BookServiceImpl implements BookService {
    private static final Logger logger = Logger.getLogger(BookServiceImpl.class.getName());
    private final BookDAO bookDAO;
    
    /**
     * Constructor with dependency injection
     */
    public BookServiceImpl(BookDAO bookDAO) {
        this.bookDAO = bookDAO;
    }
    
    /**
     * Default constructor
     */
    public BookServiceImpl() {
        this.bookDAO = new BookDAO();
    }
    
    @Override
    public boolean addBook(Book book) {
        Connection connection = null;
        
        try {
            // Validate book data
            String validationError = validateBook(book);
            if (validationError != null) {
                logger.warning("Book validation failed: " + validationError);
                return false;
            }
            
            // Check ISBN uniqueness
            if (!isIsbnUnique(book.getIsbn(), 0)) {
                logger.warning("ISBN already exists: " + book.getIsbn());
                return false;
            }
            
            connection = DatabaseConnection.getConnection();
            connection.setAutoCommit(false); // Start transaction
            
            int bookId = bookDAO.insert(book);
            
            if (bookId > 0) {
                connection.commit();
                logger.info("Book added successfully with ID: " + bookId);
                return true;
            } else {
                connection.rollback();
                logger.warning("Failed to add book");
                return false;
            }
            
        } catch (SQLException e) {
            DatabaseConnection.rollbackTransaction(connection);
            DatabaseConnection.logError("Add Book", e.getMessage());
            return false;
        } finally {
            DatabaseConnection.closeConnection(connection);
        }
    }
    
    @Override
    public Book findBookById(int id) {
        try {
            return bookDAO.findById(id);
        } catch (SQLException e) {
            DatabaseConnection.logError("Find Book by ID", e.getMessage());
            return null;
        }
    }
    
    @Override
    public Book findBookByIsbn(String isbn) {
        try {
            return bookDAO.findByIsbn(isbn);
        } catch (SQLException e) {
            DatabaseConnection.logError("Find Book by ISBN", e.getMessage());
            return null;
        }
    }
    
    @Override
    public List<Book> getAllBooks() {
        try {
            return bookDAO.findAll();
        } catch (SQLException e) {
            DatabaseConnection.logError("Get All Books", e.getMessage());
            return null;
        }
    }
    
    @Override
    public List<Book> findBooksByTitle(String title) {
        try {
            return bookDAO.findByTitle(title);
        } catch (SQLException e) {
            DatabaseConnection.logError("Find Books by Title", e.getMessage());
            return null;
        }
    }
    
    @Override
    public List<Book> findBooksByAuthor(String author) {
        try {
            return bookDAO.findByAuthor(author);
        } catch (SQLException e) {
            DatabaseConnection.logError("Find Books by Author", e.getMessage());
            return null;
        }
    }
    
    @Override
    public List<Book> findBooksByTitleAndAuthor(String title, String author) {
        try {
            return bookDAO.findByTitleAndAuthor(title, author);
        } catch (SQLException e) {
            DatabaseConnection.logError("Find Books by Title and Author", e.getMessage());
            return null;
        }
    }
    
    @Override
    public List<Book> searchBooks(String keyword) {
        try {
            return bookDAO.searchBooks(keyword);
        } catch (SQLException e) {
            DatabaseConnection.logError("Search Books", e.getMessage());
            return null;
        }
    }
    
    @Override
    public boolean updateBook(Book book) {
        Connection connection = null;
        
        try {
            // Validate book data
            String validationError = validateBook(book);
            if (validationError != null) {
                logger.warning("Book validation failed: " + validationError);
                return false;
            }
            
            // Check ISBN uniqueness (excluding current book)
            if (!isIsbnUnique(book.getIsbn(), book.getId())) {
                logger.warning("ISBN already exists: " + book.getIsbn());
                return false;
            }
            
            connection = DatabaseConnection.getConnection();
            connection.setAutoCommit(false); // Start transaction
            
            boolean success = bookDAO.update(book);
            
            if (success) {
                connection.commit();
                logger.info("Book updated successfully");
                return true;
            } else {
                connection.rollback();
                logger.warning("Failed to update book");
                return false;
            }
            
        } catch (SQLException e) {
            DatabaseConnection.rollbackTransaction(connection);
            DatabaseConnection.logError("Update Book", e.getMessage());
            return false;
        } finally {
            DatabaseConnection.closeConnection(connection);
        }
    }
    
    @Override
    public boolean deleteBook(int id) {
        Connection connection = null;
        
        try {
            connection = DatabaseConnection.getConnection();
            connection.setAutoCommit(false); // Start transaction
            
            boolean success = bookDAO.delete(id);
            
            if (success) {
                connection.commit();
                logger.info("Book deleted successfully");
                return true;
            } else {
                connection.rollback();
                logger.warning("Failed to delete book");
                return false;
            }
            
        } catch (SQLException e) {
            DatabaseConnection.rollbackTransaction(connection);
            DatabaseConnection.logError("Delete Book", e.getMessage());
            return false;
        } finally {
            DatabaseConnection.closeConnection(connection);
        }
    }
    
    @Override
    public List<Book> getAvailableBooks() {
        try {
            return bookDAO.findAvailableBooks();
        } catch (SQLException e) {
            DatabaseConnection.logError("Get Available Books", e.getMessage());
            return null;
        }
    }
    
    @Override
    public boolean isIsbnUnique(String isbn, int excludeId) {
        try {
            return !bookDAO.isbnExists(isbn, excludeId);
        } catch (SQLException e) {
            DatabaseConnection.logError("Check ISBN Uniqueness", e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean updateStock(int bookId, int newStock) {
        Connection connection = null;
        
        try {
            if (newStock < 0) {
                logger.warning("Stock cannot be negative");
                return false;
            }
            
            connection = DatabaseConnection.getConnection();
            connection.setAutoCommit(false); // Start transaction
            
            boolean success = bookDAO.updateStock(bookId, newStock);
            
            if (success) {
                connection.commit();
                logger.info("Book stock updated successfully");
                return true;
            } else {
                connection.rollback();
                logger.warning("Failed to update book stock");
                return false;
            }
            
        } catch (SQLException e) {
            DatabaseConnection.rollbackTransaction(connection);
            DatabaseConnection.logError("Update Book Stock", e.getMessage());
            return false;
        } finally {
            DatabaseConnection.closeConnection(connection);
        }
    }
    
    @Override
    public String validateBook(Book book) {
        if (book == null) {
            return "Book cannot be null";
        }
        
        if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
            return "Book title is required";
        }
        
        if (book.getAuthor() == null || book.getAuthor().trim().isEmpty()) {
            return "Book author is required";
        }
        
        if (book.getIsbn() == null || book.getIsbn().trim().isEmpty()) {
            return "Book ISBN is required";
        }
        
        if (book.getIsbn().length() < 10) {
            return "ISBN must be at least 10 characters long";
        }
        
        if (book.getStock() < 0) {
            return "Stock cannot be negative";
        }
        
        return null; // Book is valid
    }
}
