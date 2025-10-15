package com.codeup.libronova.service.impl;

import com.codeup.libronova.config.LoggerConfig;
import com.codeup.libronova.model.Book;
import com.codeup.libronova.model.Loan;
import com.codeup.libronova.service.ExportService;
import com.codeup.libronova.util.Constants;
import com.codeup.libronova.util.ValidationUtils;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Professional implementation of ExportService interface
 * Handles robust data export operations to CSV format with proper error handling
 */
public class ExportServiceImpl implements ExportService {
    
    private static final Logger LOGGER = LoggerConfig.getLogger(ExportServiceImpl.class);
    private static final String DEFAULT_EXPORT_DIR = System.getProperty("user.dir");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(Constants.DATETIME_FORMAT);
    
    // CSV Headers
    private static final String BOOKS_CSV_HEADER = "ID,Título,Autor,ISBN,Stock,Fecha de Creación";
    private static final String LOANS_CSV_HEADER = "ID Préstamo,ID Libro,ID Socio,Fecha Préstamo,Fecha Vencimiento,Días Vencido,Estado";
    
    @Override
    public boolean exportBooksToCSV(List<Book> books, String filePath) {
        // Validate input parameters
        if (books == null || books.isEmpty()) {
            LOGGER.warning("Export cancelled: No books provided");
            return false;
        }
        
        if (ValidationUtils.isNullOrEmpty(filePath)) {
            LOGGER.severe("Export failed: File path is null or empty");
            return false;
        }
        
        // Ensure parent directory exists
        File file = new File(filePath);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            if (!parentDir.mkdirs()) {
                LOGGER.severe("Failed to create directory: " + parentDir.getAbsolutePath());
                return false;
            }
        }
        
        // Export data
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(file, StandardCharsets.UTF_8))) {
            writer.write('\ufeff');
            
            // Write CSV header
            writer.write(BOOKS_CSV_HEADER);
            writer.newLine();
            
            // Write book data
            for (Book book : books) {
                String line = buildBookCsvLine(book);
                writer.write(line);
                writer.newLine();
            }
            
            writer.flush();
            LOGGER.info(String.format("Successfully exported %d books to %s", books.size(), filePath));
            return true;
            
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "IO Error exporting books to CSV: " + filePath, e);
            return false;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error exporting books to CSV", e);
            return false;
        }
    }
    
    private String buildBookCsvLine(Book book) {
        return String.format("\"%d\",\"%s\",\"%s\",\"%s\",\"%d\",\"%s\"",
            book.getId(),
            escapeCsvValue(book.getTitle()),
            escapeCsvValue(book.getAuthor()),
            escapeCsvValue(book.getIsbn()),
            book.getStock(),
            book.getCreatedDate() != null ? book.getCreatedDate().format(DATE_FORMATTER) : "N/A"
        );
    }
    
    @Override
    public boolean exportOverdueLoansToCSV(List<Loan> loans, String filePath) {
        // Validate input parameters
        if (loans == null || loans.isEmpty()) {
            LOGGER.warning("Export cancelled: No overdue loans provided");
            return false;
        }
        
        if (ValidationUtils.isNullOrEmpty(filePath)) {
            LOGGER.severe("Export failed: File path is null or empty");
            return false;
        }
        
        // Ensure parent directory exists
        File file = new File(filePath);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            if (!parentDir.mkdirs()) {
                LOGGER.severe("Failed to create directory: " + parentDir.getAbsolutePath());
                return false;
            }
        }
        
        // Export data
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(file, StandardCharsets.UTF_8))) {
            
       
            writer.write('\ufeff');
            
 
            writer.write(LOANS_CSV_HEADER);
            writer.newLine();
            
        
            for (Loan loan : loans) {
                String line = buildLoanCsvLine(loan);
                writer.write(line);
                writer.newLine();
            }
            
            writer.flush();
            LOGGER.info(String.format("Successfully exported %d overdue loans to %s", loans.size(), filePath));
            return true;
            
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "IO Error exporting overdue loans to CSV: " + filePath, e);
            return false;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error exporting overdue loans to CSV", e);
            return false;
        }
    }
    

    private String buildLoanCsvLine(Loan loan) {
        return String.format("\"%d\",\"%d\",\"%d\",\"%s\",\"%s\",\"%d\",\"%s\"",
            loan.getId(),
            loan.getBookId(),
            loan.getMemberId(),
            loan.getLoanDate().toString(),
            loan.getDueDate().toString(),
            loan.getDaysOverdue(),
            loan.isReturned() ? "Devuelto" : "Pendiente"
        );
    }
    
    @Override
    public String getDefaultExportDirectory() {
        return DEFAULT_EXPORT_DIR;
    }
 
    private String escapeCsvValue(String value) {
        if (value == null) {
            return "";
        }
        // Escape quotes by doubling them
        return value.replace("\"", "\"\"");
    }
}

