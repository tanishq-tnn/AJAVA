package com.day6.bank;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** DAO responsible only for transaction-history persistence. */
public class TransactionDAO {
    public void logTransaction(Connection connection, int accountId, String type,
                               BigDecimal amount, String description) throws SQLException {
        String sql = "INSERT INTO transactions (account_id, txn_type, amount, description) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.setString(2, type);
            ps.setBigDecimal(3, amount);
            ps.setString(4, description);
            ps.executeUpdate();
        }
    }
}
