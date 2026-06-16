package com.fitmindsync.mood;

import javax.sound.sampled.*;

public class VoiceMoodAnalyzer {
    public MoodResult analyzeFromMic(int seconds) throws Exception {
        AudioFormat format = new AudioFormat(16000, 16, 1, true, false);
        DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);
        if (!AudioSystem.isLineSupported(info)) {
            throw new IllegalStateException("Microphone not supported");
        }
        TargetDataLine line = (TargetDataLine) AudioSystem.getLine(info);
        line.open(format);
        line.start();

        int bytesPerSecond = (int) format.getSampleRate() * format.getFrameSize();
        byte[] buffer = new byte[bytesPerSecond * seconds];
        int read = 0;
        while (read < buffer.length) {
            int r = line.read(buffer, read, Math.min(4096, buffer.length - read));
            if (r < 0) break;
            read += r;
        }
        line.stop();
        line.close();

        // Compute simple features
        double rms = computeRMS(buffer);
        double zcr = computeZCR(buffer);

        String emotion;
        if (rms > 0.08 && zcr > 0.12) {
            emotion = "energetic";
        } else if (rms < 0.03 && zcr < 0.07) {
            emotion = "tired";
        } else {
            emotion = "happy";
        }
        return new MoodResult(emotion, "Voice-derived");
    }

    private double computeRMS(byte[] audio) {
        long sumSq = 0;
        int sampleCount = audio.length / 2;
        for (int i = 0; i < audio.length - 1; i += 2) {
            int sample = ((audio[i+1] & 0xFF) << 8) | (audio[i] & 0xFF);
            if (sample > 32767) sample -= 65536; // sign
            sumSq += (long) sample * sample;
        }
        double meanSq = (double) sumSq / sampleCount;
        return Math.sqrt(meanSq) / 32768.0;
    }

    private double computeZCR(byte[] audio) {
        int zeroCrossings = 0;
        int prev = 0;
        for (int i = 0; i < audio.length - 1; i += 2) {
            int sample = ((audio[i+1] & 0xFF) << 8) | (audio[i] & 0xFF);
            if (sample > 32767) sample -= 65536;
            if (i == 0) {
                prev = sample;
            } else {
                if ((prev >= 0 && sample < 0) || (prev < 0 && sample >= 0)) zeroCrossings++;
                prev = sample;
            }
        }
        return (double) zeroCrossings / (audio.length / 2);
    }
}