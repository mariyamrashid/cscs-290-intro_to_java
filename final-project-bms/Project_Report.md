# Banking Management System (BMS) — Project Report

**Course:** Intro to Java Programming (CSCS 290-A)  
**Institution:** Forman Christian College (A Chartered University)  
**Instructor:** Anique Atique Alam  
**Student Name:** [Your Name]  
**Student ID:** [Your Roll Number]  

---

## 1. System Overview

The Banking Management System (BMS) is a multi-user desktop banking application built with **Java**, **JavaFX (FXML)**, and **MySQL (JDBC)**. It simulates core retail banking workflows—customer onboarding, account creation, deposits, withdrawals, atomic fund transfers, account lifecycle management (`ACTIVE`, `FROZEN`, `CLOSED`), and statement generation—with full persistence across application restarts.

---

## 2. Main Features

### Administrator / Bank Teller
- Secure role-verified login (`ADMIN`).
- Create, search, update, delete, and list customer profiles, with optional customer login credential creation.
- Open `SAVINGS` or `CHECKING` accounts for existing customers with auto-generated unique account numbers (`ACC-XXXXXXXX`).
- Freeze, close, or activate accounts (closed accounts cannot be reactivated).
- Perform deposits, withdrawals, and transfers, and view mini (latest 5) or full account statements.

### Customer
- Secure role-verified login (`CUSTOMER`) restricted strictly to the logged-in customer's own profile and accounts.
- View personal profile, owned accounts, and current balances.
- Deposit, withdraw, and transfer funds from owned active accounts.
- View mini statements (latest 5 transactions) and full chronological statements with running balances.
- Change login password with current-password verification and length validation.

---

## 3. Class Structure & Architecture

The project follows a layered architecture separating the UI, business logic, and database access:

| Layer | Classes | Responsibility |
| :--- | :--- | :--- |
| **UI / FXML** | `BankingApp`, `LoginController`, `AdminDashboardController`, `CustomerDashboardController` | Loads FXML views, handles UI events, performs initial input checks, and displays user-friendly feedback. |
| **Service / Facade** | `BankManagementSystem`, `BankService`, `AuthService` | Coordinates banking workflows, enforces business rules, manages JDBC transactions (`commit`/`rollback`), and authenticates users. |
| **Domain Models** | `Account` (abstract), `SavingsAccount`, `CheckingAccount`, `AccountFactory`, `AccountStatus`, `Customer`, `User`, `Transaction`, `Config` | Encapsulates core entities, inheritance/polymorphism (`withdraw()`, `getType()`), and `BigDecimal` monetary arithmetic. |
| **Data Access (DAO)** | `DBConnection`, `CustomerDAO`, `AccountDAO`, `TransactionDAO`, `UserDAO` | Centralizes MySQL connection management and executes `PreparedStatement` CRUD queries using `try-with-resources`. |
| **Exceptions** | `BankException`, `AccountNotFoundException`, `CustomerNotFoundException`, `DuplicateRecordException`, `InsufficientFundsException`, `InvalidAmountException`, `StorageException` | Provides structured, domain-specific error handling without exposing raw SQL or stack traces to users. |

---

## 4. Database Design

The relational schema (`bank_management_system`) consists of four normalized tables:

1. **`customers`** (`customer_id` PK, `customer_name`, `phone`, `email`, `address`) — Stores customer profile records.
2. **`users`** (`user_id` PK, `username` UNIQUE, `password_hash`, `role`, `customer_id` FK) — Stores `ADMIN` and `CUSTOMER` login credentials linked to `customers`.
3. **`accounts`** (`account_number` PK, `customer_id` FK, `account_type`, `balance`, `status`, `interest_rate`, `overdraft_limit`, `overdraft_fee`) — Stores savings and checking accounts with `DECIMAL(15, 2)` precision.
4. **`transactions`** (`transaction_id` PK, `transaction_type`, `account_number` FK, `related_account`, `transfer_reference`, `amount`, `resulting_balance`, `transaction_time`) — Stores an immutable audit trail of all deposits, withdrawals, and transfers.

---

## 5. Key Workflows

- **Withdrawal Rule Enforcement:** `SavingsAccount.withdraw()` rejects any withdrawal that drops the balance below `500.00`. `CheckingAccount.withdraw()` permits overdrafts up to `1000.00` and applies a `50.00` overdraft fee when the balance goes negative. Both check `AccountStatus.ACTIVE` in the backend.
- **Atomic Fund Transfers:** `BankService.transfer()` disables auto-commit (`conn.setAutoCommit(false)`), locks both account rows (`SELECT ... FOR UPDATE`), applies `sender.withdraw(amount)` and `receiver.deposit(amount)`, updates both balances, inserts paired `TRANSFER_OUT` and `TRANSFER_IN` records, and calls `conn.commit()`. Any exception triggers `conn.rollback()`, preventing partial updates.
- **Statements:** `TransactionDAO` queries persisted rows ordered chronologically (`ASC`) for full statements and reverse-chronologically (`DESC LIMIT 5`) for mini statements.

---

## 6. Screenshots

*(Insert screenshots of the Login screen, Admin Dashboard, Customer Dashboard, and a sample Transfer / Statement output here before final submission.)*