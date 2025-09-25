package com.facerecognition.model;

/**
 * Represents the result of a face recognition operation
 */
public class RecognitionResult {
    
    private int predictedLabel;
    private String predictedName;
    private double confidence;
    private boolean isRecognized;
    private long timestamp;
    
    public RecognitionResult(int predictedLabel, String predictedName, double confidence) {
        this.predictedLabel = predictedLabel;
        this.predictedName = predictedName;
        this.confidence = confidence;
        this.isRecognized = false;
        this.timestamp = System.currentTimeMillis();
    }
    
    // Getters and setters
    public int getPredictedLabel() { return predictedLabel; }
    public void setPredictedLabel(int predictedLabel) { this.predictedLabel = predictedLabel; }
    
    public String getPredictedName() { return predictedName; }
    public void setPredictedName(String predictedName) { this.predictedName = predictedName; }
    
    public double getConfidence() { return confidence; }
    public void setConfidence(double confidence) { this.confidence = confidence; }
    
    public boolean isRecognized() { return isRecognized; }
    public void setRecognized(boolean recognized) { this.isRecognized = recognized; }
    
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    
    @Override
    public String toString() {
        return String.format("RecognitionResult{name='%s', confidence=%.2f, recognized=%s}", 
            predictedName, confidence, isRecognized);
    }
}
