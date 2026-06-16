package com.fitmindsync;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

import com.fitmindsync.mood.MoodAnalyzer;
import com.fitmindsync.recommendation.WorkoutRecommender;
import com.fitmindsync.ui.Dashboard;
import com.fitmindsync.db.DatabaseInitializer;
import com.fitmindsync.auth.AuthService;

public class FitMindSyncApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("FitMindSync – Emotion-Aware Fitness Tracker");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1000, 700);
            frame.setLocationRelativeTo(null);

            // Main menu panel
            JPanel mainPanel = new JPanel(new BorderLayout());
            JLabel title = new JLabel("FitMindSync – Emotion-Aware Fitness Tracker", SwingConstants.CENTER);
            title.setFont(new Font("SansSerif", Font.BOLD, 24));
            mainPanel.add(title, BorderLayout.NORTH);

            JPanel menuPanel = new JPanel(new GridLayout(2, 2, 12, 12));
            JButton loginBtn = new JButton("Log in / Register");
            JButton logMoodBtn = new JButton("Log Today’s Mood or Activity");
            JButton viewRecoBtn = new JButton("View Recommended Workout");
            JButton viewStatsBtn = new JButton("View Fitness + Emotion Statistics");

            menuPanel.add(loginBtn);
            menuPanel.add(logMoodBtn);
            menuPanel.add(viewRecoBtn);
            menuPanel.add(viewStatsBtn);

            mainPanel.add(menuPanel, BorderLayout.CENTER);
            frame.setContentPane(mainPanel);

            // Stub actions
            final Integer[] currentUserId = {null};
            AuthService authService = new AuthService();
            loginBtn.addActionListener((ActionEvent e) -> {
                String[] options = {"Register", "Login"};
                int choice = JOptionPane.showOptionDialog(frame, "Choose action", "Auth", JOptionPane.DEFAULT_OPTION,
                        JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
                if (choice == 0) {
                    String username = JOptionPane.showInputDialog(frame, "Username:");
                    String password = JOptionPane.showInputDialog(frame, "Password:");
                    String goal = JOptionPane.showInputDialog(frame, "Fitness goal (optional):");
                    boolean ok = authService.register(username, password, goal);
                    JOptionPane.showMessageDialog(frame, ok ? "Registered!" : "Registration failed");
                } else if (choice == 1) {
                    String username = JOptionPane.showInputDialog(frame, "Username:");
                    String password = JOptionPane.showInputDialog(frame, "Password:");
                    Integer userId = authService.login(username, password);
                    JOptionPane.showMessageDialog(frame, userId != null ? "Logged in as #" + userId : "Login failed");
                     if (userId != null) currentUserId[0] = userId;
                }
            });
            Dashboard dashboard = new Dashboard();
            mainPanel.add(dashboard, BorderLayout.SOUTH);

            MoodAnalyzer moodAnalyzer = new MoodAnalyzer();
            com.fitmindsync.mood.VoiceMoodAnalyzer voiceMoodAnalyzer = new com.fitmindsync.mood.VoiceMoodAnalyzer();
            com.fitmindsync.mood.MoodDao moodDao = new com.fitmindsync.mood.MoodDao();
            com.fitmindsync.tracker.ActivityDao activityDao = new com.fitmindsync.tracker.ActivityDao();
            com.fitmindsync.recommendation.RecommendationDao recoDao = new com.fitmindsync.recommendation.RecommendationDao();
            WorkoutRecommender recommender = new WorkoutRecommender();

            DatabaseInitializer.initialize();
            logMoodBtn.addActionListener((ActionEvent e) -> {
                if (currentUserId[0] == null) {
                    JOptionPane.showMessageDialog(frame, "Please login first.");
                    return;
                }
                Object[] actions = {"Log Mood", "Log Activity"};
                int action = JOptionPane.showOptionDialog(frame, "What would you like to log?", "Log",
                        JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, actions, actions[0]);
                if (action == 1) {
                    // Log Activity flow
                    try {
                        String stepsStr = JOptionPane.showInputDialog(frame, "Steps today:", "5000");
                        if (stepsStr == null) return;
                        int steps = Integer.parseInt(stepsStr.trim());
                        String caloriesStr = JOptionPane.showInputDialog(frame, "Calories burned:", "300");
                        if (caloriesStr == null) return;
                        double calories = Double.parseDouble(caloriesStr.trim());
                        String workoutType = JOptionPane.showInputDialog(frame, "Workout type:", "Cardio");
                        if (workoutType == null || workoutType.isBlank()) workoutType = "Unknown";
                        activityDao.addActivity(currentUserId[0], java.time.LocalDate.now(), steps, calories, workoutType);
                        JOptionPane.showMessageDialog(frame, "Activity logged successfully!");
                    } catch (NumberFormatException nfe) {
                        JOptionPane.showMessageDialog(frame, "Please enter valid numbers for steps and calories.");
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(frame, "Failed to save activity");
                    }
                    return;
                }
                // Mood flow (text or voice)
                Object[] methods = {"Text", "Voice (3s)"};
                int method = JOptionPane.showOptionDialog(frame, "Log mood via text or voice?", "Log Mood",
                        JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, methods, methods[0]);
                String text = null;
                com.fitmindsync.mood.MoodResult result = null;
                if (method == 1) {
                    try {
                        result = voiceMoodAnalyzer.analyzeFromMic(3);
                        text = "[voice]";
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(frame, "Voice capture failed; falling back to text.");
                    }
                }
                if (result == null) {
                    text = JOptionPane.showInputDialog(frame, "Describe how you feel today:");
                    if (text == null || text.isBlank()) return;
                    result = moodAnalyzer.analyze(text);
                }
                String mood = result.getEmotion();
                dashboard.updateMood(mood);
                java.util.List<String> recs = recommender.recommend(mood);
                dashboard.updateRecommendations(recs);
                try {
                    int moodId = moodDao.addMood(currentUserId[0], text, result.getEmotion(), result.getSentiment(), java.time.LocalDateTime.now().toString());
                    for (String r : recs) {
                        recoDao.addRecommendation(currentUserId[0], moodId, r, java.time.LocalDateTime.now().toString());
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(frame, "Failed to save mood/recommendations");
                }
            });
            viewRecoBtn.addActionListener((ActionEvent e) -> {
                if (currentUserId[0] == null) {
                    JOptionPane.showMessageDialog(frame, "Please login first.");
                    return;
                }
                try {
                    java.util.List<String> recent = recoDao.getRecentRecommendations(currentUserId[0], 10);
                    if (recent.isEmpty()) {
                        JOptionPane.showMessageDialog(frame, "No saved recommendations yet. Log your mood to generate some!");
                    } else {
                        dashboard.updateRecommendations(recent);
                        JOptionPane.showMessageDialog(frame, "Showing your most recent recommendations in the dashboard.");
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(frame, "Failed to load recommendations");
                }
            });
            viewStatsBtn.addActionListener((ActionEvent e) -> {
                if (currentUserId[0] == null) {
                    JOptionPane.showMessageDialog(frame, "Please login first.");
                    return;
                }
                try {
                    java.util.Map<String, Integer> counts = moodDao.getEmotionCounts(currentUserId[0]);
                    java.util.List<String> recentSentiments = moodDao.getRecentSentiments(currentUserId[0], 10);
                    StringBuilder sb = new StringBuilder();
                    sb.append("Emotion counts for you:\n");
                    for (java.util.Map.Entry<String, Integer> en : counts.entrySet()) {
                        sb.append(" - ").append(en.getKey()).append(": ").append(en.getValue()).append("\n");
                    }
                    sb.append("\nRecent sentiments: ");
                    sb.append(String.join(", ", recentSentiments));
                    dashboard.updateStats(sb.toString());
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(frame, "Failed to load stats");
                }
            });

            frame.setVisible(true);
        });
    }
}