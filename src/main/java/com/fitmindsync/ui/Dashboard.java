package com.fitmindsync.ui;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class Dashboard extends JPanel {
    private final JLabel moodLabel = new JLabel("Mood: -");
    private final JTextArea recommendationsArea = new JTextArea(6, 40);
    private final JTextArea statsArea = new JTextArea(6, 40);

    public Dashboard() {
        setLayout(new BorderLayout());
        JLabel header = new JLabel("Dashboard", SwingConstants.CENTER);
        header.setFont(new Font("SansSerif", Font.BOLD, 20));
        add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(3,1));
        center.add(moodLabel);
        recommendationsArea.setEditable(false);
        center.add(new JScrollPane(recommendationsArea));
        statsArea.setEditable(false);
        center.add(new JScrollPane(statsArea));

        add(center, BorderLayout.CENTER);
    }

    public void updateMood(String mood) {
        moodLabel.setText("Mood: " + mood);
    }

    public void updateRecommendations(List<String> recos) {
        recommendationsArea.setText(String.join("\n", recos));
    }
    public void updateStats(String statsText) {
        statsArea.setText(statsText);
    }
}