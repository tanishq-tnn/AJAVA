package com.day6.bank;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Pattern;

/** Console menu for the Bank Account Management System. */
public class BankApp {
    private static final Scanner SCANNER = new Scanner(System.in);
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final AccountDAO ACCOUNT_DAO = new AccountDAO(new TransactionDAO());

    public static void main(String[] args) {
        System.out.println("============================================");
        System.out.println("       BANK ACCOUNT MANAGEMENT SYSTEM");
        System.out.println("============================================");
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");
            try {
                switch (choice) {
                    case 1 -> createAccount();
                    case 2 -> depositMoney();
                    case 3 -> withdrawMoney();
                    case 4 -> transferFunds();
                    case 5 -> viewAccountDetails();
                    case 6 -> ACCOUNT_DAO.printAllAccountsWithMetadata();
                    case 7 -> miniStatement();
                    case 8 -> batchCreateAccounts();
                    case 9 -> {
                        running = false;
                        System.out.println("Thank you for using the Bank Account Management System.");
                    }
                    default -> System.out.println("Invalid choice. Select an option from 1 to 9.");
                }
            } catch (InsufficientBalanceException e) {
                System.out.println("Transaction declined: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            } catch (SQLException e) {
                printDatabaseError(e);
            }
        }
        SCANNER.close();
    }

    private static void printMenu() {
        System.out.println("\n--------------- MAIN MENU ---------------");
        System.out.println("1. Create New Account");
        System.out.println("2. Deposit Money");
        System.out.println("3. Withdraw Money");
        System.out.println("4. Fund Transfer");
        System.out.println("5. View Account Details");
        System.out.println("6. View All Accounts");
        System.out.println("7. Mini Statement");
        System.out.println("8. Batch Create Accounts");
        System.out.println("9. Exit");
        System.out.println("-----------------------------------------");
    }

    private static void createAccount() throws SQLException {
        System.out.println("\n--- Create New Account ---");
        String name = readNonBlank("Account holder name: ");
        String email = readEmail();
        String type = readAccountType();
        BigDecimal openingBalance = readMoney("Opening balance (enter 0 if none): ", true);
        Account account = new Account(name, email, openingBalance, type, Date.valueOf(LocalDate.now()));
        int id = ACCOUNT_DAO.createAccount(account);
        System.out.println("Account created successfully. Account ID: " + id);
    }

    private static void depositMoney() throws SQLException {
        int id = readPositiveInt("Account ID: ");
        BigDecimal amount = readMoney("Amount to deposit: ", false);
        ACCOUNT_DAO.deposit(id, amount);
        System.out.println("Deposit successful.");
    }

    private static void withdrawMoney() throws SQLException, InsufficientBalanceException {
        int id = readPositiveInt("Account ID: ");
        BigDecimal amount = readMoney("Amount to withdraw: ", false);
        ACCOUNT_DAO.withdraw(id, amount);
        System.out.println("Withdrawal successful.");
    }

    private static void transferFunds() throws SQLException, InsufficientBalanceException {
        System.out.println("\n--- Fund Transfer ---");
        int from = readPositiveInt("From account ID: ");
        int to = readPositiveInt("To account ID: ");
        BigDecimal amount = readMoney("Transfer amount: ", false);
        ACCOUNT_DAO.transfer(from, to, amount);
        System.out.println("Transfer completed successfully.");
    }

    private static void viewAccountDetails() throws SQLException {
        int id = readPositiveInt("Enter account ID: ");
        Account account = ACCOUNT_DAO.findById(id);
        if (account == null) {
            System.out.println("No account found with ID " + id + ".");
            return;
        }
        System.out.println("\n----------- ACCOUNT DETAILS -----------");
        System.out.println("Account ID     : " + account.getAccountId());
        System.out.println("Account Holder : " + account.getAccountHolder());
        System.out.println("Email          : " + account.getEmail());
        System.out.println("Balance        : Rs. " + account.getBalance());
        System.out.println("Account Type   : " + account.getAccountType());
        System.out.println("Created Date   : " + account.getCreatedDate());
        System.out.println("---------------------------------------");
    }

    private static void miniStatement() throws SQLException {
        int id = readPositiveInt("Enter account ID: ");
        Account account = ACCOUNT_DAO.findById(id);
        if (account == null) {
            System.out.println("No account found with ID " + id + ".");
            return;
        }
        System.out.println("\nLast 5 transactions for " + account.getAccountHolder() + " (Account " + id + ")");
        ACCOUNT_DAO.printMiniStatement(id);
    }

    private static void batchCreateAccounts() throws SQLException {
        System.out.println("\n--- Batch Account Creation ---");
        int count = readPositiveInt("How many accounts do you want to create? ");
        List<Account> accounts = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            System.out.println("\nAccount " + i + " of " + count);
            String name = readNonBlank("Account holder name: ");
            String email = readEmail();
            String type = readAccountType();
            BigDecimal balance = readMoney("Opening balance (enter 0 if none): ", true);
            accounts.add(new Account(name, email, balance, type, Date.valueOf(LocalDate.now())));
        }
        int[] results = ACCOUNT_DAO.batchCreateAccounts(accounts);
        System.out.println("Batch completed. JDBC returned " + results.length + " update count(s).");
    }

    private static String readAccountType() {
        while (true) {
            String type = readNonBlank("Account type (Savings/Current): ");
            if (type.equalsIgnoreCase("Savings")) return "Savings";
            if (type.equalsIgnoreCase("Current")) return "Current";
            System.out.println("Please enter Savings or Current.");
        }
    }

    private static String readEmail() {
        while (true) {
            String email = readNonBlank("Email: ");
            if (EMAIL_PATTERN.matcher(email).matches()) return email;
            System.out.println("Please enter a valid email address.");
        }
    }

    private static BigDecimal readMoney(String prompt, boolean allowZero) {
        while (true) {
            System.out.print(prompt);
            try {
                BigDecimal value = new BigDecimal(SCANNER.nextLine().trim());
                if (value.scale() > 2) {
                    System.out.println("Enter an amount with no more than 2 decimal places.");
                    continue;
                }
                int comparison = value.compareTo(BigDecimal.ZERO);
                if (comparison > 0 || (allowZero && comparison == 0)) return value;
            } catch (NumberFormatException ignored) {
                // Show the validation message below.
            }
            System.out.println(allowZero ? "Amount cannot be negative." : "Amount must be greater than zero.");
        }
    }

    private static String readNonBlank(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = SCANNER.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("This field cannot be empty.");
        }
    }

    private static int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) return value;
            System.out.println("Enter a number greater than zero.");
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

    private static void printDatabaseError(SQLException e) {
        System.out.println("\nDatabase operation failed.");
        SQLException current = e;
        while (current != null) {
            System.out.println("Error Code : " + current.getErrorCode());
            System.out.println("SQL State  : " + current.getSQLState());
            System.out.println("Message    : " + current.getMessage());
            current = current.getNextException();
        }
        if ("23000".equals(e.getSQLState())) {
            System.out.println("Check that the email address is not already registered.");
        }
    }
}
