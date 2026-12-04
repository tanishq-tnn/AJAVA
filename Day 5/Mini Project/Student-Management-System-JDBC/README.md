# Student Management System using JDBC

**Day 5 Mini Project — Java Database Connectivity**

A menu-driven Java console application that manages student records in MySQL using JDBC.

## Features

1. Add a new student
2. View all student records in a formatted table
3. Search students by ID or partial name
4. Update course, marks, or both
5. Delete a student
6. Display table column names and SQL data types using `ResultSetMetaData`
7. Exit

## Technology

- Java 21
- JDBC
- MySQL Community Server
- MySQL Connector/J 9.4.0 (managed by Maven)
- Maven

## Project structure

```text
Student-Management-System-JDBC/
├── src/
│   └── main/java/com/day5/jdbc/
│       ├── DBConnection.java
│       └── StudentDB.java
├── sql/
│   └── schema.sql
├── pom.xml
├── .gitignore
└── README.md
```

## Setup

### 1. Install prerequisites

Install JDK 21, Maven, and MySQL Community Server. Confirm Java and Maven are available:

```bash
java -version
mvn -version
```

### 2. Create the database

Open MySQL Workbench, open `sql/schema.sql`, and execute it. This creates the `studentdb` database and the `students` table, with optional sample records.

### 3. Configure database credentials

The application reads these environment variables:

| Variable | Default |
|---|---|
| `MYSQL_URL` | `jdbc:mysql://localhost:3306/studentdb?useSSL=false&serverTimezone=UTC` |
| `MYSQL_USER` | `root` |
| `MYSQL_PASSWORD` | empty string |

Set `MYSQL_PASSWORD` to the password configured for your local MySQL user. Do not commit database passwords to GitHub.

Examples:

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

From the project root:

```bash
mvn clean compile
mvn exec:java
```

Maven downloads MySQL Connector/J automatically. Keep the MySQL server running before starting the program.

## JDBC concepts demonstrated

- `DriverManager.getConnection()` through the `DBConnection` utility class
- `PreparedStatement` for every SELECT, INSERT, UPDATE, and DELETE operation
- `ResultSet` for retrieving query results
- `ResultSetMetaData` for dynamically reading column names and data types
- `try-with-resources` for automatic closure of connections, statements, and result sets
- `SQLException` handling and basic validation for names, email, age, and marks

## Database schema

The SQL script creates the following table:

| Column | Type | Constraint |
|---|---|---|
| id | INT | Primary key, auto increment |
| name | VARCHAR(100) | NOT NULL |
| email | VARCHAR(100) | UNIQUE |
| age | INT | — |
| course | VARCHAR(50) | — |
| marks | DOUBLE | — |

## Notes

- The project requires a running local MySQL server and a database user with access to `studentdb`.
- The sample records use example email addresses. Remove the optional INSERT block from `sql/schema.sql` if you want an empty table.
- No credentials are stored in the source code.
