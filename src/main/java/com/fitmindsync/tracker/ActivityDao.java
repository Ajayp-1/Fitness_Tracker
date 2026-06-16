package com.fitmindsync.tracker;

import java.sql.*;
import java.time.LocalDate;

import com.fitmindsync.db.DatabaseConnection;

public class ActivityDao {
    public void addActivity(int userId, LocalDate date, int steps, double calories, String workoutType) throws SQLException {
        String sql = "INSERT INTO activities(user_id, date, steps, calories, workout_type) VALUES(?,?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, date.toString());
            ps.setInt(3, steps);
            ps.setDouble(4, calories);
            ps.setString(5, workoutType);
            ps.executeUpdate();
        }
    }
}