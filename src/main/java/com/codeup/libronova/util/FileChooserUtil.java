package com.codeup.libronova.util;

import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;

/**
 * Utility class for file selection dialogs
 * Provides reusable file chooser functionality
 */
public final class FileChooserUtil {
    
    private FileChooserUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
    

    public static File showSaveCSVDialog(String defaultFileName) {
        JFileChooser fileChooser = new JFileChooser();
        

        fileChooser.setSelectedFile(new File(defaultFileName));

        FileNameExtensionFilter filter = new FileNameExtensionFilter(
            "Archivos CSV (*.csv)", "csv");
        fileChooser.setFileFilter(filter);
 
        fileChooser.setDialogTitle("Guardar archivo CSV");
        

        int userSelection = fileChooser.showSaveDialog(null);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            

            if (!fileToSave.getName().toLowerCase().endsWith(Constants.CSV_EXTENSION)) {
                fileToSave = new File(fileToSave.getAbsolutePath() + Constants.CSV_EXTENSION);
            }
            
            return fileToSave;
        }
        
        return null;
    }
}

