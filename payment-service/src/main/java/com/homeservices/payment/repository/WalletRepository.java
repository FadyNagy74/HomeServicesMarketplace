package com.homeservices.payment.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.springframework.stereotype.Repository;
import com.homeservices.payment.Results.Result;

@Repository
public class WalletRepository {
    private DataSource dataSource;

    public WalletRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public Result addToWallet(int userId, Double balance) {
        String checkWalletSql = "SELECT balance FROM wallets WHERE user_id = ?";
        String insertWalletSql = "INSERT INTO wallets (user_id, balance) VALUES (?, ?)";
        String updateWalletSql = "UPDATE wallets SET balance = balance + ? WHERE user_id = ?";

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);

            boolean walletExists = false;
            try (PreparedStatement checkStmt = conn.prepareStatement(checkWalletSql)) {
                checkStmt.setInt(1, userId);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        walletExists = true;
                    }
                }
            }

            if (walletExists) {
                try (PreparedStatement updateStmt = conn.prepareStatement(updateWalletSql)) {
                    updateStmt.setDouble(1, balance);
                    updateStmt.setInt(2, userId);
                    updateStmt.executeUpdate();
                }
            } else {
                try (PreparedStatement insertStmt = conn.prepareStatement(insertWalletSql)) {
                    insertStmt.setInt(1, userId);
                    insertStmt.setDouble(2, balance);
                    insertStmt.executeUpdate();
                }
            }

            conn.commit();
            return new Result(true, "Wallet processed successfully");

        } catch (SQLException e) {
            e.printStackTrace();
            return new Result(false, "Database error: " + e.getMessage());
        }
    }

    public Result viewWalletBalance(int userId) {
        String checkWalletSql = "SELECT balance FROM wallets WHERE user_id = ?";
        double balance = 0.0;
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            boolean walletExists = false;
            try (PreparedStatement checkStmt = conn.prepareStatement(checkWalletSql)) {
                checkStmt.setInt(1, userId);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        walletExists = true;
                        balance = rs.getDouble("balance");
                    }
                }
            }

            if (!walletExists) {
                return new Result(false, "Wallet not found");
            }

            conn.commit();
            return new Result(true, "" + balance);

        } catch (SQLException e) {
            e.printStackTrace();
            return new Result(false, "Database error: " + e.getMessage());
        }
    }

    public Result payAmount(int userId, Double amount) {
        String checkWalletSql = "SELECT balance FROM wallets WHERE user_id = ?";
        String updateWalletSql = "UPDATE wallets SET balance = balance - ? WHERE user_id = ?";
        double balance = 0.0;
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            boolean walletExists = false;
            try (PreparedStatement checkStmt = conn.prepareStatement(checkWalletSql)) {
                checkStmt.setInt(1, userId);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        walletExists = true;
                        balance = rs.getDouble("balance");
                    }
                }
            }

            if (!walletExists) {
                return new Result(false, "Wallet not found");
            } else if (balance < amount) {
                return new Result(false, "Insufficient funds");
            }
            try (PreparedStatement updateStmt = conn.prepareStatement(updateWalletSql)) {
                updateStmt.setDouble(1, amount);
                updateStmt.setInt(2, userId);
                updateStmt.executeUpdate();
            }
            conn.commit();
            return new Result(true, "Wallet processed successfully");

        } catch (SQLException e) {
            e.printStackTrace();
            return new Result(false, "Database error: " + e.getMessage());
        }
    }
}
