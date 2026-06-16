package com.fitmindsync.recommendation;

import java.util.Arrays;
import java.util.List;

public class WorkoutRecommender {
    public List<String> recommend(String emotion) {
        switch (emotion.toLowerCase()) {
            case "happy":
                return Arrays.asList("Strength training", "Endurance run");
            case "sad":
                return Arrays.asList("Light stretching", "Outdoor walk");
            case "tired":
                return Arrays.asList("Yoga", "Meditation");
            case "stressed":
                return Arrays.asList("Breathing exercises", "Mindfulness session");
            case "energetic":
                return Arrays.asList("HIIT", "Cardio");
            default:
                return Arrays.asList("Balanced routine", "Light walk");
        }
    }
}