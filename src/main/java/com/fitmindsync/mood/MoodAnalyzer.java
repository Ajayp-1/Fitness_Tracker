package com.fitmindsync.mood;

import java.util.Properties;
import java.util.regex.Pattern;

/**
 * MoodAnalyzer with optional Stanford CoreNLP integration via reflection.
 * If CoreNLP is not available on the classpath, it gracefully falls back to
 * lightweight keyword-based heuristics for sentiment and emotion.
 */
public class MoodAnalyzer {
    private final Object pipeline;
    private final boolean coreNlpAvailable;

    public MoodAnalyzer() {
        Object pl = null;
        boolean available = false;
        try {
            Class<?> stanfordCoreNLPClass = Class.forName("edu.stanford.nlp.pipeline.StanfordCoreNLP");
            Properties props = new Properties();
            props.setProperty("annotators", "tokenize,ssplit,parse,sentiment");
            pl = stanfordCoreNLPClass.getConstructor(Properties.class).newInstance(props);
            available = true;
        } catch (Throwable t) {
            available = false;
        }
        this.pipeline = pl;
        this.coreNlpAvailable = available;
    }

    public MoodResult analyze(String text) {
        String emotion = detectEmotionHeuristic(text);
        String sentiment = coreNlpAvailable ? analyzeSentimentWithCoreNLP(text) : basicSentimentHeuristic(text);
        return new MoodResult(emotion, sentiment);
    }

    private String analyzeSentimentWithCoreNLP(String text) {
        try {
            Class<?> coreDocumentClass = Class.forName("edu.stanford.nlp.pipeline.CoreDocument");
            Object doc = coreDocumentClass.getConstructor(String.class).newInstance(text);
            Class<?> coreDocClass = Class.forName("edu.stanford.nlp.pipeline.CoreDocument");
            pipeline.getClass().getMethod("annotate", coreDocClass).invoke(pipeline, doc);
            java.util.List<?> sentences = (java.util.List<?>) coreDocumentClass.getMethod("sentences").invoke(doc);
            int total = 0;
            int count = 0;
            for (Object s : sentences) {
                String sLabel = (String) s.getClass().getMethod("sentiment").invoke(s);
                total += mapSentimentLabelToScore(sLabel);
                count++;
            }
            double avg = count == 0 ? 0 : (double) total / count;
            if (avg >= 3.5) return "Positive";
            if (avg >= 2.5) return "Neutral";
            return "Negative";
        } catch (Throwable t) {
            return basicSentimentHeuristic(text);
        }
    }

    private int mapSentimentLabelToScore(String label) {
        if (label == null) return 3; // neutral
        switch (label.toLowerCase()) {
            case "very positive": return 5;
            case "positive": return 4;
            case "neutral": return 3;
            case "negative": return 2;
            case "very negative": return 1;
            default: return 3;
        }
    }

    private String detectEmotionHeuristic(String text) {
        String lower = text == null ? "" : text.toLowerCase();
        if (Pattern.compile("\\b(stressed|anxious|overwhelmed|pressure)\\b").matcher(lower).find()) return "stressed";
        if (Pattern.compile("\\b(tired|exhausted|sleepy|fatigued)\\b").matcher(lower).find()) return "tired";
        if (Pattern.compile("\\b(energetic|excited|pumped|motivated)\\b").matcher(lower).find()) return "energetic";
        if (Pattern.compile("\\b(happy|joy|glad|cheerful|great)\\b").matcher(lower).find()) return "happy";
        if (Pattern.compile("\\b(sad|down|blue|depressed|unhappy)\\b").matcher(lower).find()) return "sad";
        // fallback to sentiment
        String sent = basicSentimentHeuristic(lower);
        if ("Negative".equalsIgnoreCase(sent)) return "sad";
        if ("Positive".equalsIgnoreCase(sent)) return "happy";
        return "tired";
    }

    private String basicSentimentHeuristic(String text) {
        int pos = 0, neg = 0;
        String t = text == null ? "" : text.toLowerCase();
        String[] posWords = {"good","great","happy","joy","love","excited","energetic","awesome","fantastic"};
        String[] negWords = {"bad","sad","tired","stressed","angry","upset","awful","terrible","depressed"};
        for (String w : posWords) { if (t.contains(w)) pos++; }
        for (String w : negWords) { if (t.contains(w)) neg++; }
        if (pos > neg) return "Positive";
        if (neg > pos) return "Negative";
        return "Neutral";
    }
}