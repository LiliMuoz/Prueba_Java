package com.codeup.libronova.ui;

import com.codeup.libronova.service.AuthenticationService;
import com.codeup.libronova.service.BookService;
import com.codeup.libronova.service.LoanService;
import com.codeup.libronova.service.MemberService;
import com.codeup.libronova.service.ExportService;
import com.codeup.libronova.service.impl.AuthenticationServiceImpl;
import com.codeup.libronova.service.impl.BookServiceImpl;
import com.codeup.libronova.service.impl.LoanServiceImpl;
import com.codeup.libronova.service.impl.MemberServiceImpl;
import com.codeup.libronova.service.impl.ExportServiceImpl;
import com.codeup.libronova.model.User;
import com.codeup.libronova.model.Member;
import com.codeup.libronova.config.LoggerConfig;
import com.codeup.libronova.util.Constants;
import com.codeup.libronova.util.FileChooserUtil;

import javax.swing.*;
import java.io.File;
import java.time.LocalDate;
import java.util.logging.Logger;

/**
 * Main UI class for LibroNova Library Management System
 * Provides user interface using JOptionPane dialogs
 */
public class LibraryUI {
    
    private AuthenticationService authService;
    private BookService bookService;
    private LoanService loanService;
    private MemberService memberService;
    private ExportService exportService;
    private User currentUser;
    private static final Logger LOGGER = LoggerConfig.getLogger(LibraryUI.class);
    
    /**
     * Constructor - initialize services
     */
    public LibraryUI() {
        this.authService = new AuthenticationServiceImpl();
        this.bookService = new BookServiceImpl();
        this.loanService = new LoanServiceImpl();
        this.memberService = new MemberServiceImpl();
        this.exportService = new ExportServiceImpl();
        LOGGER.info("LibraryUI initialized");
    }
    
    /**
     * Start the application
     */
    public void start() {
        while (!authService.isLoggedIn()) {
            if (!showAuthenticationDialog()) {
                int choice = JOptionPane.showConfirmDialog(null, 
                    "¿Desea salir de la aplicación?",
                    "Confirmar Salida",
                    JOptionPane.YES_NO_OPTION);
                
                if (choice == JOptionPane.YES_OPTION) {
                    return;
                }
            }
        }
        
        currentUser = authService.getCurrentUser();
        showMainMenu();
    }
    
    /**
     * Show authentication options (Login or Register)
     */
    private boolean showAuthenticationDialog() {
        String[] options = {
            "Iniciar Sesión",
            "Registrarse",
            "Salir"
        };
        
        int choice = JOptionPane.showOptionDialog(null,
            "Bienvenido a LibroNova - Sistema de Gestión de Biblioteca\n\n" +
            "Seleccione una opción:",
            "LibroNova - Autenticación",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null,
            options,
            options[0]);
        
        switch (choice) {
            case 0: // Iniciar Sesión
                return showLoginDialog();
            case 1: // Registrarse
                return showRegistrationDialog();
            case 2: // Salir
            default:
                return false;
        }
    }
    /**
     * Show login dialog
     */
    private boolean showLoginDialog() {
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        
        Object[] fields = {
            "Usuario:", usernameField,
            "Contraseña:", passwordField
        };
        
        int option = JOptionPane.showConfirmDialog(null,
            fields,
            "Iniciar Sesión",
            JOptionPane.OK_CANCEL_OPTION);
        
        if (option == JOptionPane.OK_OPTION) {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                    "Por favor ingrese usuario y contraseña.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return false;
            }
            
            User user = authService.login(username, password);
            if (user != null) {
                return true;
            } else {
                JOptionPane.showMessageDialog(null,
                    "Usuario o contraseña incorrectos.",
                    "Error de Login",
                    JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }
        
        return false;
    }
    
    /**
     * Show registration dialog for new users
     * All new users are registered with USER role by default
     * Only administrators can change roles
     */
    private boolean showRegistrationDialog() {
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JPasswordField confirmPasswordField = new JPasswordField();
        JTextField fullNameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();
        
        Object[] fields = {
            new javax.swing.JLabel("<html><b>Información de Cuenta:</b></html>"),
            "Usuario (sin espacios):", usernameField,
            "Contraseña:", passwordField,
            "Confirmar Contraseña:", confirmPasswordField,
            new javax.swing.JLabel(" "),
            new javax.swing.JLabel("<html><b>Información Personal:</b></html>"),
            "Nombre Completo:", fullNameField,
            "Correo Electrónico:", emailField,
            "Teléfono:", phoneField,
            new javax.swing.JLabel(" "),
            new javax.swing.JLabel("<html><i>Nota: Todos los nuevos usuarios se registran con rol USER</i></html>")
        };
        
        int option = JOptionPane.showConfirmDialog(null,
            fields,
            "Registrarse - Crear Nueva Cuenta",
            JOptionPane.OK_CANCEL_OPTION);
        
        if (option == JOptionPane.OK_OPTION) {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());
            String fullName = fullNameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            
            // Validaciones
            if (username.isEmpty() || password.isEmpty() || fullName.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                    "Por favor complete todos los campos obligatorios.\n" +
                    "(Usuario, Contraseña, Nombre Completo y Correo Electrónico)",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return false;
            }
            
            if (username.length() < 3) {
                JOptionPane.showMessageDialog(null,
                    "El nombre de usuario debe tener al menos 3 caracteres.",
                    "Error de Validación",
                    JOptionPane.ERROR_MESSAGE);
                return false;
            }
            
            if (password.length() < 6) {
                JOptionPane.showMessageDialog(null,
                    "La contraseña debe tener al menos 6 caracteres.",
                    "Error de Validación",
                    JOptionPane.ERROR_MESSAGE);
                return false;
            }
            
            if (!password.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(null,
                    "Las contraseñas no coinciden.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return false;
            }
            
            // Intentar crear el usuario con rol USER por defecto y su perfil de socio
            // Solo los administradores pueden cambiar roles después
            if (authService.createUserWithMember(username, password, "USER", fullName, email, phone)) {
                JOptionPane.showMessageDialog(null,
                    "¡Cuenta creada exitosamente!\n\n" +
                    "Usuario: " + username + "\n" +
                    "Nombre: " + fullName + "\n" +
                    "Email: " + email + "\n" +
                    "Rol: USER\n\n" +
                    "Si necesita permisos adicionales, contacte a un administrador.",
                    "Registro Exitoso",
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Automáticamente iniciar sesión después del registro
                User user = authService.login(username, password);
                return user != null;
            } else {
                // Obtener el mensaje de error específico del servicio
                String errorMessage = authService.getLastError();
                if (errorMessage == null || errorMessage.isEmpty()) {
                    errorMessage = "No se pudo crear la cuenta. Intente nuevamente.";
                }
                
                JOptionPane.showMessageDialog(null,
                    "Error al crear la cuenta:\n\n" + errorMessage,
                    "Error de Registro",
                    JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }
        
        return false;
    }
    

    private void showMainMenu() {
        while (authService.isLoggedIn()) {
            // Build menu options based on user role
            // ADMIN: Full access
            // LIBRARIAN: Books, Loans, Catalog, Reports
            // USER: Only Catalog
            
            java.util.List<String> optionsList = new java.util.ArrayList<>();
            java.util.Map<Integer, String> indexToAction = new java.util.HashMap<>();
            int currentIndex = 0;
            
            // Gestión de Libros (ADMIN y LIBRARIAN)
            if (currentUser.isAdmin() || currentUser.isLibrarian()) {
                optionsList.add("Gestión de Libros");
                indexToAction.put(currentIndex++, "BOOKS");
            }
            
            // Gestión de Préstamos (TODOS - pero con diferentes permisos)
            if (currentUser.isAdmin() || currentUser.isLibrarian()) {
                optionsList.add("Gestión de Préstamos");
                indexToAction.put(currentIndex++, "LOANS");
            } else if (currentUser.isUser()) {
                // Para usuarios normales: "Mis Préstamos"
                optionsList.add("Mis Préstamos");
                indexToAction.put(currentIndex++, "LOANS");
            }
            
            // Ver Catálogo (TODOS)
            optionsList.add("Ver Catálogo");
            indexToAction.put(currentIndex++, "CATALOG");
            
            // Gestión de Socios (SOLO ADMIN)
            if (currentUser.isAdmin()) {
                optionsList.add("Gestión de Socios");
                indexToAction.put(currentIndex++, "MEMBERS");
            }
            
            // Reportes (ADMIN y LIBRARIAN)
            if (currentUser.isAdmin() || currentUser.isLibrarian()) {
                optionsList.add("Reportes");
                indexToAction.put(currentIndex++, "REPORTS");
            }
            
            // Gestión de Usuarios (SOLO ADMIN)
            if (currentUser.isAdmin()) {
                optionsList.add("Gestión de Usuarios");
                indexToAction.put(currentIndex++, "USERS");
            }
            
            // Mi Perfil (TODOS) - Ver y editar información personal
            optionsList.add("Mi Perfil");
            indexToAction.put(currentIndex++, "PROFILE");
            
            // Cerrar Sesión (TODOS)
            optionsList.add("Cerrar Sesión");
            indexToAction.put(currentIndex++, "LOGOUT");
            
            String[] options = optionsList.toArray(new String[0]);
            
            int choice = JOptionPane.showOptionDialog(null,
                "Seleccione una opción:",
                "Menú Principal - " + currentUser.getUsername() + " (" + currentUser.getRole() + ")",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]);
            
            if (choice < 0) {
                return;
            }
            
            String action = indexToAction.get(choice);
            if (action == null) {
                return;
            }
            
            switch (action) {
                case "BOOKS":
                    showBookManagementMenu();
                    break;
                    
                case "LOANS":
                    showLoanManagementMenu();
                    break;
                    
                case "MEMBERS":
                    showMemberManagementMenu();
                    break;
                    
                case "CATALOG":
                    showCatalog();
                    break;
                    
                case "REPORTS":
                    showReportsMenu();
                    break;
                    
                case "USERS":
                    showUserManagementMenu();
                    break;
                    
                case "PROFILE":
                    showProfileMenu();
                    break;
                    
                case "LOGOUT":
                    if (authService.logout()) {
                        JOptionPane.showMessageDialog(null,
                            "Sesión cerrada correctamente.",
                            "Logout",
                            JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }
                    break;
                    
                default:
                    return;
            }
        }
    }
    
    private void showBookManagementMenu() {
        // Only ADMIN and LIBRARIAN can access this menu
        if (!currentUser.isAdmin() && !currentUser.isLibrarian()) {
            JOptionPane.showMessageDialog(null,
                "No tiene permisos para acceder a esta función.",
                "Acceso Denegado",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String[] options = {
            "Agregar Libro",
            "Buscar Libro",
            "Actualizar Libro",
            "Eliminar Libro",
            "Volver al Menú Principal"
        };
        
        int choice = JOptionPane.showOptionDialog(null,
            "Gestión de Libros:",
            "Administración de Libros",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null,
            options,
            options[0]);
        
        switch (choice) {
            case 0: 
                showAddBookDialog();
                break;
                
            case 1:
                showSearchBookDialog();
                break;
                
            case 2: 
                showUpdateBookDialog();
                break;
                
            case 3: 
                showDeleteBookDialog();
                break;
        }
    }
    
   
    private void showAddBookDialog() {
        JTextField titleField = new JTextField();
        JTextField authorField = new JTextField();
        JTextField isbnField = new JTextField();
        JTextField stockField = new JTextField();
        
        Object[] fields = {
            "Título:", titleField,
            "Autor:", authorField,
            "ISBN:", isbnField,
            "Stock:", stockField
        };
        
        int option = JOptionPane.showConfirmDialog(null,
            fields,
            "Agregar Nuevo Libro",
            JOptionPane.OK_CANCEL_OPTION);
        
        if (option == JOptionPane.OK_OPTION) {
            try {
                String title = titleField.getText().trim();
                String author = authorField.getText().trim();
                String isbn = isbnField.getText().trim();
                int stock = Integer.parseInt(stockField.getText().trim());
                
                com.codeup.libronova.model.Book book = new com.codeup.libronova.model.Book(title, author, isbn, stock);
                
                if (bookService.addBook(book)) {
                    JOptionPane.showMessageDialog(null,
                        "Libro agregado exitosamente.",
                        "Éxito",
                        JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(null,
                        "Error al agregar el libro. Verifique los datos ingresados.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null,
                    "El stock debe ser un número válido.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
   
    private void showSearchBookDialog() {
        String[] searchOptions = {
            "Por Título",
            "Por Autor",
            "Por Título y Autor",
            "Búsqueda General",
            "Por ISBN",
            "Ver Todos",
            "Cancelar"
        };
        
        int choice = JOptionPane.showOptionDialog(null,
            "Seleccione el tipo de búsqueda:",
            "Búsqueda de Libros",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null,
            searchOptions,
            searchOptions[0]);
        
        java.util.List<com.codeup.libronova.model.Book> books = null;
        String searchType = "";
        
        switch (choice) {
            case 0: 
                String title = JOptionPane.showInputDialog("Ingrese el título a buscar:");
                if (title != null && !title.trim().isEmpty()) {
                    books = bookService.findBooksByTitle(title);
                    searchType = "Título: " + title;
                }
                break;
                
            case 1: 
                String author = JOptionPane.showInputDialog("Ingrese el autor a buscar:");
                if (author != null && !author.trim().isEmpty()) {
                    books = bookService.findBooksByAuthor(author);
                    searchType = "Autor: " + author;
                }
                break;
                
            case 2: 
                JTextField titleField = new JTextField();
                JTextField authorField = new JTextField();
                
                Object[] fields = {
                    "Título:", titleField,
                    "Autor:", authorField
                };
                
                int result = JOptionPane.showConfirmDialog(null, fields, 
                    "Buscar por Título y Autor", JOptionPane.OK_CANCEL_OPTION);
                
                if (result == JOptionPane.OK_OPTION) {
                    String searchTitle = titleField.getText().trim();
                    String searchAuthor = authorField.getText().trim();
                    
                    if (!searchTitle.isEmpty() && !searchAuthor.isEmpty()) {
                        books = bookService.findBooksByTitleAndAuthor(searchTitle, searchAuthor);
                        searchType = "Título: " + searchTitle + ", Autor: " + searchAuthor;
                    } else if (!searchTitle.isEmpty()) {
                        books = bookService.findBooksByTitle(searchTitle);
                        searchType = "Título: " + searchTitle;
                    } else if (!searchAuthor.isEmpty()) {
                        books = bookService.findBooksByAuthor(searchAuthor);
                        searchType = "Autor: " + searchAuthor;
                    }
                }
                break;
                
            case 3: 
                String keyword = JOptionPane.showInputDialog("Ingrese palabra clave (busca en título, autor e ISBN):");
                if (keyword != null && !keyword.trim().isEmpty()) {
                    books = bookService.searchBooks(keyword);
                    searchType = "Búsqueda general: " + keyword;
                }
                break;
                
            case 4:
                String isbn = JOptionPane.showInputDialog("Ingrese el ISBN a buscar:");
                if (isbn != null && !isbn.trim().isEmpty()) {
                    com.codeup.libronova.model.Book book = bookService.findBookByIsbn(isbn);
                    if (book != null) {
                        books = java.util.Arrays.asList(book);
                    }
                    searchType = "ISBN: " + isbn;
                }
                break;
                
            case 5: 
                books = bookService.getAllBooks();
                searchType = "Todos los libros";
                break;
        }
        
        if (books != null && !books.isEmpty()) {
            showBooksList(books, "Resultados de búsqueda - " + searchType);
        } else if (choice != 4) {
            JOptionPane.showMessageDialog(null,
                "No se encontraron libros con los criterios especificados.",
                "Sin Resultados",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
  
    private void showBooksList(java.util.List<com.codeup.libronova.model.Book> books, String title) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-5s %-30s %-25s %-15s %-5s\n", 
            "ID", "Título", "Autor", "ISBN", "Stock"));
        sb.append("-".repeat(85)).append("\n");
        
        for (com.codeup.libronova.model.Book book : books) {
            sb.append(String.format("%-5d %-30s %-25s %-15s %-5d\n",
                book.getId(),
                book.getTitle().length() > 30 ? book.getTitle().substring(0, 27) + "..." : book.getTitle(),
                book.getAuthor().length() > 25 ? book.getAuthor().substring(0, 22) + "..." : book.getAuthor(),
                book.getIsbn(),
                book.getStock()));
        }
        
        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setFont(new java.awt.Font("Courier New", java.awt.Font.PLAIN, 12));
        textArea.setEditable(false);
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new java.awt.Dimension(800, 400));
        
        JOptionPane.showMessageDialog(null,
            scrollPane,
            title,
            JOptionPane.INFORMATION_MESSAGE);
    }
    
  
    private void showLoanManagementMenu() {
        // Different menus based on user role
        if (currentUser.isUser()) {
            // Menu for regular users - only their own loans
            showUserLoansMenu();
        } else if (currentUser.isAdmin() || currentUser.isLibrarian()) {
            // Full menu for ADMIN and LIBRARIAN
            showAdminLibrarianLoansMenu();
        } else {
            JOptionPane.showMessageDialog(null,
                "No tiene permisos para acceder a esta función.",
                "Acceso Denegado",
                JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void showUserLoansMenu() {
        // Menu for regular users
        String[] options = {
            "Solicitar Préstamo",
            "Devolver mi Libro",
            "Ver Mis Préstamos Activos",
            "Volver al Menú Principal"
        };
        
        int choice = JOptionPane.showOptionDialog(null,
            "Mis Préstamos:",
            "Gestión de Mis Préstamos",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null,
            options,
            options[0]);
        
        switch (choice) {
            case 0: 
                showCreateLoanDialog();
                break;
                
            case 1:
                showReturnBookDialog();
                break;
                
            case 2: 
                showActiveLoans();
                break;
        }
    }
    
    private void showAdminLibrarianLoansMenu() {
        // Full menu for ADMIN and LIBRARIAN
        String[] options = {
            "Registrar Préstamo",
            "Devolver Libro",
            "Ver Préstamos Activos",
            "Ver Préstamos Vencidos",
            "Volver al Menú Principal"
        };
        
        int choice = JOptionPane.showOptionDialog(null,
            "Gestión de Préstamos:",
            "Administración de Préstamos",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null,
            options,
            options[0]);
        
        switch (choice) {
            case 0: 
                showCreateLoanDialog();
                break;
                
            case 1:
                showReturnBookDialog();
                break;
                
            case 2: 
                showActiveLoans();
                break;
                
            case 3:
                showOverdueLoans();
                break;
        }
    }
    

    private void showCreateLoanDialog() {
        // Paso 1: Buscar el libro por título y autor
        JTextField bookTitleField = new JTextField();
        JTextField bookAuthorField = new JTextField();
        
        Object[] bookSearchFields = {
            "Título del libro (o parte):", bookTitleField,
            "Autor del libro (o parte):", bookAuthorField
        };
        
        int searchOption = JOptionPane.showConfirmDialog(null, bookSearchFields, 
            "Buscar Libro para Préstamo", JOptionPane.OK_CANCEL_OPTION);
        
        if (searchOption != JOptionPane.OK_OPTION) {
            return;
        }
        
        String bookTitle = bookTitleField.getText().trim();
        String bookAuthor = bookAuthorField.getText().trim();
        
        if (bookTitle.isEmpty() && bookAuthor.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                "Debe ingresar al menos el título o el autor del libro.",
                "Datos Incompletos",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Buscar libros disponibles que coincidan
        java.util.List<com.codeup.libronova.model.Book> foundBooks;
        if (!bookTitle.isEmpty() && !bookAuthor.isEmpty()) {
            foundBooks = bookService.findBooksByTitleAndAuthor(bookTitle, bookAuthor);
        } else if (!bookTitle.isEmpty()) {
            foundBooks = bookService.findBooksByTitle(bookTitle);
        } else {
            foundBooks = bookService.findBooksByAuthor(bookAuthor);
        }
        
        // Filtrar solo libros disponibles (con stock > 0)
        if (foundBooks != null) {
            foundBooks = foundBooks.stream()
                .filter(b -> b.getStock() > 0)
                .collect(java.util.stream.Collectors.toList());
        }
        
        if (foundBooks == null || foundBooks.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                "No se encontraron libros disponibles con esos criterios de búsqueda.",
                "Sin Resultados",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // Si hay múltiples resultados, permitir seleccionar
        com.codeup.libronova.model.Book selectedBook = null;
        if (foundBooks.size() == 1) {
            selectedBook = foundBooks.get(0);
        } else {
            // Mostrar lista para selección
            String[] bookOptions = foundBooks.stream()
                .map(b -> b.getTitle() + " - " + b.getAuthor() + " (Stock: " + b.getStock() + ")")
                .toArray(String[]::new);
            
            int bookChoice = JOptionPane.showOptionDialog(null,
                "Se encontraron " + foundBooks.size() + " libros. Seleccione uno:",
                "Seleccionar Libro",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                bookOptions,
                bookOptions[0]);
            
            if (bookChoice >= 0) {
                selectedBook = foundBooks.get(bookChoice);
            }
        }
        
        if (selectedBook == null) {
            return;
        }
        
        // Confirmar libro seleccionado
        int confirmBook = JOptionPane.showConfirmDialog(null,
            "Libro seleccionado:\n\n" +
            "Título: " + selectedBook.getTitle() + "\n" +
            "Autor: " + selectedBook.getAuthor() + "\n" +
            "ISBN: " + selectedBook.getIsbn() + "\n" +
            "Stock disponible: " + selectedBook.getStock() + "\n\n" +
            "¿Continuar con este libro?",
            "Confirmar Libro",
            JOptionPane.YES_NO_OPTION);
        
        if (confirmBook != JOptionPane.YES_OPTION) {
            return;
        }
        
        // Paso 2: Buscar el socio por nombre, email o teléfono
        JTextField memberNameField = new JTextField();
        JTextField memberEmailField = new JTextField();
        JTextField memberPhoneField = new JTextField();
        
        Object[] memberSearchFields = {
            "Nombre del socio (o parte):", memberNameField,
            "Email del socio (o parte):", memberEmailField,
            "Teléfono del socio (o parte):", memberPhoneField
        };
        
        int memberSearchOption = JOptionPane.showConfirmDialog(null, memberSearchFields, 
            "Buscar Socio para Préstamo", JOptionPane.OK_CANCEL_OPTION);
        
        if (memberSearchOption != JOptionPane.OK_OPTION) {
            return;
        }
        
        String memberName = memberNameField.getText().trim();
        String memberEmail = memberEmailField.getText().trim();
        String memberPhone = memberPhoneField.getText().trim();
        
        if (memberName.isEmpty() && memberEmail.isEmpty() && memberPhone.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                "Debe ingresar al menos un criterio de búsqueda para el socio.",
                "Datos Incompletos",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Buscar socios activos que coincidan
        java.util.List<com.codeup.libronova.model.Member> foundMembers = null;
        
        if (!memberName.isEmpty() && !memberEmail.isEmpty()) {
            foundMembers = memberService.findMembersByNameAndEmail(memberName, memberEmail);
        } else if (!memberName.isEmpty()) {
            foundMembers = memberService.findMembersByName(memberName);
        } else if (!memberEmail.isEmpty()) {
            // Buscar por email exacto primero
            com.codeup.libronova.model.Member singleMember = memberService.findMemberByEmail(memberEmail);
            if (singleMember != null) {
                foundMembers = java.util.Arrays.asList(singleMember);
            } else {
                // Si no encuentra exacto, buscar en general
                foundMembers = memberService.searchMembers(memberEmail);
            }
        } else if (!memberPhone.isEmpty()) {
            foundMembers = memberService.findMembersByPhone(memberPhone);
        }
        
        // Filtrar solo socios activos
        if (foundMembers != null) {
            foundMembers = foundMembers.stream()
                .filter(com.codeup.libronova.model.Member::isActive)
                .collect(java.util.stream.Collectors.toList());
        }
        
        if (foundMembers == null || foundMembers.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                "No se encontraron socios activos con esos criterios de búsqueda.",
                "Sin Resultados",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // Si hay múltiples resultados, permitir seleccionar
        com.codeup.libronova.model.Member selectedMember = null;
        if (foundMembers.size() == 1) {
            selectedMember = foundMembers.get(0);
        } else {
            // Mostrar lista para selección
            String[] memberOptions = foundMembers.stream()
                .map(m -> m.getName() + " - " + m.getEmail() + " - Tel: " + m.getPhone())
                .toArray(String[]::new);
            
            int memberChoice = JOptionPane.showOptionDialog(null,
                "Se encontraron " + foundMembers.size() + " socios. Seleccione uno:",
                "Seleccionar Socio",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                memberOptions,
                memberOptions[0]);
            
            if (memberChoice >= 0) {
                selectedMember = foundMembers.get(memberChoice);
            }
        }
        
        if (selectedMember == null) {
            return;
        }
        
        // Confirmar socio seleccionado
        int confirmMember = JOptionPane.showConfirmDialog(null,
            "Socio seleccionado:\n\n" +
            "Nombre: " + selectedMember.getName() + "\n" +
            "Email: " + selectedMember.getEmail() + "\n" +
            "Teléfono: " + selectedMember.getPhone() + "\n\n" +
            "¿Continuar con este socio?",
            "Confirmar Socio",
            JOptionPane.YES_NO_OPTION);
        
        if (confirmMember != JOptionPane.YES_OPTION) {
            return;
        }
        
        // Paso 3: Solicitar días de préstamo
        String daysStr = JOptionPane.showInputDialog(null, 
            "Ingrese los días de préstamo:", "30");
        
        if (daysStr == null || daysStr.trim().isEmpty()) {
            return;
        }
        
        try {
            int days = Integer.parseInt(daysStr.trim());
            
            if (days <= 0) {
                JOptionPane.showMessageDialog(null,
                    "Los días deben ser un número positivo.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            LocalDate loanDate = LocalDate.now();
            LocalDate dueDate = loanDate.plusDays(days);
            
            if (loanService.createLoan(selectedBook.getId(), selectedMember.getId(), loanDate, dueDate)) {
                JOptionPane.showMessageDialog(null,
                    "Préstamo registrado exitosamente.\n\n" +
                    "Libro: " + selectedBook.getTitle() + "\n" +
                    "Autor: " + selectedBook.getAuthor() + "\n" +
                    "Socio: " + selectedMember.getName() + "\n" +
                    "Email: " + selectedMember.getEmail() + "\n" +
                    "Fecha de préstamo: " + loanDate + "\n" +
                    "Fecha de vencimiento: " + dueDate,
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null,
                    "Error al registrar el préstamo.\n" +
                    "Verifique que el libro tenga stock disponible.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null,
                "ERROR: Los días deben ser un número válido.",
                "Error de Formato",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    

    private void showCatalog() {
        java.util.List<com.codeup.libronova.model.Book> books = bookService.getAllBooks();
        if (books != null && !books.isEmpty()) {
            showBooksList(books, "Catálogo de Libros");
        } else {
            JOptionPane.showMessageDialog(null,
                "No hay libros en el catálogo.",
                "Catálogo Vacío",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showReportsMenu() {
        // Only ADMIN and LIBRARIAN can access this menu
        if (!currentUser.isAdmin() && !currentUser.isLibrarian()) {
            JOptionPane.showMessageDialog(null,
                "No tiene permisos para acceder a esta función.",
                "Acceso Denegado",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String[] options = {
            "Libros Disponibles",
            "Préstamos Vencidos",
            "Estadísticas Generales",
            "Exportar Catálogo de Libros a CSV",
            "Exportar Préstamos Vencidos a CSV",
            "Volver al Menú Principal"
        };
        
        int choice = JOptionPane.showOptionDialog(null,
            "Reportes:",
            "Reportes del Sistema",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null,
            options,
            options[0]);
        
        switch (choice) {
            case 0: 
                java.util.List<com.codeup.libronova.model.Book> availableBooks = bookService.getAvailableBooks();
                if (availableBooks != null && !availableBooks.isEmpty()) {
                    showBooksList(availableBooks, "Libros Disponibles");
                } else {
                    JOptionPane.showMessageDialog(null,
                        "No hay libros disponibles actualmente.",
                        "Sin Libros Disponibles",
                        JOptionPane.INFORMATION_MESSAGE);
                }
                break;
                
            case 1: 
                showOverdueLoans();
                break;
                
            case 2: 
                showGeneralStatistics();
                break;
                
            case 3:
                exportBooksToCSV();
                break;
                
            case 4:
                exportOverdueLoansToCSV();
                break;
        }
    }

    private void showOverdueLoans() {
        java.util.List<com.codeup.libronova.model.Loan> overdueLoans = loanService.getOverdueLoans();
        if (overdueLoans != null && !overdueLoans.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("%-5s %-5s %-5s %-12s %-12s %-12s\n", 
                "ID", "Libro", "Socio", "Préstamo", "Vencimiento", "Días Vencido"));
            sb.append("-".repeat(70)).append("\n");
            
            for (com.codeup.libronova.model.Loan loan : overdueLoans) {
                long daysOverdue = loan.getDaysOverdue();
                sb.append(String.format("%-5d %-5d %-5d %-12s %-12s %-12d\n",
                    loan.getId(),
                    loan.getBookId(),
                    loan.getMemberId(),
                    loan.getLoanDate(),
                    loan.getDueDate(),
                    daysOverdue));
            }
            
            JTextArea textArea = new JTextArea(sb.toString());
            textArea.setFont(new java.awt.Font("Courier New", java.awt.Font.PLAIN, 12));
            textArea.setEditable(false);
            
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new java.awt.Dimension(700, 300));
            
            JOptionPane.showMessageDialog(null,
                scrollPane,
                "Préstamos Vencidos",
                JOptionPane.WARNING_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(null,
                "No hay préstamos vencidos.",
                "Sin Préstamos Vencidos",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
  
    private void showGeneralStatistics() {
        int[] loanStats = loanService.getLoanStatistics();
        java.util.List<com.codeup.libronova.model.Book> allBooks = bookService.getAllBooks();
        
        int totalBooks = allBooks != null ? allBooks.size() : 0;
        int totalLoans = loanStats[0];
        int activeLoans = loanStats[1];
        int overdueLoans = loanStats[2];
        
        String message = String.format(
            "ESTADÍSTICAS GENERALES\n\n" +
            "Total de Libros: %d\n" +
            "Total de Préstamos: %d\n" +
            "Préstamos Activos: %d\n" +
            "Préstamos Vencidos: %d\n\n" +
            "Libros Disponibles: %d",
            totalBooks,
            totalLoans,
            activeLoans,
            overdueLoans,
            totalBooks - activeLoans
        );
        
        JOptionPane.showMessageDialog(null,
            message,
            "Estadísticas del Sistema",
            JOptionPane.INFORMATION_MESSAGE);
    }
    

    private void showActiveLoans() {
        java.util.List<com.codeup.libronova.model.Loan> allLoans = loanService.getAllLoans();
        if (allLoans != null) {
            java.util.List<com.codeup.libronova.model.Loan> activeLoans = allLoans.stream()
                .filter(loan -> !loan.isReturned())
                .collect(java.util.stream.Collectors.toList());
            
            if (!activeLoans.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                sb.append(String.format("%-5s %-5s %-5s %-12s %-12s %-12s\n", 
                    "ID", "Libro", "Socio", "Préstamo", "Vencimiento", "Estado"));
                sb.append("-".repeat(70)).append("\n");
                
                for (com.codeup.libronova.model.Loan loan : activeLoans) {
                    String status = loan.isOverdue() ? "VENCIDO" : "ACTIVO";
                    sb.append(String.format("%-5d %-5d %-5d %-12s %-12s %-12s\n",
                        loan.getId(),
                        loan.getBookId(),
                        loan.getMemberId(),
                        loan.getLoanDate(),
                        loan.getDueDate(),
                        status));
                }
                
                JTextArea textArea = new JTextArea(sb.toString());
                textArea.setFont(new java.awt.Font("Courier New", java.awt.Font.PLAIN, 12));
                textArea.setEditable(false);
                
                JScrollPane scrollPane = new JScrollPane(textArea);
                scrollPane.setPreferredSize(new java.awt.Dimension(700, 300));
                
                JOptionPane.showMessageDialog(null,
                    scrollPane,
                    "Préstamos Activos",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null,
                    "No hay préstamos activos.",
                    "Sin Préstamos Activos",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
    
  
    private void showReturnBookDialog() {
        // Opción 1: Buscar por título y autor del libro
        // Opción 2: Ver todos los préstamos activos
        String[] options = {
            "Buscar por Título y Autor del Libro",
            "Ver Todos los Préstamos Activos",
            "Cancelar"
        };
        
        int choice = JOptionPane.showOptionDialog(null,
            "¿Cómo desea buscar el préstamo a devolver?",
            "Devolución de Libro",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]);
        
        java.util.List<com.codeup.libronova.model.Loan> activeLoans = null;
        
        if (choice == 0) {
            // Buscar por título y autor
            JTextField bookTitleField = new JTextField();
            JTextField bookAuthorField = new JTextField();
            
            Object[] bookSearchFields = {
                "Título del libro (o parte):", bookTitleField,
                "Autor del libro (o parte):", bookAuthorField
            };
            
            int searchOption = JOptionPane.showConfirmDialog(null, bookSearchFields, 
                "Buscar Libro Prestado", JOptionPane.OK_CANCEL_OPTION);
            
            if (searchOption != JOptionPane.OK_OPTION) {
                return;
            }
            
            String bookTitle = bookTitleField.getText().trim();
            String bookAuthor = bookAuthorField.getText().trim();
            
            if (bookTitle.isEmpty() && bookAuthor.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                    "Debe ingresar al menos el título o el autor del libro.",
                    "Datos Incompletos",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Buscar libros que coincidan
            java.util.List<com.codeup.libronova.model.Book> foundBooks;
            if (!bookTitle.isEmpty() && !bookAuthor.isEmpty()) {
                foundBooks = bookService.findBooksByTitleAndAuthor(bookTitle, bookAuthor);
            } else if (!bookTitle.isEmpty()) {
                foundBooks = bookService.findBooksByTitle(bookTitle);
            } else {
                foundBooks = bookService.findBooksByAuthor(bookAuthor);
            }
            
            if (foundBooks == null || foundBooks.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                    "No se encontraron libros con esos criterios.",
                    "Sin Resultados",
                    JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            // Obtener préstamos activos de los libros encontrados
            activeLoans = loanService.getActiveLoans();
            if (activeLoans != null) {
                java.util.Set<Integer> foundBookIds = foundBooks.stream()
                    .map(com.codeup.libronova.model.Book::getId)
                    .collect(java.util.stream.Collectors.toSet());
                
                activeLoans = activeLoans.stream()
                    .filter(loan -> foundBookIds.contains(loan.getBookId()))
                    .collect(java.util.stream.Collectors.toList());
            }
            
        } else if (choice == 1) {
            // Ver todos los préstamos activos
            activeLoans = loanService.getActiveLoans();
        } else {
            return; // Cancelar
        }
        
        if (activeLoans == null || activeLoans.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                "No hay préstamos activos para devolver.",
                "Sin Préstamos",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // Cargar información de libros y socios para mostrar
        for (com.codeup.libronova.model.Loan loan : activeLoans) {
            com.codeup.libronova.model.Book book = bookService.findBookById(loan.getBookId());
            com.codeup.libronova.model.Member member = memberService.findMemberById(loan.getMemberId());
            loan.setBook(book);
            loan.setMember(member);
        }
        
        // Mostrar opciones de préstamos
        String[] loanOptions = activeLoans.stream()
            .map(loan -> {
                String bookInfo = loan.getBook() != null ? 
                    loan.getBook().getTitle() + " - " + loan.getBook().getAuthor() : 
                    "Libro ID: " + loan.getBookId();
                String memberInfo = loan.getMember() != null ? 
                    loan.getMember().getName() : 
                    "Socio ID: " + loan.getMemberId();
                return bookInfo + " | Prestado a: " + memberInfo + " | Vence: " + loan.getDueDate();
            })
            .toArray(String[]::new);
        
        int loanChoice = JOptionPane.showOptionDialog(null,
            "Seleccione el préstamo a devolver:",
            "Seleccionar Préstamo",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            loanOptions,
            loanOptions[0]);
        
        if (loanChoice < 0) {
            return;
        }
        
        com.codeup.libronova.model.Loan selectedLoan = activeLoans.get(loanChoice);
        
        // Confirmar devolución
        int confirm = JOptionPane.showConfirmDialog(null,
            "¿Confirma la devolución de este préstamo?\n\n" +
            "Libro: " + (selectedLoan.getBook() != null ? selectedLoan.getBook().getTitle() : "Desconocido") + "\n" +
            "Socio: " + (selectedLoan.getMember() != null ? selectedLoan.getMember().getName() : "Desconocido") + "\n" +
            "Fecha de préstamo: " + selectedLoan.getLoanDate() + "\n" +
            "Fecha de vencimiento: " + selectedLoan.getDueDate() + "\n" +
            "Días de retraso: " + (selectedLoan.isOverdue() ? selectedLoan.getDaysOverdue() : "0") + "\n" +
            "Multa estimada: $" + selectedLoan.calculateFine(),
            "Confirmar Devolución",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            LocalDate returnDate = LocalDate.now();
            
            if (loanService.returnBook(selectedLoan.getId(), returnDate)) {
                JOptionPane.showMessageDialog(null,
                    "Libro devuelto exitosamente.\n\n" +
                    "Libro: " + (selectedLoan.getBook() != null ? selectedLoan.getBook().getTitle() : "Desconocido") + "\n" +
                    "Fecha de devolución: " + returnDate + "\n" +
                    "Multa aplicada: $" + selectedLoan.calculateFine(),
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null,
                    "Error al devolver el libro.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    

    private void showUpdateBookDialog() {
        String bookIdStr = JOptionPane.showInputDialog("Ingrese el ID del libro a actualizar:");
        
        if (bookIdStr != null && !bookIdStr.trim().isEmpty()) {
            try {
                int bookId = Integer.parseInt(bookIdStr.trim());
                com.codeup.libronova.model.Book book = bookService.findBookById(bookId);
                
                if (book != null) {
                    JTextField titleField = new JTextField(book.getTitle());
                    JTextField authorField = new JTextField(book.getAuthor());
                    JTextField isbnField = new JTextField(book.getIsbn());
                    JTextField stockField = new JTextField(String.valueOf(book.getStock()));
                    
                    Object[] fields = {
                        "Título:", titleField,
                        "Autor:", authorField,
                        "ISBN:", isbnField,
                        "Stock:", stockField
                    };
                    
                    int option = JOptionPane.showConfirmDialog(null,
                        fields,
                        "Actualizar Libro - ID: " + bookId,
                        JOptionPane.OK_CANCEL_OPTION);
                    
                    if (option == JOptionPane.OK_OPTION) {
                        book.setTitle(titleField.getText().trim());
                        book.setAuthor(authorField.getText().trim());
                        book.setIsbn(isbnField.getText().trim());
                        book.setStock(Integer.parseInt(stockField.getText().trim()));
                        
                        if (bookService.updateBook(book)) {
                            JOptionPane.showMessageDialog(null,
                                "Libro actualizado exitosamente.",
                                "Éxito",
                                JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(null,
                                "Error al actualizar el libro.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(null,
                        "Libro no encontrado con ID: " + bookId,
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null,
                    "El ID del libro debe ser un número válido.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
  
    private void showDeleteBookDialog() {
        String bookIdStr = JOptionPane.showInputDialog("Ingrese el ID del libro a eliminar:");
        
        if (bookIdStr != null && !bookIdStr.trim().isEmpty()) {
            try {
                int bookId = Integer.parseInt(bookIdStr.trim());
                
                int confirm = JOptionPane.showConfirmDialog(null,
                    "¿Está seguro de que desea eliminar el libro con ID " + bookId + "?",
                    "Confirmar Eliminación",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    if (bookService.deleteBook(bookId)) {
                        JOptionPane.showMessageDialog(null,
                            "Libro eliminado exitosamente.",
                            "Éxito",
                            JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(null,
                            "Error al eliminar el libro.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
                
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null,
                    "El ID del libro debe ser un número válido.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Show User Management Menu (Admin only)
     */
    private void showUserManagementMenu() {
        if (!currentUser.isAdmin()) {
            JOptionPane.showMessageDialog(null,
                "Solo los administradores pueden gestionar usuarios.",
                "Acceso Denegado",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String[] options = {
            "Listar Todos los Usuarios",
            "Cambiar Rol de Usuario",
            "Crear Usuario Manualmente",
            "Volver al Menú Principal"
        };
        
        int choice = JOptionPane.showOptionDialog(null,
            "Gestión de Usuarios:",
            "Administración de Usuarios",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null,
            options,
            options[0]);
        
        switch (choice) {
            case 0:
                showUsersList();
                break;
                
            case 1:
                showChangeUserRoleDialog();
                break;
                
            case 2:
                showCreateUserByAdminDialog();
                break;
        }
    }
    
    /**
     * Show list of all users in the system
     */
    private void showUsersList() {
        // This would need a UserService to list users
        // For now, show a message
        JOptionPane.showMessageDialog(null,
            "Funcionalidad de listar usuarios.\n\n" +
            "Para implementar completamente esta función,\n" +
            "necesitaríamos agregar métodos al UserDAO\n" +
            "para listar todos los usuarios.",
            "Lista de Usuarios",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Allow admin to change user roles
     */
    private void showChangeUserRoleDialog() {
        JTextField usernameField = new JTextField();
        String[] roles = {"USER", "LIBRARIAN", "ADMIN"};
        javax.swing.JComboBox<String> roleComboBox = new javax.swing.JComboBox<>(roles);
        
        Object[] fields = {
            "Usuario a modificar:", usernameField,
            "Nuevo rol:", roleComboBox
        };
        
        int option = JOptionPane.showConfirmDialog(null,
            fields,
            "Cambiar Rol de Usuario",
            JOptionPane.OK_CANCEL_OPTION);
        
        if (option == JOptionPane.OK_OPTION) {
            String username = usernameField.getText().trim();
            String newRole = (String) roleComboBox.getSelectedItem();
            
            if (username.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                    "Debe ingresar un nombre de usuario.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Prevenir que se modifique a sí mismo
            if (username.equals(currentUser.getUsername())) {
                JOptionPane.showMessageDialog(null,
                    "No puede modificar su propio rol.",
                    "Operación No Permitida",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Aquí necesitaríamos un método en AuthService para cambiar roles
            JOptionPane.showMessageDialog(null,
                "Funcionalidad de cambio de rol.\n\n" +
                "Usuario: " + username + "\n" +
                "Nuevo rol: " + newRole + "\n\n" +
                "Para implementar completamente esta función,\n" +
                "necesitamos agregar un método updateUserRole\n" +
                "en AuthenticationService.",
                "Cambio de Rol",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    /**
     * Allow admin to create users with any role
     */
    private void showCreateUserByAdminDialog() {
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JPasswordField confirmPasswordField = new JPasswordField();
        String[] roles = {"USER", "LIBRARIAN", "ADMIN"};
        javax.swing.JComboBox<String> roleComboBox = new javax.swing.JComboBox<>(roles);
        
        Object[] fields = {
            "Usuario:", usernameField,
            "Contraseña:", passwordField,
            "Confirmar Contraseña:", confirmPasswordField,
            "Rol:", roleComboBox,
            new javax.swing.JLabel("<html><i>Como administrador, puede asignar cualquier rol</i></html>")
        };
        
        int option = JOptionPane.showConfirmDialog(null,
            fields,
            "Crear Usuario (Admin)",
            JOptionPane.OK_CANCEL_OPTION);
        
        if (option == JOptionPane.OK_OPTION) {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());
            String role = (String) roleComboBox.getSelectedItem();
            
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                    "Por favor complete todos los campos.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (username.length() < 3) {
                JOptionPane.showMessageDialog(null,
                    "El nombre de usuario debe tener al menos 3 caracteres.",
                    "Error de Validación",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (password.length() < 6) {
                JOptionPane.showMessageDialog(null,
                    "La contraseña debe tener al menos 6 caracteres.",
                    "Error de Validación",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (!password.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(null,
                    "Las contraseñas no coinciden.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (authService.createUser(username, password, role)) {
                JOptionPane.showMessageDialog(null,
                    "¡Usuario creado exitosamente!\n\n" +
                    "Usuario: " + username + "\n" +
                    "Rol: " + role,
                    "Usuario Creado",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                // Obtener el mensaje de error específico del servicio
                String errorMessage = authService.getLastError();
                if (errorMessage == null || errorMessage.isEmpty()) {
                    errorMessage = "No se pudo crear el usuario. Intente nuevamente.";
                }
                
                JOptionPane.showMessageDialog(null,
                    "Error al crear el usuario:\n\n" + errorMessage,
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void showProfileMenu() {
        String[] options = {
            "Ver Mi Perfil",
            "Editar Mi Información Personal",
            "Cambiar Contraseña",
            "Volver al Menú Principal"
        };
        
        int choice = JOptionPane.showOptionDialog(null,
            "Mi Perfil:",
            "Gestión de Perfil - " + currentUser.getUsername(),
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null,
            options,
            options[0]);
        
        switch (choice) {
            case 0:
                showMyProfile();
                break;
                
            case 1:
                showEditProfileDialog();
                break;
                
            case 2:
                showChangePasswordDialog();
                break;
        }
    }
    
    private void showMyProfile() {
        if (currentUser.getMemberId() == null) {
            JOptionPane.showMessageDialog(null,
                "No hay información de perfil asociada a este usuario.",
                "Perfil No Encontrado",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            Member member = memberService.findMemberById(currentUser.getMemberId());
            if (member != null) {
                String profileInfo = 
                    "═══════════════════════════════════\n" +
                    "          MI PERFIL\n" +
                    "═══════════════════════════════════\n\n" +
                    "Usuario: " + currentUser.getUsername() + "\n" +
                    "Rol: " + currentUser.getRole() + "\n\n" +
                    "INFORMACIÓN PERSONAL:\n" +
                    "───────────────────────────────────\n" +
                    "Nombre Completo: " + member.getName() + "\n" +
                    "Correo Electrónico: " + member.getEmail() + "\n" +
                    "Teléfono: " + (member.getPhone() != null ? member.getPhone() : "No especificado") + "\n" +
                    "Estado: " + (member.isActive() ? "Activo" : "Inactivo") + "\n" +
                    "───────────────────────────────────\n";
                
                JOptionPane.showMessageDialog(null,
                    profileInfo,
                    "Mi Perfil",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null,
                    "No se pudo cargar la información del perfil.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                "Error al cargar el perfil: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showEditProfileDialog() {
        if (currentUser.getMemberId() == null) {
            JOptionPane.showMessageDialog(null,
                "No hay información de perfil asociada a este usuario.",
                "Perfil No Encontrado",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            Member member = memberService.findMemberById(currentUser.getMemberId());
            if (member == null) {
                JOptionPane.showMessageDialog(null,
                    "No se pudo cargar la información del perfil.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            JTextField nameField = new JTextField(member.getName());
            JTextField emailField = new JTextField(member.getEmail());
            JTextField phoneField = new JTextField(member.getPhone() != null ? member.getPhone() : "");
            
            Object[] fields = {
                "Nombre Completo:", nameField,
                "Correo Electrónico:", emailField,
                "Teléfono:", phoneField
            };
            
            int option = JOptionPane.showConfirmDialog(null,
                fields,
                "Editar Mi Información Personal",
                JOptionPane.OK_CANCEL_OPTION);
            
            if (option == JOptionPane.OK_OPTION) {
                String newName = nameField.getText().trim();
                String newEmail = emailField.getText().trim();
                String newPhone = phoneField.getText().trim();
                
                if (newName.isEmpty() || newEmail.isEmpty()) {
                    JOptionPane.showMessageDialog(null,
                        "El nombre y el correo electrónico son obligatorios.",
                        "Error de Validación",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Basic email validation
                if (!newEmail.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                    JOptionPane.showMessageDialog(null,
                        "El formato del correo electrónico no es válido.",
                        "Error de Validación",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                member.setName(newName);
                member.setEmail(newEmail);
                member.setPhone(newPhone.isEmpty() ? null : newPhone);
                
                if (memberService.updateMember(member)) {
                    JOptionPane.showMessageDialog(null,
                        "Perfil actualizado exitosamente.",
                        "Éxito",
                        JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(null,
                        "No se pudo actualizar el perfil.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                "Error al actualizar el perfil: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
 
    private void showChangePasswordDialog() {
        JPasswordField oldPasswordField = new JPasswordField();
        JPasswordField newPasswordField = new JPasswordField();
        JPasswordField confirmPasswordField = new JPasswordField();
        
        Object[] fields = {
            "Contraseña actual:", oldPasswordField,
            "Nueva contraseña:", newPasswordField,
            "Confirmar nueva contraseña:", confirmPasswordField
        };
        
        int option = JOptionPane.showConfirmDialog(null,
            fields,
            "Cambiar Contraseña",
            JOptionPane.OK_CANCEL_OPTION);
        
        if (option == JOptionPane.OK_OPTION) {
            String oldPassword = new String(oldPasswordField.getPassword());
            String newPassword = new String(newPasswordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());
            
            if (newPassword.equals(confirmPassword)) {
                if (authService.changePassword(currentUser.getId(), oldPassword, newPassword)) {
                    JOptionPane.showMessageDialog(null,
                        "Contraseña cambiada exitosamente.",
                        "Éxito",
                        JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(null,
                        "Error al cambiar la contraseña. Verifique la contraseña actual.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(null,
                    "Las contraseñas nuevas no coinciden.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    

    private void showMemberManagementMenu() {
        // Only ADMIN should access this menu
        if (!currentUser.isAdmin()) {
            JOptionPane.showMessageDialog(null,
                "Solo los administradores pueden gestionar socios.",
                "Acceso Denegado",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String[] options = {
            "Ver Todos los Socios",
            "Agregar Socio",
            "Buscar Socio",
            "Actualizar Socio",
            "Eliminar Socio",
            "Activar/Desactivar Socio",
            "Volver al Menú Principal"
        };
        
        int choice = JOptionPane.showOptionDialog(null,
            "Gestión de Socios (Solo Administradores):",
            "Administración de Socios",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null,
            options,
            options[0]);
        
        switch (choice) {
            case 0: // Ver Todos los Socios
                showAllMembers();
                break;
                
            case 1: // Agregar Socio
                showAddMemberDialog();
                break;
                
            case 2: // Buscar Socio
                showSearchMemberDialog();
                break;
                
            case 3: // Actualizar Socio
                showUpdateMemberDialog();
                break;
                
            case 4: // Eliminar Socio
                showDeleteMemberDialog();
                break;
                
            case 5: // Activar/Desactivar Socio
                showToggleMemberStatusDialog();
                break;
        }
    }

    private void showAllMembers() {
        java.util.List<com.codeup.libronova.model.Member> members = memberService.getAllMembers();
        if (members != null && !members.isEmpty()) {
            showMembersList(members, "Todos los Socios");
        } else {
            JOptionPane.showMessageDialog(null,
                "No hay socios registrados en el sistema.",
                "Sin Socios",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
 
    private void showAddMemberDialog() {
        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();
        
        Object[] fields = {
            "Nombre:", nameField,
            "Email:", emailField,
            "Teléfono:", phoneField
        };
        
        int option = JOptionPane.showConfirmDialog(null,
            fields,
            "Agregar Nuevo Socio",
            JOptionPane.OK_CANCEL_OPTION);
        
        if (option == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            
            if (name.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                    "Nombre y email son obligatorios.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            com.codeup.libronova.model.Member member = new com.codeup.libronova.model.Member(name, email, phone);
            
            if (memberService.addMember(member)) {
                JOptionPane.showMessageDialog(null,
                    "Socio agregado exitosamente.\nID: " + member.getId(),
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null,
                    "Error al agregar el socio. Verifique que el email no esté duplicado.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showSearchMemberDialog() {
        String[] searchOptions = {
            "Por Nombre",
            "Por Email",
            "Por Teléfono",
            "Búsqueda General",
            "Por Nombre y Email",
            "Ver Todos los Activos",
            "Cancelar"
        };
        
        int choice = JOptionPane.showOptionDialog(null,
            "Seleccione el tipo de búsqueda:",
            "Búsqueda de Socios",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null,
            searchOptions,
            searchOptions[0]);
        
        java.util.List<com.codeup.libronova.model.Member> members = null;
        String searchType = "";
        
        switch (choice) {
            case 0: // Por Nombre
                String name = JOptionPane.showInputDialog("Ingrese el nombre a buscar:");
                if (name != null && !name.trim().isEmpty()) {
                    members = memberService.findMembersByName(name);
                    searchType = "Nombre: " + name;
                }
                break;
                
            case 1: // Por Email
                String email = JOptionPane.showInputDialog("Ingrese el email a buscar:");
                if (email != null && !email.trim().isEmpty()) {
                    com.codeup.libronova.model.Member member = memberService.findMemberByEmail(email);
                    if (member != null) {
                        members = java.util.Arrays.asList(member);
                    } else {
                        // Si no encuentra exacto, buscar en general
                        members = memberService.searchMembers(email);
                    }
                    searchType = "Email: " + email;
                }
                break;
                
            case 2: // Por Teléfono
                String phone = JOptionPane.showInputDialog("Ingrese el teléfono a buscar:");
                if (phone != null && !phone.trim().isEmpty()) {
                    members = memberService.findMembersByPhone(phone);
                    searchType = "Teléfono: " + phone;
                }
                break;
                
            case 3: // Búsqueda General
                String keyword = JOptionPane.showInputDialog("Ingrese palabra clave (busca en nombre, email y teléfono):");
                if (keyword != null && !keyword.trim().isEmpty()) {
                    members = memberService.searchMembers(keyword);
                    searchType = "Búsqueda general: " + keyword;
                }
                break;
                
            case 4: // Por Nombre y Email
                JTextField nameField = new JTextField();
                JTextField emailField = new JTextField();
                
                Object[] fields = {
                    "Nombre:", nameField,
                    "Email:", emailField
                };
                
                int result = JOptionPane.showConfirmDialog(null, fields, 
                    "Buscar por Nombre y Email", JOptionPane.OK_CANCEL_OPTION);
                
                if (result == JOptionPane.OK_OPTION) {
                    String searchName = nameField.getText().trim();
                    String searchEmail = emailField.getText().trim();
                    
                    if (!searchName.isEmpty() && !searchEmail.isEmpty()) {
                        members = memberService.findMembersByNameAndEmail(searchName, searchEmail);
                        searchType = "Nombre: " + searchName + ", Email: " + searchEmail;
                    } else if (!searchName.isEmpty()) {
                        members = memberService.findMembersByName(searchName);
                        searchType = "Nombre: " + searchName;
                    } else if (!searchEmail.isEmpty()) {
                        com.codeup.libronova.model.Member singleMember = memberService.findMemberByEmail(searchEmail);
                        if (singleMember != null) {
                            members = java.util.Arrays.asList(singleMember);
                        }
                        searchType = "Email: " + searchEmail;
                    }
                }
                break;
                
            case 5: // Ver Activos
                members = memberService.getActiveMembers();
                searchType = "Socios Activos";
                break;
        }
        
        if (members != null && !members.isEmpty()) {
            showMembersList(members, "Resultados de búsqueda - " + searchType);
        } else if (choice != 6) {
            JOptionPane.showMessageDialog(null,
                "No se encontraron socios con los criterios especificados.",
                "Sin Resultados",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    

    private void showMembersList(java.util.List<com.codeup.libronova.model.Member> members, String title) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-5s %-30s %-35s %-15s %-10s\n", 
            "ID", "Nombre", "Email", "Teléfono", "Activo"));
        sb.append("-".repeat(100)).append("\n");
        
        for (com.codeup.libronova.model.Member member : members) {
            sb.append(String.format("%-5d %-30s %-35s %-15s %-10s\n",
                member.getId(),
                member.getName().length() > 30 ? member.getName().substring(0, 27) + "..." : member.getName(),
                member.getEmail().length() > 35 ? member.getEmail().substring(0, 32) + "..." : member.getEmail(),
                member.getPhone() != null ? member.getPhone() : "N/A",
                member.isActive() ? "Sí" : "No"));
        }
        
        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setFont(new java.awt.Font("Courier New", java.awt.Font.PLAIN, 12));
        textArea.setEditable(false);
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new java.awt.Dimension(900, 400));
        
        JOptionPane.showMessageDialog(null,
            scrollPane,
            title,
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showUpdateMemberDialog() {
        String memberIdStr = JOptionPane.showInputDialog("Ingrese el ID del socio a actualizar:");
        
        if (memberIdStr != null && !memberIdStr.trim().isEmpty()) {
            try {
                int memberId = Integer.parseInt(memberIdStr.trim());
                com.codeup.libronova.model.Member member = memberService.findMemberById(memberId);
                
                if (member != null) {
                    JTextField nameField = new JTextField(member.getName());
                    JTextField emailField = new JTextField(member.getEmail());
                    JTextField phoneField = new JTextField(member.getPhone() != null ? member.getPhone() : "");
                    
                    Object[] fields = {
                        "Nombre:", nameField,
                        "Email:", emailField,
                        "Teléfono:", phoneField
                    };
                    
                    int option = JOptionPane.showConfirmDialog(null,
                        fields,
                        "Actualizar Socio - ID: " + memberId,
                        JOptionPane.OK_CANCEL_OPTION);
                    
                    if (option == JOptionPane.OK_OPTION) {
                        member.setName(nameField.getText().trim());
                        member.setEmail(emailField.getText().trim());
                        member.setPhone(phoneField.getText().trim());
                        
                        if (memberService.updateMember(member)) {
                            JOptionPane.showMessageDialog(null,
                                "Socio actualizado exitosamente.",
                                "Éxito",
                                JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(null,
                                "Error al actualizar el socio. Verifique que el email no esté duplicado.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(null,
                        "Socio no encontrado con ID: " + memberId,
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null,
                    "El ID del socio debe ser un número válido.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
  
    private void showDeleteMemberDialog() {
        String memberIdStr = JOptionPane.showInputDialog("Ingrese el ID del socio a eliminar:");
        
        if (memberIdStr != null && !memberIdStr.trim().isEmpty()) {
            try {
                int memberId = Integer.parseInt(memberIdStr.trim());
                
                // Check if member has active loans
                int activeLoanCount = memberService.getMemberActiveLoanCount(memberId);
                if (activeLoanCount > 0) {
                    JOptionPane.showMessageDialog(null,
                        "No se puede eliminar el socio porque tiene " + activeLoanCount + " préstamo(s) activo(s).",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                int confirm = JOptionPane.showConfirmDialog(null,
                    "¿Está seguro de que desea eliminar el socio con ID " + memberId + "?",
                    "Confirmar Eliminación",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    if (memberService.deleteMember(memberId)) {
                        JOptionPane.showMessageDialog(null,
                            "Socio eliminado exitosamente.",
                            "Éxito",
                            JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(null,
                            "Error al eliminar el socio.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
                
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null,
                    "El ID del socio debe ser un número válido.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
 
    private void showToggleMemberStatusDialog() {
        String memberIdStr = JOptionPane.showInputDialog("Ingrese el ID del socio:");
        
        if (memberIdStr != null && !memberIdStr.trim().isEmpty()) {
            try {
                int memberId = Integer.parseInt(memberIdStr.trim());
                com.codeup.libronova.model.Member member = memberService.findMemberById(memberId);
                
                if (member != null) {
                    String currentStatus = member.isActive() ? "ACTIVO" : "INACTIVO";
                    String newStatus = member.isActive() ? "INACTIVO" : "ACTIVO";
                    
                    int confirm = JOptionPane.showConfirmDialog(null,
                        "Socio: " + member.getName() + "\n" +
                        "Estado actual: " + currentStatus + "\n\n" +
                        "¿Desea cambiar el estado a " + newStatus + "?",
                        "Cambiar Estado del Socio",
                        JOptionPane.YES_NO_OPTION);
                    
                    if (confirm == JOptionPane.YES_OPTION) {
                        boolean success;
                        if (member.isActive()) {
                            success = memberService.deactivateMember(memberId);
                        } else {
                            success = memberService.activateMember(memberId);
                        }
                        
                        if (success) {
                            JOptionPane.showMessageDialog(null,
                                "Estado del socio actualizado a " + newStatus + ".",
                                "Éxito",
                                JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(null,
                                "Error al cambiar el estado del socio.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(null,
                        "Socio no encontrado con ID: " + memberId,
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null,
                    "El ID del socio debe ser un número válido.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    

    private void exportBooksToCSV() {
        LOGGER.info("Starting export of books catalog to CSV");
        
        // Get books from service
        java.util.List<com.codeup.libronova.model.Book> books = bookService.getAllBooks();
        
        if (books == null || books.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                "No hay libros para exportar en el sistema.",
                Constants.MSG_INFO,
                JOptionPane.INFORMATION_MESSAGE);
            LOGGER.warning("Export cancelled: No books available");
            return;
        }
   
        File selectedFile = FileChooserUtil.showSaveCSVDialog(Constants.BOOKS_EXPORT_FILE);
        
        if (selectedFile == null) {
            LOGGER.info("Export cancelled by user");
            return;
        }
        
      
        if (selectedFile.exists()) {
            int confirm = JOptionPane.showConfirmDialog(null,
                "El archivo ya existe. ¿Desea reemplazarlo?",
                Constants.MSG_CONFIRM,
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (confirm != JOptionPane.YES_OPTION) {
                LOGGER.info("Export cancelled: User chose not to overwrite existing file");
                return;
            }
        }
        
  
        boolean success = exportService.exportBooksToCSV(books, selectedFile.getAbsolutePath());
        
        if (success) {
            int openFile = JOptionPane.showConfirmDialog(null,
                String.format(
                    "✓ Catálogo de libros exportado exitosamente\n\n" +
                    "Total de libros: %d\n" +
                    "Archivo: %s\n" +
                    "Tamaño: %.2f KB\n\n" +
                    "¿Desea abrir la carpeta donde se guardó el archivo?",
                    books.size(),
                    selectedFile.getName(),
                    selectedFile.length() / 1024.0
                ),
                "Exportación Exitosa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE);
            
            if (openFile == JOptionPane.YES_OPTION) {
                try {
                    java.awt.Desktop.getDesktop().open(selectedFile.getParentFile());
                } catch (Exception e) {
                    LOGGER.warning("Could not open file location: " + e.getMessage());
                }
            }
            
            LOGGER.info(String.format("Books catalog exported successfully: %d books to %s", 
                books.size(), selectedFile.getAbsolutePath()));
        } else {
            JOptionPane.showMessageDialog(null,
                "Error al exportar el catálogo de libros.\n\n" +
                "Posibles causas:\n" +
                "• No tiene permisos de escritura en la ubicación seleccionada\n" +
                "• El archivo está siendo usado por otro programa\n" +
                "• No hay espacio suficiente en el disco\n\n" +
                "Por favor, intente con otra ubicación.",
                "Error de Exportación",
                JOptionPane.ERROR_MESSAGE);
            LOGGER.severe("Failed to export books catalog to " + selectedFile.getAbsolutePath());
        }
    }
    
    
    private void exportOverdueLoansToCSV() {
        LOGGER.info("Starting export of overdue loans to CSV");
        
      
        java.util.List<com.codeup.libronova.model.Loan> overdueLoans = loanService.getOverdueLoans();
        
        if (overdueLoans == null || overdueLoans.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                "¡Excelente! No hay préstamos vencidos en este momento.\n\n" +
                "No hay datos para exportar.",
                Constants.MSG_INFO,
                JOptionPane.INFORMATION_MESSAGE);
            LOGGER.info("Export cancelled: No overdue loans available");
            return;
        }
        
        
        File selectedFile = FileChooserUtil.showSaveCSVDialog(Constants.OVERDUE_LOANS_EXPORT_FILE);
        
        if (selectedFile == null) {
            LOGGER.info("Export cancelled by user");
            return;
        }
        
     
        if (selectedFile.exists()) {
            int confirm = JOptionPane.showConfirmDialog(null,
                "El archivo ya existe. ¿Desea reemplazarlo?",
                Constants.MSG_CONFIRM,
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (confirm != JOptionPane.YES_OPTION) {
                LOGGER.info("Export cancelled: User chose not to overwrite existing file");
                return;
            }
        }
        
        
        boolean success = exportService.exportOverdueLoansToCSV(overdueLoans, selectedFile.getAbsolutePath());
        
        if (success) {
            int openFile = JOptionPane.showConfirmDialog(null,
                String.format(
                    "✓ Préstamos vencidos exportados exitosamente\n\n" +
                    "Total de préstamos vencidos: %d\n" +
                    "Archivo: %s\n" +
                    "Tamaño: %.2f KB\n\n" +
                    "¿Desea abrir la carpeta donde se guardó el archivo?",
                    overdueLoans.size(),
                    selectedFile.getName(),
                    selectedFile.length() / 1024.0
                ),
                "Exportación Exitosa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE);
            
            if (openFile == JOptionPane.YES_OPTION) {
                try {
                    java.awt.Desktop.getDesktop().open(selectedFile.getParentFile());
                } catch (Exception e) {
                    LOGGER.warning("Could not open file location: " + e.getMessage());
                }
            }
            
            LOGGER.info(String.format("Overdue loans exported successfully: %d loans to %s", 
                overdueLoans.size(), selectedFile.getAbsolutePath()));
        } else {
            JOptionPane.showMessageDialog(null,
                "Error al exportar los préstamos vencidos.\n\n" +
                "Posibles causas:\n" +
                "• No tiene permisos de escritura en la ubicación seleccionada\n" +
                "• El archivo está siendo usado por otro programa\n" +
                "• No hay espacio suficiente en el disco\n\n" +
                "Por favor, intente con otra ubicación.",
                "Error de Exportación",
                JOptionPane.ERROR_MESSAGE);
            LOGGER.severe("Failed to export overdue loans to " + selectedFile.getAbsolutePath());
        }
    }
}
