# Bank Account Management System using JDBC

**Day 6 Mini Project — Advanced Java / JDBC**

A menu-driven Java console application that manages bank accounts and records financial transactions in MySQL. It demonstrates the advanced JDBC topics specified in the Day 6 project brief.

## Features

1. Create a bank account with an opening balance
2. Deposit money
3. Withdraw money with an insufficient-balance check
4. Transfer funds between accounts atomically
5. View details of one account
6. View all accounts in tabular form, including `ResultSetMetaData`
7. View the latest five transactions for an account
8. Create multiple accounts using JDBC batch processing
9. Exit

**Bonus:** Update an account balance through an updatable `ResultSet`. This method is implemented in `AccountDAO` and can be invoked from code; support depends on the MySQL JDBC driver and database table.

## Technology

- Java 21
- JDBC
- MySQL Community Server
- MySQL Connector/J 9.4.0 (managed by Maven)
- Maven

## Project structure

```text
Bank-Account-Management-System/
├── src/main/java/com/day6/bank/
│   ├── Account.java
│   ├── AccountDAO.java
│   ├── BankApp.java
│   ├── DBConnection.java
│   ├── InsufficientBalanceException.java
│   └── TransactionDAO.java
├── sql/schema.sql
├── pom.xml
├── .gitignore
└── README.md
```

## Setup and execution

### 1. Install prerequisites

Install JDK 21, Maven, and MySQL Community Server. Verify Java and Maven:

```bash
java -version
mvn -version
```

### 2. Create the database

Open MySQL Workbench, open `sql/schema.sql`, and execute the complete script. It creates the `bankdb` database, `accounts` table, `transactions` table, and an index for transaction history. Sample INSERT statements are commented out to keep the database empty by default.

### 3. Configure MySQL credentials

The application reads the following environment variables:

| Variable | Default |
|---|---|
| `MYSQL_URL` | `jdbc:mysql://localhost:3306/bankdb?useSSL=false&serverTimezone=UTC` |
| `MYSQL_USER` | `root` |
| `MYSQL_PASSWORD` | Empty string |

Set `MYSQL_PASSWORD` to the password configured for your local MySQL user. Never commit real credentials to GitHub.

**Windows PowerShell**

```powershell
$env:MYSQL_USER="root"
$env:MYSQL_PASSWORD="your_mysql_password"
```

**macOS / Linux**

```bash
export MYSQL_USER=root
export MYSQL_PASSWORD='your_mysql_password'
```

### 4. Run the application

From the project root directory:

```bash
mvn clean compile
mvn exec:java
```

Maven downloads MySQL Connector/J automatically. Keep the MySQL server running before launching the application.

## JDBC concepts demonstrated

| JDBC concept | Implementation |
|---|---|
| JDBC data types | `BigDecimal` for money; `java.sql.Date` for account creation date; `Timestamp` for transaction dates |
| `PreparedStatement` | Parameterised INSERT, SELECT, UPDATE and transaction logging |
| `executeQuery()` | Account lookup and mini statement |
| `executeUpdate()` | Account creation, deposits, withdrawals and transfers |
| `ResultSet` | Reading account and transaction records |
| `ResultSetMetaData` | Printing account columns and SQL data types |
| Transactions | `setAutoCommit(false)`, `commit()` and `rollback()` for financial operations |
| Savepoints | `TransferStart` savepoint inside fund transfer |
| Batch processing | `addBatch()` and `executeBatch()` for multiple accounts |
| Updatable ResultSet | `CONCUR_UPDATABLE`, `updateBigDecimal()` and `updateRow()` bonus method |
| Exception handling | `SQLException` error code, SQL state, message and chained exceptions; custom insufficient-balance exception |
| Resource management | Try-with-resources for connections, statements and result sets |
| DAO pattern | `AccountDAO` and `TransactionDAO` separate database operations from menu/business interaction |

## Transaction safety

- Deposits and withdrawals update the account balance and insert the matching transaction-history row in one database transaction.
- A transfer debits the source account, credits the destination account, and logs both sides before committing.
- If any transfer step fails, the code rolls back the transaction so a partial transfer is not retained.
- A withdrawal or transfer cannot make an account balance negative.
- Monetary values use `BigDecimal`; `double` is not used for money.

## Database schema

### `accounts`

| Column | SQL type | Constraint |
|---|---|---|
| `account_id` | INT | Primary key, auto increment |
| `account_holder` | VARCHAR(100) | NOT NULL |
| `email` | VARCHAR(100) | UNIQUE |
| `balance` | DECIMAL(12,2) | NOT NULL, default 0.00 |
| `account_type` | VARCHAR(20) | NOT NULL |
| `created_date` | DATE | NOT NULL |

### `transactions`

| Column | SQL type | Constraint |
|---|---|---|
| `txn_id` | INT | Primary key, auto increment |
| `account_id` | INT | Foreign key referencing `accounts.account_id` |
| `txn_type` | VARCHAR(10) | DEBIT / CREDIT |
| `amount` | DECIMAL(12,2) | NOT NULL |
| `txn_date` | TIMESTAMP | Defaults to current timestamp |
| `description` | VARCHAR(200) | Transaction description |

## Suggested test flow

1. Create two accounts with opening balances.
2. Deposit into the first account and check its balance.
3. Withdraw an amount and verify the debit entry in its mini statement.
4. Transfer funds to the second account and verify both account balances and both transaction records.
5. Attempt a withdrawal greater than the available balance; it should be rejected without changing the balance.
6. View all accounts and inspect the displayed metadata.
7. Batch-create two or more accounts using unique email addresses.

## Notes

- MySQL must be running and the configured user must have permission to access `bankdb`.
- Email addresses must be unique because the schema enforces a UNIQUE constraint.
- The optional updatable `ResultSet` feature is not exposed as a menu item; it is available as `AccountDAO.updateBalanceUsingResultSet(...)`.
- No database passwords or other secrets are stored in this project.
