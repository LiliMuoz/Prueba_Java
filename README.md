# LibroNova - Library Management System

## Overview

LibroNova is a desktop application for managing a library system built with Java SE. It provides comprehensive functionality for managing books, members, loans, and user authentication with a clean graphical interface using JOptionPane.

## Features

- **Book Management**: Add, search, update, and delete books
- **Member Management**: Manage library members and their information
- **Loan Management**: Handle book loans and returns with automatic fine calculation
- **User Authentication**: Secure login system with role-based access (Admin, Librarian, User)
- **Reports**: Generate various reports including overdue loans and available books
- **Database Integration**: Full MySQL database integration with JDBC
- **Transaction Support**: Database operations with proper transaction management
- **Logging**: Comprehensive logging system for operations and errors

## System Requirements

- Java 17 or higher
- MySQL 8.0 or higher
- Maven 3.6 or higher

## Database Configuration

The application uses MySQL database with the following configuration:

- **Server**: localhost
- **Port**: 3306
- **Database**: libronova_db
- **Username**: lili
- **Password**: lili123

## Installation and Setup

### 1. Database Setup

1. Install MySQL server on your system
2. Create the database and tables by running the SQL script:
   ```bash
   mysql -u root -p < database_script.sql
   ```
   
   Or manually execute the script in MySQL Workbench or command line:
   ```sql
   SOURCE database_script.sql;
   ```

### 2. Project Setup

1. Clone or download the project
2. Ensure Java 17+ is installed
3. Ensure Maven is installed
4. Navigate to the project directory
5. Install dependencies:
   ```bash
   mvn clean install
   ```

### 3. Configuration

The application uses `config.properties` file for database configuration. Default settings are:

```properties
db.url=jdbc:mysql://localhost:3306/libronova_db
db.user=lili
db.password=lili123
db.driver=com.mysql.cj.jdbc.Driver
```

## Running the Application

### Using Maven

```bash
mvn exec:java -Dexec.mainClass="com.codeup.libronova.LibroNova"
```

### Using Java directly

```bash
mvn clean package
java -cp target/LibroNova-1.0-SNAPSHOT.jar com.codeup.libronova.LibroNova
```

### Using IDE

Run the main class: `com.codeup.libronova.LibroNova`

## Default Users

The application comes with pre-configured users:

- **Admin User**
  - Username: `admin`
  - Password: `admin123`
  - Role: ADMIN

- **Regular User**
  - Username: `user`
  - Password: `user123`
  - Role: USER

- **Librarian**
  - Username: `librarian`
  - Password: `lib123`
  - Role: LIBRARIAN

## Usage Guide

### 1. Login
- Start the application
- Enter your username and password
- Choose from available menu options based on your role

### 2. Book Management (Admin/Librarian only)
- **Add Book**: Enter book title, author, ISBN, and stock
- **Search Book**: Search by title, author, or ISBN
- **Update Book**: Modify existing book information
- **Delete Book**: Remove books from the system

### 3. Loan Management
- **Create Loan**: Register a new book loan
- **Return Book**: Process book returns with automatic fine calculation
- **View Active Loans**: See all current loans
- **View Overdue Loans**: Check for overdue books

### 4. Reports
- **Available Books**: List all books with stock > 0
- **Overdue Loans**: View loans past their due date
- **Statistics**: General system statistics

### 5. User Management
- **Change Password**: Update your account password
- **Logout**: Securely exit the application

## Project Structure

```
LibroNova/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── codeup/
│   │               └── libronova/
│   │                   ├── LibroNova.java          # Main application class
│   │                   ├── config/
│   │                   │   └── DatabaseConnection.java
│   │                   ├── model/                  # Data models
│   │                   │   ├── Book.java
│   │                   │   ├── Member.java
│   │                   │   ├── Loan.java
│   │                   │   └── User.java
│   │                   ├── dao/                    # Data Access Objects
│   │                   │   ├── BaseDAO.java
│   │                   │   ├── BookDAO.java
│   │                   │   ├── MemberDAO.java
│   │                   │   ├── UserDAO.java
│   │                   │   └── LoanDAO.java
│   │                   ├── service/                # Business logic
│   │                   │   ├── BookService.java
│   │                   │   ├── LoanService.java
│   │                   │   ├── AuthenticationService.java
│   │                   │   └── impl/
│   │                   │       ├── BookServiceImpl.java
│   │                   │       ├── LoanServiceImpl.java
│   │                   │       └── AuthenticationServiceImpl.java
│   │                   └── ui/                     # User interface
│   │                       └── LibraryUI.java
│   └── test/                    # Unit tests
│       └── java/
│           └── com/
│               └── codeup/
│                   └── libronova/
│                       ├── model/
│                       └── service/
├── config.properties            # Database configuration
├── database_script.sql          # Database setup script
├── pom.xml                      # Maven configuration
└── README.md                    # This file
```

## Database Schema

### Tables

1. **book**
   - id (INT, PRIMARY KEY, AUTO_INCREMENT)
   - title (VARCHAR(100), NOT NULL)
   - author (VARCHAR(100), NOT NULL)
   - isbn (VARCHAR(30), UNIQUE, NOT NULL)
   - stock (INT, NOT NULL)
   - created_date (TIMESTAMP)
   - updated_date (TIMESTAMP)

2. **member**
   - id (INT, PRIMARY KEY, AUTO_INCREMENT)
   - name (VARCHAR(100), NOT NULL)
   - email (VARCHAR(100), UNIQUE)
   - phone (VARCHAR(20))
   - active (BOOLEAN, DEFAULT TRUE)
   - created_date (TIMESTAMP)
   - updated_date (TIMESTAMP)

3. **user**
   - id (INT, PRIMARY KEY, AUTO_INCREMENT)
   - username (VARCHAR(50), UNIQUE, NOT NULL)
   - password (VARCHAR(100), NOT NULL)
   - role (VARCHAR(20), NOT NULL)
   - created_date (TIMESTAMP)
   - updated_date (TIMESTAMP)

4. **loan**
   - id (INT, PRIMARY KEY, AUTO_INCREMENT)
   - book_id (INT, NOT NULL, FOREIGN KEY)
   - member_id (INT, NOT NULL, FOREIGN KEY)
   - loan_date (DATE, NOT NULL)
   - return_date (DATE)
   - due_date (DATE, NOT NULL)
   - returned (BOOLEAN, DEFAULT FALSE)
   - fine_amount (DECIMAL(10,2), DEFAULT 0.00)
   - created_date (TIMESTAMP)
   - updated_date (TIMESTAMP)

## Running Tests

Execute unit tests using Maven:

```bash
mvn test
```

The test suite includes:
- Model validation tests
- Service layer business logic tests
- Data access object tests

## Error Handling

The application includes comprehensive error handling:
- Database connection errors
- Validation errors
- Business logic errors
- User input validation

All errors are logged to `app.log` file for debugging and monitoring.

## Logging

The application uses Java's built-in logging framework:
- Logs are written to `app.log` file
- Different log levels: INFO, WARNING, ERROR
- Automatic log rotation and file management

## Security Features

- Password-based authentication
- Role-based access control
- SQL injection prevention using PreparedStatement
- Input validation and sanitization
- Transaction rollback on errors

## Business Rules

### Loan Management
- Maximum 5 active loans per member
- Default loan period: 30 days
- Fine calculation: $1.00 per day overdue
- Automatic stock management

### Book Management
- Unique ISBN requirement
- Stock cannot be negative
- Automatic availability checking

### User Management
- Username uniqueness
- Password minimum length: 3 characters
- Role-based permissions

## Troubleshooting

### Common Issues

1. **Database Connection Error**
   - Verify MySQL is running
   - Check database credentials in config.properties
   - Ensure database exists and tables are created

2. **Login Issues**
   - Use default credentials provided
   - Check user table in database

3. **Permission Denied**
   - Ensure user has appropriate role
   - Admin/Librarian roles required for book management

### Log Files

Check `app.log` for detailed error information and system operations.

## Development

### Adding New Features

1. Create model classes in `model` package
2. Implement DAO classes extending `BaseDAO`
3. Create service interfaces and implementations
4. Add UI components in `ui` package
5. Write unit tests for new functionality

### Code Style

- Follow Java naming conventions
- Use English for code and comments
- Spanish for user-facing messages
- Include comprehensive comments
- Write unit tests for all business logic

## License

This project is created for educational purposes as part of a Java SE evaluation.

## Support

For technical support or questions about the application, refer to the documentation or contact the development team.

---

**LibroNova Library Management System v1.0.0**
*Built with Java SE, JDBC, JUnit, and MySQL*
