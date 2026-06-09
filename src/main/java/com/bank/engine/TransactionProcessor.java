package com.bank.engine;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TransactionProcessor {
    
    public static boolean transferFunds(Connection conn, String idempotencyKey, int fromAcc, int toAcc, double amount) throws SQLException {
        if (!checkAndInsertKey(conn, idempotencyKey)) {
            System.out.println("Duplicate transaction blocked: " + idempotencyKey);
            return false;
        }

        try {
            conn.setAutoCommit(false);

            // Lock Ordering Policy to completely avoid Deadlocks
            int firstLock = Math.min(fromAcc, toAcc);
            int secondLock = Math.max(fromAcc, toAcc);

            lockAccount(conn, firstLock);
            lockAccount(conn, secondLock);

            double balance = getBalance(conn, fromAcc);
            if (balance < amount) {
                conn.rollback();
                return false;
            }

            updateBalance(conn, fromAcc, -amount);
            updateBalance(conn, toAcc, amount);

            conn.commit();
            return true;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    private static void lockAccount(Connection conn, int accId) throws SQLException {
        String sql = "SELECT balance FROM accounts WHERE account_id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accId);
            ps.executeQuery();
        }
    }

    private static double getBalance(Connection conn, int accId) throws SQLException {
        String sql = "SELECT balance FROM accounts WHERE account_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("balance");
            }
        }
        return 0.0;
    }

    private static void updateBalance(Connection conn, int accId, double change) throws SQLException {
        String sql = "UPDATE accounts SET balance = balance + ? WHERE account_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, change);
            ps.setInt(2, accId);
            ps.executeUpdate();
        }
    }

    private static boolean checkAndInsertKey(Connection conn, String key) {
        String sql = "INSERT INTO idempotency_keys (idempotency_key) VALUES (?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, key);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }
}