package com.fitmindsync.mood;

public class MoodResult {
    private final String emotion;
    private final String sentiment;

    public MoodResult(String emotion, String sentiment) {
        this.emotion = emotion;
        this.sentiment = sentiment;
    }

    public String getEmotion() {
        return emotion;
    }

    public String getSentiment() {
        return sentiment;
    }
}