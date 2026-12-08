# Bank Management System (Desktop ATM & Banking Application)

A complete, beginner-friendly **Java Desktop Bank Management System** built with **Core Java, Java Swing, Java AWT, JDBC, and MySQL**. Designed with clean layered architecture (UI, Services, Models, Database, Utilities) suitable for academic projects and B.Tech Computer Science placement interview demonstrations.

---

## Features

- **Customer Login (`LoginFrame`)**: Sign in using either **Customer ID** (e.g., `CUST1001`) or **Account Number** (e.g., `ACC1000001`) and **PIN**, validated against salted SHA-256 hashes in MySQL. Includes an in-app **DB Settings** button to configure and test MySQL credentials.
- **New Account Registration (`RegistrationFrame`)**: Collects full name, date of birth (18+ validation), gender, phone, email, residential address, KYC ID proof type/number, account type (`SAVINGS` / `CURRENT`), opening deposit, and PIN. Automatically generates unique Customer ID & Account Number and prevents duplicate registrations.
- **Banking Dashboard (`DashboardFrame`)**: Displays live account summary and 6 banking services:
  - **Deposit Money (`DepositFrame`)**: Quick-amount presets + custom amount validation, updates balance atomically, and generates a transaction receipt.
  - **Withdraw Money (`WithdrawFrame`)**: Prevents overdrafts by checking available balance with row-level locking (`FOR UPDATE`), updates balance, and records transaction history.
  - **Balance Enquiry (`BalanceFrame`)**: Fetches and displays live account status and current balance from MySQL.
  - **Mini Statement (`MiniStatementFrame`)**: Displays recent transactions (Date & Time, Reference No, Type, Amount, Balance After, Description) in a styled `JTable`.
  - **Change PIN (`ChangePinFrame`)**: Verifies the existing PIN and stores the new PIN with a fresh cryptographic salt.
  - **Exit / Logout**: Cleanly returns to the Login screen or exits the application.

---

## Technology Stack

- **Core Java** (JDK 21 / compatible with JDK 17+)
- **Java Swing & AWT** (`JFrame`, `JPanel`, `JTable`, `JOptionPane`, `GridBagLayout`, `BorderLayout`, `GridLayout`, event listeners)
- **JDBC** (`java.sql.*`, `PreparedStatement`, atomic transactions with `commit()` and `rollback()`)
- **MySQL 8.0+ & MySQL Workbench**
- **MySQL Connector/J** (`lib/mysql-connector-j-9.1.0.jar` included)

---

## OOP & Engineering Highlights (Interview Talking Points)

1. **Abstraction & Inheritance**:
   - `models.Person` (abstract class) -> `models.Customer` (concrete subclass overriding `getDisplayIdentity()`).
   - `services.BaseService` (abstract class encapsulating `executeInTransaction()` commit/rollback lifecycle) -> `AuthenticationService`, `AccountService`, `TransactionService`.
   - `ui.BaseBankFrame` (abstract `JFrame` base providing shared header/footer, navigation, and dialog helpers) and `ui.AbstractTransactionFrame` (template base for `DepositFrame` and `WithdrawFrame`).
2. **Encapsulation**: All model fields are `private` with typed getters/setters; `UserSession` holds the authenticated customer and account state.
3. **Security & Data Integrity**:
   - All SQL queries use `PreparedStatement` to prevent SQL injection.
   - PINs are never stored in plaintext; each PIN uses a random 16-byte salt + SHA-256 hash (`SecurityUtil.java`) verified with constant-time comparison.
   - Balance-changing operations use `conn.setAutoCommit(false)`, `SELECT ... FOR UPDATE`, `conn.commit()`, and `conn.rollback()` so balances and transaction logs never go out of sync.

---

## Project Structure

```text
Bank Management System/
├── src/
│   ├── Main.java                         # Application entry point
│   ├── database/
│   │   └── DatabaseConnection.java       # JDBC connection & db.properties loader
│   ├── models/
│   │   ├── Person.java                   # Abstract base class (OOP Abstraction)
│   │   ├── Customer.java                 # Extends Person (OOP Inheritance)
│   │   ├── Account.java                  # Bank account entity
│   │   ├── Transaction.java              # Deposit/Withdrawal entity
│   │   └── UserSession.java              # Authenticated session state
│   ├── services/
│   │   ├── BaseService.java              # Shared JDBC commit/rollback transaction handler
│   │   ├── AuthenticationService.java    # Login & Change PIN logic
│   │   ├── AccountService.java           # Registration, duplicate checks & balance lookup
│   │   └── TransactionService.java       # Atomic deposit, withdrawal & mini statement
│   ├── utils/
│   │   ├── SecurityUtil.java             # Salted SHA-256 PIN hashing & reference ID generator
│   │   ├── ValidationUtil.java           # Form & currency validation helpers
│   │   └── UITheme.java                  # Centralized colors, fonts & component factories
│   └── ui/
│       ├── BaseBankFrame.java            # Abstract base JFrame for consistent UI
│       ├── AbstractTransactionFrame.java # Shared template for Deposit & Withdraw screens
│       ├── LoginFrame.java
│       ├── RegistrationFrame.java
│       ├── DashboardFrame.java
│       ├── DepositFrame.java
│       ├── WithdrawFrame.java
│       ├── BalanceFrame.java
│       ├── MiniStatementFrame.java
│       └── ChangePinFrame.java
├── database/
│   └── bank_management.sql               # MySQL schema, constraints, indexes & sample data
├── lib/
│   └── mysql-connector-j-9.1.0.jar       # MySQL JDBC Driver
├── db.properties                         # Local MySQL URL, username & password
├── db.properties.example                 # Template configuration file
├── run.bat                               # Windows compile & launch script
├── README.md
└── .gitignore
```

---

## Prerequisites & Dependencies

1. **Java Development Kit (JDK 17 or JDK 21)**: Verify with `java -version` and `javac -version`.
2. **MySQL Server (8.0+)** and **MySQL Workbench**: Download from [dev.mysql.com](https://dev.mysql.com/downloads/).
3. **MySQL Connector/J (JDBC Driver)**: Already included in `lib/mysql-connector-j-9.1.0.jar`. (If you ever replace it, download the platform-independent `.jar` from Maven Central or MySQL Downloads and place it inside `lib/`.)

---

## Step 1: Set Up the MySQL Database (MySQL Workbench)

1. Open **MySQL Workbench** and connect to your local MySQL server (e.g., `Local instance MySQL80`).
2. Open the SQL script: **File -> Open SQL Script...** and select `database/bank_management.sql`.
3. Click the **Execute (Lightning Bolt)** icon to run the entire script.
4. Verify in the **Schemas** panel (click Refresh) that `bank_management_db` was created with 4 tables:
   - `customers`
   - `accounts`
   - `credentials`
   - `transactions`

### Pre-loaded Sample Accounts (for Quick Testing)

| Customer Name | Customer ID | Account Number | Account Type | Initial Balance | PIN  |
|---------------|-------------|----------------|--------------|-----------------|------|
| Aarav Sharma  | `CUST1001`  | `ACC1000001`   | SAVINGS      | Rs. 25,500.00   | `1234` |
| Priya Verma   | `CUST1002`  | `ACC1000002`   | CURRENT      | Rs. 48,000.00   | `5678` |

---

## Step 2: Configure MySQL Username & Password

You can configure your MySQL credentials in **any of three ways**:

### Option A: Edit `db.properties` (Recommended)
Open `db.properties` in the project root and set your MySQL username and password:
```properties
db.url=jdbc:mysql://localhost:3306/bank_management_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.username=root
db.password=your_mysql_password
```

### Option B: In-App DB Settings Dialog
Run the application, click **DB Settings** on the Login screen, enter your MySQL username and password, and click **OK** to save and test the connection immediately.

### Option C: Environment Variables
Set `BANK_DB_URL`, `BANK_DB_USER`, and `BANK_DB_PASSWORD` before running the application (these override `db.properties`).

---

## Step 3: Compile and Run the Application

### Using `run.bat` (Windows)
Double-click `run.bat` or execute from Command Prompt / PowerShell inside the project root:
```bat
run.bat
```

### Manual Compile & Run Commands (PowerShell / CMD)
```powershell
mkdir bin -Force
$files = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -d bin $files
java -cp "bin;lib\mysql-connector-j-9.1.0.jar" Main
```

*(On Linux/macOS, replace `;` with `:` in `-cp`.)*

---

## Step 4: Functional Verification Checklist

Once connected to MySQL, test the following end-to-end flows:

1. **Login**: Log in with `CUST1001` (or `ACC1000001`) and PIN `1234`. Verify invalid PINs show an error message.
2. **Account Registration**: Click **Open New Account**, fill in valid KYC details (DOB 18+, unique phone/email/ID proof, 4-6 digit PIN), submit, note the generated `CUST...` and `ACC...` IDs, and log in with them. Try registering again with the same phone/email to confirm duplicate prevention.
3. **Deposit Money**: Deposit `1500.00` and verify the confirmation receipt and updated balance.
4. **Withdraw Money**: Attempt to withdraw more than the available balance (should be rejected), then withdraw a valid amount like `500.00`.
5. **Balance Enquiry**: Open **Balance Enquiry** and verify the live balance matches the database.
6. **Mini Statement**: Open **Mini Statement** and confirm the opening deposit, deposit, and withdrawal rows appear in reverse chronological order with accurate `Balance After` amounts.
7. **Persistence**: Exit the application, relaunch it, log back in, and verify the updated balance and transaction history persist in MySQL.
8. **Change PIN**: Change your PIN, log out, verify the old PIN no longer works, and log in with the new PIN.

