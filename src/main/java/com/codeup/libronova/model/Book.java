package com.codeup.libronova.model;

import java.time.LocalDateTime;

/**
 * Book model class representing a book entity in the library system
 */
public class Book {
    private int id;
    private String title;
    private String author;
    private String isbn;
    private int stock;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
    
    /**
     * Default constructor
     */
    public Book() {
    }
    
    /**
     * Constructor with basic book information
     */
    public Book(String title, String author, String isbn, int stock) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.stock = stock;
    }
  
    public Book(int id, String title, String author, String isbn, int stock, 
                LocalDateTime createdDate, LocalDateTime updatedDate) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.stock = stock;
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
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getAuthor() {
        return author;
    }
    
    public void setAuthor(String author) {
        this.author = author;
    }
    
    public String getIsbn() {
        return isbn;
    }
    
    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }
    
    public int getStock() {
        return stock;
    }
    
    public void setStock(int stock) {
        this.stock = stock;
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
    

    public boolean isAvailable() {
        return stock > 0;
    }
    

    public void loanBook() {
        if (stock > 0) {
            stock--;
        }
    }
    
  
    public void returnBook() {
        stock++;
    }
    
    @Override
    public String toString() {
        return "Book{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", isbn='" + isbn + '\'' +
                ", stock=" + stock +
                '}';
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Book book = (Book) obj;
        // If both books have IDs assigned, compare by ID
        if (id > 0 && book.id > 0) {
            return id == book.id;
        }
        // Otherwise, compare by ISBN (unique identifier)
        return isbn != null && isbn.equals(book.isbn);
    }
    
    @Override
    public int hashCode() {
        return isbn != null ? isbn.hashCode() : 0;
    }
}
