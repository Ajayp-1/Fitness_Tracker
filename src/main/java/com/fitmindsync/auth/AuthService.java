package com.fitmindsync.auth;

import com.fitmindsync.db.DatabaseConnection;
import com.fitmindsync.util.PasswordUtils;

import java.sql.*;

public class AuthService {
    public boolean register(String username, String password, String goal) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO users(username, password_hash, goal) VALUES(?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, username);
                ps.setString(2, PasswordUtils.hash(password));
                ps.setString(3, goal);
                ps.executeUpdate();
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Integer login(String username, String password) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT id, password_hash FROM users WHERE username = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String hash = rs.getString("password_hash");
                        if (hash.equals(PasswordUtils.hash(password))) {
                            return rs.getInt("id");
                        }
                    }
                    return null;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}