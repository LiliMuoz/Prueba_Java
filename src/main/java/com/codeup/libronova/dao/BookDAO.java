package com.codeup.libronova.dao;

import com.codeup.libronova.config.DatabaseConnection;
import com.codeup.libronova.model.Book;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Book entity
 * Handles all database operations related to books
 */
public class BookDAO extends BaseDAO {
    
    @Override
    protected Connection getConnection() throws SQLException {
        return DatabaseConnection.getConnection();
    }
    
    /**
     * Insert a new book into database
     */
    public int insert(Book book) throws SQLException {
        String sql = "INSERT INTO book (title, author, isbn, stock) VALUES (?, ?, ?, ?)";
        
        try {
            int generatedId = executeUpdateWithKeys(sql, 
                book.getTitle(), 
                book.getAuthor(), 
                book.getIsbn(), 
                book.getStock()
            );
            
            DatabaseConnection.logOperation("Insert Book", generatedId > 0);
            return generatedId;
            
        } catch (SQLException e) {
            DatabaseConnection.logError("Insert Book", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Find book by ID
     */
    public Book findById(int id) throws SQLException {
        String sql = "SELECT * FROM book WHERE id = ?";
        
        try (ResultSet resultSet = executeQuery(sql, id)) {
            if (resultSet.next()) {
                return mapResultSetToBook(resultSet);
            }
            return null;
        } catch (SQLException e) {
            DatabaseConnection.logError("Find Book by ID", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Find book by ISBN
     */
    public Book findByIsbn(String isbn) throws SQLException {
        String sql = "SELECT * FROM book WHERE isbn = ?";
        
        try (ResultSet resultSet = executeQuery(sql, isbn)) {
            if (resultSet.next()) {
                return mapResultSetToBook(resultSet);
            }
            return null;
        } catch (SQLException e) {
            DatabaseConnection.logError("Find Book by ISBN", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Get all books from database
     */
    public List<Book> findAll() throws SQLException {
        String sql = "SELECT * FROM book ORDER BY title";
        List<Book> books = new ArrayList<>();
        
        try (ResultSet resultSet = executeQuery(sql)) {
            while (resultSet.next()) {
                books.add(mapResultSetToBook(resultSet));
            }
            return books;
        } catch (SQLException e) {
            DatabaseConnection.logError("Find All Books", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Find books by title (partial match)
     */
    public List<Book> findByTitle(String title) throws SQLException {
        String sql = "SELECT * FROM book WHERE title LIKE ? ORDER BY title";
        List<Book> books = new ArrayList<>();
        
        try (ResultSet resultSet = executeQuery(sql, "%" + title + "%")) {
            while (resultSet.next()) {
                books.add(mapResultSetToBook(resultSet));
            }
            return books;
        } catch (SQLException e) {
            DatabaseConnection.logError("Find Books by Title", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Find books by author (partial match)
     */
    public List<Book> findByAuthor(String author) throws SQLException {
        String sql = "SELECT * FROM book WHERE author LIKE ? ORDER BY title";
        List<Book> books = new ArrayList<>();
        
        try (ResultSet resultSet = executeQuery(sql, "%" + author + "%")) {
            while (resultSet.next()) {
                books.add(mapResultSetToBook(resultSet));
            }
            return books;
        } catch (SQLException e) {
            DatabaseConnection.logError("Find Books by Author", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Find books by title and author (partial match on both)
     */
    public List<Book> findByTitleAndAuthor(String title, String author) throws SQLException {
        String sql = "SELECT * FROM book WHERE title LIKE ? AND author LIKE ? ORDER BY title";
        List<Book> books = new ArrayList<>();
        
        try (ResultSet resultSet = executeQuery(sql, "%" + title + "%", "%" + author + "%")) {
            while (resultSet.next()) {
                books.add(mapResultSetToBook(resultSet));
            }
            return books;
        } catch (SQLException e) {
            DatabaseConnection.logError("Find Books by Title and Author", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Search books by keyword (searches in title, author, and ISBN)
     */
    public List<Book> searchBooks(String keyword) throws SQLException {
        String sql = "SELECT * FROM book WHERE title LIKE ? OR author LIKE ? OR isbn LIKE ? ORDER BY title";
        List<Book> books = new ArrayList<>();
        String searchPattern = "%" + keyword + "%";
        
        try (ResultSet resultSet = executeQuery(sql, searchPattern, searchPattern, searchPattern)) {
            while (resultSet.next()) {
                books.add(mapResultSetToBook(resultSet));
            }
            return books;
        } catch (SQLException e) {
            DatabaseConnection.logError("Search Books", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Update book information
     */
    public boolean update(Book book) throws SQLException {
        String sql = "UPDATE book SET title = ?, author = ?, isbn = ?, stock = ? WHERE id = ?";
        
        try {
            int affectedRows = executeUpdate(sql, 
                book.getTitle(), 
                book.getAuthor(), 
                book.getIsbn(), 
                book.getStock(), 
                book.getId()
            );
            
            boolean success = affectedRows > 0;
            DatabaseConnection.logOperation("Update Book", success);
            return success;
            
        } catch (SQLException e) {
            DatabaseConnection.logError("Update Book", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Delete book by ID
     */
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM book WHERE id = ?";
        
        try {
            int affectedRows = executeUpdate(sql, id);
            boolean success = affectedRows > 0;
            DatabaseConnection.logOperation("Delete Book", success);
            return success;
            
        } catch (SQLException e) {
            DatabaseConnection.logError("Delete Book", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Update book stock
     */
    public boolean updateStock(int bookId, int newStock) throws SQLException {
        String sql = "UPDATE book SET stock = ? WHERE id = ?";
        
        try {
            int affectedRows = executeUpdate(sql, newStock, bookId);
            boolean success = affectedRows > 0;
            DatabaseConnection.logOperation("Update Book Stock", success);
            return success;
            
        } catch (SQLException e) {
            DatabaseConnection.logError("Update Book Stock", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Check if ISBN already exists
     */
    public boolean isbnExists(String isbn, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM book WHERE isbn = ? AND id != ?";
        
        try (ResultSet resultSet = executeQuery(sql, isbn, excludeId)) {
            if (resultSet.next()) {
                return resultSet.getInt(1) > 0;
            }
            return false;
        } catch (SQLException e) {
            DatabaseConnection.logError("Check ISBN Exists", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Get available books (stock > 0)
     */
    public List<Book> findAvailableBooks() throws SQLException {
        String sql = "SELECT * FROM book WHERE stock > 0 ORDER BY title";
        List<Book> books = new ArrayList<>();
        
        try (ResultSet resultSet = executeQuery(sql)) {
            while (resultSet.next()) {
                books.add(mapResultSetToBook(resultSet));
            }
            return books;
        } catch (SQLException e) {
            DatabaseConnection.logError("Find Available Books", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Map ResultSet to Book object
     */
    private Book mapResultSetToBook(ResultSet resultSet) throws SQLException {
        Book book = new Book();
        book.setId(resultSet.getInt("id"));
        book.setTitle(resultSet.getString("title"));
        book.setAuthor(resultSet.getString("author"));
        book.setIsbn(resultSet.getString("isbn"));
        book.setStock(resultSet.getInt("stock"));
        
        if (resultSet.getTimestamp("created_date") != null) {
            book.setCreatedDate(resultSet.getTimestamp("created_date").toLocalDateTime());
        }
        if (resultSet.getTimestamp("updated_date") != null) {
            book.setUpdatedDate(resultSet.getTimestamp("updated_date").toLocalDateTime());
        }
        
        return book;
    }
}
