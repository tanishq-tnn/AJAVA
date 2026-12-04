package com.day6.bank;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** All account persistence and account-related JDBC operations. */
public class AccountDAO {
    private final TransactionDAO transactionDAO;

    public AccountDAO(TransactionDAO transactionDAO) {
        this.transactionDAO = transactionDAO;
    }

    public int createAccount(Account account) throws SQLException {
        String sql = "INSERT INTO accounts (account_holder, email, balance, account_type, created_date) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, account.getAccountHolder());
            ps.setString(2, account.getEmail());
            ps.setBigDecimal(3, account.getBalance());
            ps.setString(4, account.getAccountType());
            ps.setDate(5, account.getCreatedDate());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("Account was created but its generated ID was not returned.");
    }

    public void deposit(int accountId, BigDecimal amount) throws SQLException {
        validateAmount(amount);
        String sql = "UPDATE accounts SET balance = balance + ? WHERE account_id = ?";
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setBigDecimal(1, amount);
                ps.setInt(2, accountId);
                requireUpdatedAccount(ps.executeUpdate(), accountId);
                transactionDAO.logTransaction(con, accountId, "CREDIT", amount, "Cash deposit");
                con.commit();
            } catch (SQLException e) {
                rollback(con, e);
                throw e;
            }
        }
    }

    public void withdraw(int accountId, BigDecimal amount)
            throws SQLException, InsufficientBalanceException {
        validateAmount(amount);
        String sql = "UPDATE accounts SET balance = balance - ? WHERE account_id = ? AND balance >= ?";
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setBigDecimal(1, amount);
                ps.setInt(2, accountId);
                ps.setBigDecimal(3, amount);
                int rows = ps.executeUpdate();
                if (rows == 0) {
                    if (!accountExists(con, accountId)) throw new SQLException("Account " + accountId + " does not exist.");
                    throw new InsufficientBalanceException("Insufficient balance.");
                }
                transactionDAO.logTransaction(con, accountId, "DEBIT", amount, "Cash withdrawal");
                con.commit();
            } catch (SQLException | InsufficientBalanceException e) {
                rollback(con, e);
                throw e;
            }
        }
    }

    public void transfer(int fromId, int toId, BigDecimal amount)
            throws SQLException, InsufficientBalanceException {
        validateAmount(amount);
        if (fromId == toId) throw new IllegalArgumentException("Source and destination must differ.");
        String debit = "UPDATE accounts SET balance = balance - ? WHERE account_id = ? AND balance >= ?";
        String credit = "UPDATE accounts SET balance = balance + ? WHERE account_id = ?";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            Savepoint transferStart = con.setSavepoint("TransferStart");
            try {
                try (PreparedStatement ps = con.prepareStatement(debit)) {
                    ps.setBigDecimal(1, amount);
                    ps.setInt(2, fromId);
                    ps.setBigDecimal(3, amount);
                    if (ps.executeUpdate() == 0) {
                        if (!accountExists(con, fromId)) throw new SQLException("Source account not found.");
                        throw new InsufficientBalanceException("Insufficient balance in source account.");
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(credit)) {
                    ps.setBigDecimal(1, amount);
                    ps.setInt(2, toId);
                    if (ps.executeUpdate() == 0) throw new SQLException("Destination account not found.");
                }
                transactionDAO.logTransaction(con, fromId, "DEBIT", amount, "Transfer to account " + toId);
                transactionDAO.logTransaction(con, toId, "CREDIT", amount, "Transfer from account " + fromId);
                con.commit();
            } catch (SQLException | InsufficientBalanceException e) {
                try { con.rollback(transferStart); }
                catch (SQLException rollbackError) { e.addSuppressed(rollbackError); }
                rollback(con, e);
                throw e;
            }
        }
    }

    public Account findById(int accountId) throws SQLException {
        String sql = "SELECT * FROM accounts WHERE account_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapAccount(rs) : null;
            }
        }
    }

    public List<Account> findAll() throws SQLException {
        List<Account> accounts = new ArrayList<>();
        String sql = "SELECT * FROM accounts ORDER BY account_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) accounts.add(mapAccount(rs));
        }
        return accounts;
    }

    public void printAllAccountsWithMetadata() throws SQLException {
        String sql = "SELECT * FROM accounts ORDER BY account_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            ResultSetMetaData md = rs.getMetaData();
            int columns = md.getColumnCount();
            for (int i = 1; i <= columns; i++) System.out.printf("%-22s", md.getColumnLabel(i));
            System.out.println();
            System.out.println("-".repeat(columns * 22));
            boolean found = false;
            while (rs.next()) {
                found = true;
                for (int i = 1; i <= columns; i++) {
                    String value = rs.getString(i);
                    System.out.printf("%-22s", value == null ? "NULL" : value);
                }
                System.out.println();
            }
            if (!found) System.out.println("No accounts found.");
            System.out.println("\nColumn metadata:");
            for (int i = 1; i <= columns; i++) {
                System.out.printf("%s : %s%n", md.getColumnName(i), md.getColumnTypeName(i));
            }
        }
    }

    public void printMiniStatement(int accountId) throws SQLException {
        String sql = "SELECT txn_id, txn_type, amount, txn_date, description FROM transactions "
                   + "WHERE account_id = ? ORDER BY txn_date DESC, txn_id DESC LIMIT 5";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                boolean found = false;
                System.out.printf("%-8s %-10s %-14s %-22s %s%n", "Txn ID", "Type", "Amount", "Date", "Description");
                while (rs.next()) {
                    found = true;
                    System.out.printf("%-8d %-10s %-14s %-22s %s%n",
                            rs.getInt("txn_id"), rs.getString("txn_type"), rs.getBigDecimal("amount"),
                            rs.getTimestamp("txn_date"), rs.getString("description"));
                }
                if (!found) System.out.println("No transactions found for this account.");
            }
        }
    }

    public int[] batchCreateAccounts(List<Account> accounts) throws SQLException {
        String sql = "INSERT INTO accounts (account_holder, email, balance, account_type, created_date) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (Account account : accounts) {
                ps.setString(1, account.getAccountHolder());
                ps.setString(2, account.getEmail());
                ps.setBigDecimal(3, account.getBalance());
                ps.setString(4, account.getAccountType());
                ps.setDate(5, account.getCreatedDate());
                ps.addBatch();
            }
            return ps.executeBatch();
        }
    }

    /** Bonus: demonstrates direct modification through an updatable ResultSet. */
    public boolean updateBalanceUsingResultSet(int accountId, BigDecimal newBalance) throws SQLException {
        if (newBalance == null || newBalance.signum() < 0) throw new IllegalArgumentException("Balance cannot be negative.");
        String sql = "SELECT account_id, balance FROM accounts WHERE account_id = " + accountId;
        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_UPDATABLE);
             ResultSet rs = stmt.executeQuery(sql)) {
            if (!rs.next()) return false;
            rs.updateBigDecimal("balance", newBalance);
            rs.updateRow();
            return true;
        }
    }

    private static Account mapAccount(ResultSet rs) throws SQLException {
        Account account = new Account();
        account.setAccountId(rs.getInt("account_id"));
        account.setAccountHolder(rs.getString("account_holder"));
        account.setEmail(rs.getString("email"));
        account.setBalance(rs.getBigDecimal("balance"));
        account.setAccountType(rs.getString("account_type"));
        account.setCreatedDate(rs.getDate("created_date"));
        return account;
    }

    private static boolean accountExists(Connection con, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT 1 FROM accounts WHERE account_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    private static void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Amount must be greater than zero.");
    }

    private static void requireUpdatedAccount(int rows, int id) throws SQLException {
        if (rows == 0) throw new SQLException("Account " + id + " does not exist.");
    }

    private static void rollback(Connection con, Exception original) {
        try { con.rollback(); }
        catch (SQLException rollbackError) { original.addSuppressed(rollbackError); }
    }
}
