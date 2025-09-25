package com.facerecognition.core;

import com.facerecognition.model.RecognitionResult;
import com.facerecognition.util.ImageUtils;
import org.bytedeco.opencv.opencv_core.*;
import org.bytedeco.opencv.opencv_face.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.*;

import static org.bytedeco.opencv.global.opencv_core.*;
import static org.bytedeco.opencv.global.opencv_face.*;

/**
 * Advanced face recognizer supporting multiple algorithms
 * - LBPH (Local Binary Patterns Histograms)
 * - Eigenfaces (PCA-based)
 * - Fisherfaces (LDA-based)
 */
public class FaceRecognizer {
    
    private static final Logger logger = LoggerFactory.getLogger(FaceRecognizer.class);
    
    public enum Algorithm {
        LBPH, EIGENFACES, FISHERFACES
    }
    
    private Algorithm currentAlgorithm = Algorithm.LBPH;
    private BasicFaceRecognizer recognizer;
    private boolean isTrained = false;
    private Map<Integer, String> labelToName = new HashMap<>();
    private Map<String, Integer> nameToLabel = new HashMap<>();
    private int nextLabel = 0;
    
    // Recognition thresholds
    private double lbphThreshold = 50.0;
    private double eigenfacesThreshold = 4000.0;
    private double fisherfacesThreshold = 500.0;
    
    /**
     * Initialize face recognizer with specified algorithm
     */
    public FaceRecognizer(Algorithm algorithm) {
        this.currentAlgorithm = algorithm;
        initializeRecognizer();
    }
    
    /**
     * Default constructor using LBPH algorithm
     */
    public FaceRecognizer() {
        this(Algorithm.LBPH);
    }
    
    /**
     * Initialize the recognition algorithm
     */
    private void initializeRecognizer() {
        try {
            switch (currentAlgorithm) {
                case LBPH:
                    recognizer = LBPHFaceRecognizer.create();
                    break;
                case EIGENFACES:
                    recognizer = EigenFaceRecognizer.create();
                    break;
                case FISHERFACES:
                    recognizer = FisherFaceRecognizer.create();
                    break;
                default:
                    recognizer = LBPHFaceRecognizer.create();
                    break;
            }
            logger.info("Face recognizer initialized with {} algorithm", currentAlgorithm);
        } catch (Exception e) {
            logger.error("Failed to initialize face recognizer", e);
        }
    }
    
    /**
     * Train the recognizer with a dataset
     * 
     * @param trainingDataPath Path to training dataset directory
     * @return true if training was successful
     */
    public boolean trainFromDirectory(String trainingDataPath) {
        File dataDir = new File(trainingDataPath);
        if (!dataDir.exists() || !dataDir.isDirectory()) {
            logger.error("Training data directory does not exist: " + trainingDataPath);
            return false;
        }
        
        List<Mat> trainingImages = new ArrayList<>();
        List<Integer> labels = new ArrayList<>();
        
        // Process each person's directory
        File[] personDirs = dataDir.listFiles(File::isDirectory);
        if (personDirs == null || personDirs.length == 0) {
            logger.error("No person directories found in: " + trainingDataPath);
            return false;
        }
        
        for (File personDir : personDirs) {
            String personName = personDir.getName();
            int label = getOrCreateLabel(personName);
            
            File[] imageFiles = personDir.listFiles((dir, name) -> 
                name.toLowerCase().endsWith(".jpg") || 
                name.toLowerCase().endsWith(".jpeg") || 
                name.toLowerCase().endsWith(".png"));
            
            if (imageFiles != null) {
                for (File imageFile : imageFiles) {
                    Mat image = ImageUtils.loadImageAsGrayscale(imageFile.getAbsolutePath());
                    if (!image.empty()) {
                        trainingImages.add(image);
                        labels.add(label);
                        logger.debug("Added training image for {}: {}", personName, imageFile.getName());
                    }
                }
            }
        }
        
        if (trainingImages.isEmpty()) {
            logger.error("No valid training images found");
            return false;
        }
        
        return train(trainingImages, labels);
    }
    
    /**
     * Train the recognizer with image lists
     * 
     * @param images List of training images
     * @param labels List of corresponding labels
     * @return true if training was successful
     */
    public boolean train(List<Mat> images, List<Integer> labels) {
        if (images.isEmpty() || labels.isEmpty() || images.size() != labels.size()) {
            logger.error("Invalid training data: images and labels must have same size");
            return false;
        }
        
        try {
            // Convert to OpenCV format
            MatVector imageVector = new MatVector(images.size());
            Mat labelMat = new Mat(labels.size(), 1, CV_32SC1);
            
            for (int i = 0; i < images.size(); i++) {
                imageVector.put(i, images.get(i));
                labelMat.ptr(i, 0).put(labels.get(i));
            }
            
            // Train the recognizer
            recognizer.train(imageVector, labelMat);
            isTrained = true;
            
            logger.info("Training completed successfully with {} images and {} unique labels", 
                images.size(), new HashSet<>(labels).size());
            return true;
            
        } catch (Exception e) {
            logger.error("Error during training", e);
            return false;
        }
    }
    
    /**
     * Recognize a face in an image
     * 
     * @param faceImage The face image to recognize
     * @return Recognition result with predicted label and confidence
     */
    public RecognitionResult recognize(Mat faceImage) {
        if (!isTrained) {
            logger.warn("Recognizer not trained");
            return new RecognitionResult(-1, "Unknown", Double.MAX_VALUE);
        }
        
        if (faceImage.empty()) {
            logger.warn("Empty face image provided");
            return new RecognitionResult(-1, "Unknown", Double.MAX_VALUE);
        }
        
        try {
            // Ensure image is grayscale
            Mat grayFace = new Mat();
            if (faceImage.channels() > 1) {
                ImageUtils.convertToGrayscale(faceImage, grayFace);
            } else {
                faceImage.copyTo(grayFace);
            }
            
            // Predict
            int[] labelArray = new int[1];
            double[] confidenceArray = new double[1];
            recognizer.predict(grayFace, labelArray, confidenceArray);
            
            int predictedLabel = labelArray[0];
            double confidence = confidenceArray[0];
            
            // Check if confidence meets threshold
            boolean isRecognized = isConfidenceAboveThreshold(confidence);
            String name = isRecognized ? labelToName.getOrDefault(predictedLabel, "Unknown") : "Unknown";
            
            RecognitionResult result = new RecognitionResult(predictedLabel, name, confidence);
            result.setRecognized(isRecognized);
            
            logger.debug("Recognition result: {} (confidence: {}, recognized: {})", 
                name, confidence, isRecognized);
            
            return result;
            
        } catch (Exception e) {
            logger.error("Error during recognition", e);
            return new RecognitionResult(-1, "Unknown", Double.MAX_VALUE);
        }
    }
    
    /**
     * Batch recognize faces from multiple images
     * 
     * @param faceImages List of face images to recognize
     * @return List of recognition results
     */
    public List<RecognitionResult> recognizeBatch(List<Mat> faceImages) {
        List<RecognitionResult> results = new ArrayList<>();
        for (Mat faceImage : faceImages) {
            results.add(recognize(faceImage));
        }
        return results;
    }
    
    /**
     * Update the model with new training data
     * 
     * @param newImages New training images
     * @param newLabels Corresponding labels
     * @return true if update was successful
     */
    public boolean update(List<Mat> newImages, List<Integer> newLabels) {
        if (!isTrained) {
            return train(newImages, newLabels);
        }
        
        try {
            MatVector imageVector = new MatVector(newImages.size());
            Mat labelMat = new Mat(newLabels.size(), 1, CV_32SC1);
            
            for (int i = 0; i < newImages.size(); i++) {
                imageVector.put(i, newImages.get(i));
                labelMat.ptr(i, 0).put(newLabels.get(i));
            }
            
            recognizer.update(imageVector, labelMat);
            logger.info("Model updated with {} new images", newImages.size());
            return true;
            
        } catch (Exception e) {
            logger.error("Error during model update", e);
            return false;
        }
    }
    
    /**
     * Save the trained model to file
     * 
     * @param filePath Path where to save the model
     * @return true if save was successful
     */
    public boolean saveModel(String filePath) {
        if (!isTrained) {
            logger.error("Cannot save untrained model");
            return false;
        }
        
        try {
            recognizer.save(filePath);
            // Save label mappings
            saveLabelsMapping(filePath + ".labels");
            logger.info("Model saved to: " + filePath);
            return true;
        } catch (Exception e) {
            logger.error("Error saving model", e);
            return false;
        }
    }
    
    /**
     * Load a trained model from file
     * 
     * @param filePath Path to the saved model
     * @return true if load was successful
     */
    public boolean loadModel(String filePath) {
        try {
            recognizer.read(filePath);
            // Load label mappings
            loadLabelsMapping(filePath + ".labels");
            isTrained = true;
            logger.info("Model loaded from: " + filePath);
            return true;
        } catch (Exception e) {
            logger.error("Error loading model", e);
            return false;
        }
    }
    
    /**
     * Get or create a label for a person name
     */
    private int getOrCreateLabel(String name) {
        if (nameToLabel.containsKey(name)) {
            return nameToLabel.get(name);
        }
        
        int label = nextLabel++;
        nameToLabel.put(name, label);
        labelToName.put(label, name);
        return label;
    }
    
    /**
     * Check if confidence meets the threshold for current algorithm
     */
    private boolean isConfidenceAboveThreshold(double confidence) {
        switch (currentAlgorithm) {
            case LBPH:
                return confidence < lbphThreshold;
            case EIGENFACES:
                return confidence < eigenfacesThreshold;
            case FISHERFACES:
                return confidence < fisherfacesThreshold;
            default:
                return confidence < lbphThreshold;
        }
    }
    
    /**
     * Save label mappings to file
     */
    private void saveLabelsMapping(String filePath) {
        // Implementation for saving label mappings
        // This could be done using JSON or properties file
    }
    
    /**
     * Load label mappings from file
     */
    private void loadLabelsMapping(String filePath) {
        // Implementation for loading label mappings
        // This could be done using JSON or properties file
    }
    
    // Getters and setters
    public Algorithm getCurrentAlgorithm() { return currentAlgorithm; }
    
    public boolean isTrained() { return isTrained; }
    
    public Map<Integer, String> getLabelToName() { return new HashMap<>(labelToName); }
    
    public Map<String, Integer> getNameToLabel() { return new HashMap<>(nameToLabel); }
    
    public void setLbphThreshold(double threshold) { this.lbphThreshold = threshold; }
    public void setEigenfacesThreshold(double threshold) { this.eigenfacesThreshold = threshold; }
    public void setFisherfacesThreshold(double threshold) { this.fisherfacesThreshold = threshold; }
    
    public double getLbphThreshold() { return lbphThreshold; }
    public double getEigenfacesThreshold() { return eigenfacesThreshold; }
    public double getFisherfacesThreshold() { return fisherfacesThreshold; }
}
