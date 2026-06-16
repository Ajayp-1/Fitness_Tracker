package com.fitmindsync.tracker;

import java.time.LocalDate;

public class ActivityTracker {
    private LocalDate date;
    private int steps;
    private double calories;
    private String workoutType;

    public ActivityTracker(LocalDate date, int steps, double calories, String workoutType) {
        this.date = date;
        this.steps = steps;
        this.calories = calories;
        this.workoutType = workoutType;
    }

    public LocalDate getDate() { return date; }
    public int getSteps() { return steps; }
    public double getCalories() { return calories; }
    public String getWorkoutType() { return workoutType; }
}