package com.fitmindsync.recommendation;

import com.fitmindsync.db.DatabaseConnection;

import java.sql.*;

public class RecommendationDao {
    public void addRecommendation(int userId, Integer moodId, String recommended, String createdAt) throws SQLException {
        String sql = "INSERT INTO recommendations(user_id, mood_id, recommended, created_at) VALUES(?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            if (moodId == null) ps.setNull(2, Types.INTEGER); else ps.setInt(2, moodId);
            ps.setString(3, recommended);
            ps.setString(4, createdAt);
            ps.executeUpdate();
        }
    }
    public java.util.List<String> getRecentRecommendations(int userId, int limit) throws SQLException {
        String sql = "SELECT recommended FROM recommendations WHERE user_id = ? ORDER BY created_at DESC LIMIT ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                java.util.List<String> recs = new java.util.ArrayList<>();
                while (rs.next()) {
                    recs.add(rs.getString(1));
                }
                return recs;
            }
        }
    }
}