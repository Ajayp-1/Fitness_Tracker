# FitMindSync – Emotion-Aware Fitness Tracker

FitMindSync is a Java-based fitness tracker with an innovative mood-aware recommendation system. It analyzes user text input to detect emotions and suggests workouts accordingly.

Features
- User registration and login
- Daily activity tracking (steps, calories, workouts)
- Mood detection using Stanford CoreNLP sentiment analysis + keyword heuristics
- Emotion-based workout recommendations
- Simple Swing UI dashboard
- SQLite DB with JDBC

Tech Stack
- Java 17
- Swing
- Stanford CoreNLP (sentiment)
- SQLite via JDBC
- Maven (shade plugin for fat JAR)

Run Locally
1. Ensure Java 17+ and Maven installed. If Maven isn't available, you can run from IDE (IntelliJ) using the main class com.fitmindsync.FitMindSyncApp.
2. Build: `mvn -q -e -DskipTests package`
3. Run: `java -jar target/fitmindsync-1.0.0-shaded.jar`

Voice Mood Feature
- You can log mood using a short 3-second microphone capture. The app derives simple audio features (RMS, zero-crossing rate) to infer energetic/tired/happy.
- If microphone capture fails, it falls back to text input.

Project Structure
- src/main/java/com/fitmindsync/...
- src/main/resources/schema.sql

License: MIT