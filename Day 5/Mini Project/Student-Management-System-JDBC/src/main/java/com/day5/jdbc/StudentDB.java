package com.day5.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Scanner;
import java.util.regex.Pattern;

/**
 * Console-based Student Management System demonstrating JDBC CRUD operations.
 */
public class StudentDB {
    private static final Scanner SCANNER = new Scanner(System.in);
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("       STUDENT MANAGEMENT SYSTEM");
        System.out.println("========================================");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1 -> addStudent();
                case 2 -> viewAllStudents();
                case 3 -> searchStudent();
                case 4 -> updateStudent();
                case 5 -> deleteStudent();
                case 6 -> displayMetadata();
                case 7 -> {
                    running = false;
                    System.out.println("Thank you for using Student Management System.");
                }
                default -> System.out.println("Invalid choice. Please select 1-7.");
            }
        }
        SCANNER.close();
    }

    private static void printMenu() {
        System.out.println("\n--------------- MAIN MENU ---------------");
        System.out.println("1. Add New Student");
        System.out.println("2. View All Students");
        System.out.println("3. Search Student by ID or Name");
        System.out.println("4. Update Student Details");
        System.out.println("5. Delete Student");
        System.out.println("6. Display Table Metadata");
        System.out.println("7. Exit");
        System.out.println("-----------------------------------------");
    }

    private static void addStudent() {
        System.out.println("\n--- Add New Student ---");
        String name = readNonBlank("Name: ");
        String email = readEmail();
        int age = readPositiveInt("Age: ");
        String course = readNonBlank("Course: ");
        double marks = readMarks("Marks (0-100): ");

        String sql = "INSERT INTO students (name, email, age, course, marks) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setInt(3, age);
            ps.setString(4, course);
            ps.setDouble(5, marks);

            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Student added successfully." : "Student was not added.");
        } catch (SQLException e) {
            printDatabaseError(e);
        }
    }

    private static void viewAllStudents() {
        System.out.println("\n--- All Students ---");
        String sql = "SELECT id, name, email, age, course, marks FROM students ORDER BY id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            printResultSet(rs);
        } catch (SQLException e) {
            printDatabaseError(e);
        }
    }

    private static void searchStudent() {
        System.out.println("\n--- Search Student ---");
        System.out.println("1. Search by ID");
        System.out.println("2. Search by Name");
        int option = readInt("Choose search type: ");

        String sql;
        try (Connection con = DBConnection.getConnection()) {
            if (option == 1) {
                sql = "SELECT id, name, email, age, course, marks FROM students WHERE id = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, readPositiveInt("Enter student ID: "));
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.isBeforeFirst()) {
                            System.out.println("No student found with that ID.");
                        } else {
                            printResultSet(rs);
                        }
                    }
                }
            } else if (option == 2) {
                sql = "SELECT id, name, email, age, course, marks FROM students WHERE name LIKE ? ORDER BY name";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, "%" + readNonBlank("Enter student name: ") + "%");
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.isBeforeFirst()) {
                            System.out.println("No matching student found.");
                        } else {
                            printResultSet(rs);
                        }
                    }
                }
            } else {
                System.out.println("Invalid search option.");
            }
        } catch (SQLException e) {
            printDatabaseError(e);
        }
    }

    private static void updateStudent() {
        System.out.println("\n--- Update Student Details ---");
        int id = readPositiveInt("Enter student ID to update: ");
        System.out.println("1. Update course");
        System.out.println("2. Update marks");
        System.out.println("3. Update both course and marks");
        int option = readInt("Choose fields to update: ");

        String sql;
        try (Connection con = DBConnection.getConnection()) {
            switch (option) {
                case 1 -> {
                    sql = "UPDATE students SET course = ? WHERE id = ?";
                    try (PreparedStatement ps = con.prepareStatement(sql)) {
                        ps.setString(1, readNonBlank("New course: "));
                        ps.setInt(2, id);
                        reportUpdate(ps.executeUpdate());
                    }
                }
                case 2 -> {
                    sql = "UPDATE students SET marks = ? WHERE id = ?";
                    try (PreparedStatement ps = con.prepareStatement(sql)) {
                        ps.setDouble(1, readMarks("New marks (0-100): "));
                        ps.setInt(2, id);
                        reportUpdate(ps.executeUpdate());
                    }
                }
                case 3 -> {
                    sql = "UPDATE students SET course = ?, marks = ? WHERE id = ?";
                    try (PreparedStatement ps = con.prepareStatement(sql)) {
                        ps.setString(1, readNonBlank("New course: "));
                        ps.setDouble(2, readMarks("New marks (0-100): "));
                        ps.setInt(3, id);
                        reportUpdate(ps.executeUpdate());
                    }
                }
                default -> System.out.println("Invalid update option.");
            }
        } catch (SQLException e) {
            printDatabaseError(e);
        }
    }

    private static void deleteStudent() {
        System.out.println("\n--- Delete Student ---");
        int id = readPositiveInt("Enter student ID to delete: ");
        String sql = "DELETE FROM students WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Student deleted successfully.");
            } else {
                System.out.println("No student found with ID " + id + ".");
            }
        } catch (SQLException e) {
            printDatabaseError(e);
        }
    }

    private static void displayMetadata() {
        System.out.println("\n--- Students Table Metadata ---");
        String sql = "SELECT * FROM students";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            ResultSetMetaData metadata = rs.getMetaData();
            System.out.printf("%-5s %-20s %-20s%n", "No.", "Column Name", "Data Type");
            System.out.println("-----------------------------------------------");
            for (int i = 1; i <= metadata.getColumnCount(); i++) {
                System.out.printf("%-5d %-20s %-20s%n",
                        i, metadata.getColumnName(i), metadata.getColumnTypeName(i));
            }
            System.out.println("Total columns: " + metadata.getColumnCount());
        } catch (SQLException e) {
            printDatabaseError(e);
        }
    }

    private static void printResultSet(ResultSet rs) throws SQLException {
        ResultSetMetaData metadata = rs.getMetaData();
        int columns = metadata.getColumnCount();
        java.util.List<String[]> rows = new java.util.ArrayList<>();
        int[] widths = new int[columns];

        for (int i = 1; i <= columns; i++) {
            widths[i - 1] = metadata.getColumnLabel(i).length();
        }
        while (rs.next()) {
            String[] row = new String[columns];
            for (int i = 1; i <= columns; i++) {
                row[i - 1] = rs.getString(i);
                widths[i - 1] = Math.min(30, Math.max(widths[i - 1],
                        row[i - 1] == null ? 4 : row[i - 1].length()));
            }
            rows.add(row);
        }

        if (rows.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }

        for (int i = 1; i <= columns; i++) {
            System.out.printf("%-" + (widths[i - 1] + 2) + "s", metadata.getColumnLabel(i));
        }
        System.out.println();
        for (int width : widths) {
            System.out.print("-".repeat(width + 2));
        }
        System.out.println();

        for (String[] row : rows) {
            for (int i = 0; i < columns; i++) {
                String value = row[i] == null ? "NULL" : row[i];
                System.out.printf("%-" + (widths[i] + 2) + "." + widths[i] + "s", value);
            }
            System.out.println();
        }
        System.out.println(rows.size() + " record(s) found.");
    }

    private static void reportUpdate(int rows) {
        System.out.println(rows > 0 ? "Student details updated successfully."
                                    : "No student found with that ID.");
    }

    private static String readNonBlank(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = SCANNER.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("This field cannot be empty.");
        }
    }

    private static String readEmail() {
        while (true) {
            String email = readNonBlank("Email: ");
            if (EMAIL_PATTERN.matcher(email).matches()) return email;
            System.out.println("Please enter a valid email address.");
        }
    }

    private static int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) return value;
            System.out.println("Value must be greater than zero.");
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(SCANNER.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static double readMarks(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = Double.parseDouble(SCANNER.nextLine().trim());
                if (Double.isFinite(value) && value >= 0 && value <= 100) return value;
            } catch (NumberFormatException ignored) {
                // Show the common validation message below.
            }
            System.out.println("Marks must be a number between 0 and 100.");
        }
    }

    private static void printDatabaseError(SQLException e) {
        System.out.println("Database operation failed: " + e.getMessage());
        if ("23000".equals(e.getSQLState())) {
            System.out.println("Check that the email address is not already registered.");
        }
    }
}
