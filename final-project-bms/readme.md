# Banking Management System (BMS)

A multi-user desktop Banking Management System built with **Java**, **JavaFX (FXML)**, and **MySQL (JDBC)** for **CSCS 290-A: Intro to Java Programming** at Forman Christian College.

---

## Project Overview

The Banking Management System simulates core retail banking operations with persistent relational database storage. It provides separate role-based interfaces for **Administrators (Bank Tellers)** and **Customers**, enforcing banking business rules, input validation, and atomic fund transfers in the backend.

### Key Features
- **Role-Based Authentication:** Separate `ADMIN` and `CUSTOMER` login flows with session logout and customer password changes.
- **Customer Management (Admin):** Create, search, update, delete, and list customer profiles with optional login credential creation.
- **Account Management (Admin):** Open `SAVINGS` or `CHECKING` accounts with auto-generated unique account numbers (`ACC-XXXXXXXX`), view statuses, and freeze, close, or activate accounts.
- **Banking Operations:**
  - **Deposits & Withdrawals:** Validated against `ACTIVE` status, positive `BigDecimal` amounts, savings minimum balance (`500.00`), and checking overdraft limit (`1000.00`) + overdraft fee (`50.00`).
  - **Atomic Transfers:** Executed inside a JDBC transaction (`setAutoCommit(false)`, `SELECT ... FOR UPDATE`, `commit()`, and `rollback()`).
- **Statements:** Mini statement (latest 5 transactions) and full chronological transaction history with running balances retrieved from MySQL.

---

## Software Requirements

- **Java Development Kit (JDK):** Java 17 or later
- **JavaFX SDK:** JavaFX 17+ (configured via Maven `pom.xml` or IDE library)
- **Database:** MySQL Server 8.0+
- **JDBC Driver:** MySQL Connector/J (`mysql-connector-j`)
- **IDE:** IntelliJ IDEA or VS Code (with Java & JavaFX extensions)

---

## Database Setup & Configuration

1. **Start MySQL Server** and ensure it is listening on port `3307` (or update the port in `DBConnection.java`).
2. **Initialize the Database:** Run the provided `schema.sql` script in MySQL Workbench or the MySQL CLI:
   ```bash
   mysql -u root -p -P 3307 < schema.sql
   ```
   This creates the `bank_management_system` database, all required tables (`customers`, `users`, `accounts`, `transactions`), foreign key constraints, and a default administrator account:
   - **Username:** `admin`
   - **Password:** `admin123`
   - **Role:** `ADMIN`
3. **Configure Credentials:** Open `DBConnection.java` and update `URL`, `USER`, and `PASSWORD` to match your local MySQL setup:
   ```java
   private static final String URL = "jdbc:mysql://localhost:3307/bank_management_system";
   private static final String USER = "root";
   private static final String PASSWORD = "admin";
   ```

---

## Project Structure

- `BankingApp.java` — JavaFX application entry point (loads `/fxml/login.fxml`)
- `fxml/` — `login.fxml`, `admin-dashboard.fxml`, `customer-dashboard.fxml`
- **Controllers:** `LoginController.java`, `AdminDashboardController.java`, `CustomerDashboardController.java`
- **Services:** `BankManagementSystem.java`, `BankService.java`, `AuthService.java`
- **Models:** `Account.java`, `SavingsAccount.java`, `CheckingAccount.java`, `AccountStatus.java`, `AccountFactory.java`, `Customer.java`, `User.java`, `Transaction.java`, `Config.java`
- **DAOs:** `DBConnection.java`, `CustomerDAO.java`, `AccountDAO.java`, `TransactionDAO.java`, `UserDAO.java`
- **Exceptions:** `BankException.java`, `AccountNotFoundException.java`, `CustomerNotFoundException.java`, `DuplicateRecordException.java`, `InsufficientFundsException.java`, `InvalidAmountException.java`, `StorageException.java`

---

## How to Run

### Option 1: Using Maven
```bash
mvn clean javafx:run
```

### Option 2: Using IntelliJ IDEA / VS Code
1. Open the project folder in your IDE.
2. Ensure **FXML files** (`login.fxml`, `admin-dashboard.fxml`, `customer-dashboard.fxml`) are placed inside `src/main/resources/fxml/` (or marked on the classpath under `/fxml/`).
3. Add the **JavaFX SDK** and **MySQL Connector/J** `.jar` to your project libraries/dependencies.
4. Run `BankingApp.java` as the main class.