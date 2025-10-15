package com.codeup.libronova.service;

import com.codeup.libronova.model.Book;
import com.codeup.libronova.model.Loan;
import java.util.List;

/**
 * Service interface for data export operations
 * Handles exporting data to various formats (CSV, etc.)
 */
public interface ExportService {
    
    boolean exportBooksToCSV(List<Book> books, String filePath);
  
    boolean exportOverdueLoansToCSV(List<Loan> loans, String filePath);

    String getDefaultExportDirectory();
}

