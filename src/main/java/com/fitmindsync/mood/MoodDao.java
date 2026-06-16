package com.fitmindsync.mood;

import com.fitmindsync.db.DatabaseConnection;

import java.sql.*;

public class MoodDao {
    public int addMood(int userId, String text, String emotion, String sentiment, String timestamp) throws SQLException {
        String sql = "INSERT INTO moods(user_id, timestamp, text, emotion, sentiment) VALUES(?,?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, userId);
            ps.setString(2, timestamp);
            ps.setString(3, text);
            ps.setString(4, emotion);
            ps.setString(5, sentiment);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }
    public java.util.Map<String, Integer> getEmotionCounts(int userId) throws SQLException {
        String sql = "SELECT emotion, COUNT(*) AS cnt FROM moods WHERE user_id = ? GROUP BY emotion";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                java.util.Map<String, Integer> map = new java.util.HashMap<>();
                while (rs.next()) {
                    map.put(rs.getString("emotion"), rs.getInt("cnt"));
                }
                return map;
            }
        }
    }
    public java.util.List<String> getRecentSentiments(int userId, int limit) throws SQLException {
        String sql = "SELECT sentiment FROM moods WHERE user_id = ? ORDER BY timestamp DESC LIMIT ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                java.util.List<String> sentiments = new java.util.ArrayList<>();
                while (rs.next()) {
                    sentiments.add(rs.getString(1));
                }
                return sentiments;
            }
        }
    }
}