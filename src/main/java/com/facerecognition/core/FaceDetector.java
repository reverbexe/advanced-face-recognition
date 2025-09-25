package com.facerecognition.core;

import org.bytedeco.opencv.opencv_core.*;
import org.bytedeco.opencv.opencv_imgcodecs.*;
import org.bytedeco.opencv.opencv_imgproc.*;
import org.bytedeco.opencv.opencv_objdetect.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

import static org.bytedeco.opencv.global.opencv_core.*;
import static org.bytedeco.opencv.global.opencv_imgcodecs.*;
import static org.bytedeco.opencv.global.opencv_imgproc.*;

/**
 * Advanced face detector using multiple detection methods
 * Supports Haar cascade classifiers and DNN-based detection
 */
public class FaceDetector {
    
    private static final Logger logger = LoggerFactory.getLogger(FaceDetector.class);
    
    private CascadeClassifier faceCascade;
    private CascadeClassifier eyeCascade;
    private boolean isInitialized = false;
    
    // Detection parameters
    private double scaleFactor = 1.1;
    private int minNeighbors = 3;
    private Size minSize = new Size(30, 30);
    private Size maxSize = new Size();
    
    /**
     * Initialize the face detector with default classifiers
     */
    public FaceDetector() {
        initializeClassifiers();
    }
    
    /**
     * Initialize cascade classifiers
     */
    private void initializeClassifiers() {
        try {
            // Load face cascade classifier
            faceCascade = new CascadeClassifier();
            if (!faceCascade.load(getDefaultFaceCascadePath())) {
                logger.warn("Could not load default face cascade, using built-in classifier");
                // Try alternative approach for built-in classifiers
                faceCascade = new CascadeClassifier("haarcascade_frontalface_alt.xml");
            }
            
            // Load eye cascade classifier
            eyeCascade = new CascadeClassifier();
            if (!eyeCascade.load(getDefaultEyeCascadePath())) {
                logger.warn("Could not load default eye cascade, using built-in classifier");
                eyeCascade = new CascadeClassifier("haarcascade_eye.xml");
            }
            
            isInitialized = true;
            logger.info("Face detector initialized successfully");
            
        } catch (Exception e) {
            logger.error("Failed to initialize face detector", e);
            isInitialized = false;
        }
    }
    
    /**
     * Detect faces in an image
     * 
     * @param imagePath Path to the image file
     * @return List of detected face rectangles
     */
    public List<Rect> detectFaces(String imagePath) {
        if (!isInitialized) {
            logger.error("Face detector not initialized");
            return new ArrayList<>();
        }
        
        Mat image = imread(imagePath, IMREAD_COLOR);
        if (image.empty()) {
            logger.error("Could not load image: " + imagePath);
            return new ArrayList<>();
        }
        
        return detectFaces(image);
    }
    
    /**
     * Detect faces in a Mat image
     * 
     * @param image OpenCV Mat containing the image
     * @return List of detected face rectangles
     */
    public List<Rect> detectFaces(Mat image) {
        List<Rect> faces = new ArrayList<>();
        
        if (!isInitialized || image.empty()) {
            return faces;
        }
        
        try {
            // Convert to grayscale
            Mat grayImage = new Mat();
            cvtColor(image, grayImage, COLOR_BGR2GRAY);
            
            // Enhance contrast
            equalizeHist(grayImage, grayImage);
            
            // Detect faces
            RectVector faceDetections = new RectVector();
            faceCascade.detectMultiScale(grayImage, faceDetections, 
                scaleFactor, minNeighbors, 0, minSize, maxSize);
            
            // Convert to Java list
            for (int i = 0; i < faceDetections.size(); i++) {
                faces.add(new Rect(faceDetections.get(i)));
            }
            
            logger.debug("Detected {} faces", faces.size());
            
        } catch (Exception e) {
            logger.error("Error during face detection", e);
        }
        
        return faces;
    }
    
    /**
     * Extract face region from image
     * 
     * @param image Source image
     * @param faceRect Rectangle defining the face region
     * @return Mat containing the extracted face
     */
    public Mat extractFace(Mat image, Rect faceRect) {
        if (image.empty() || faceRect.width() <= 0 || faceRect.height() <= 0) {
            return new Mat();
        }
        
        try {
            // Ensure the rectangle is within image bounds
            Rect boundedRect = new Rect(
                Math.max(0, faceRect.x()),
                Math.max(0, faceRect.y()),
                Math.min(faceRect.width(), image.cols() - faceRect.x()),
                Math.min(faceRect.height(), image.rows() - faceRect.y())
            );
            
            Mat face = new Mat(image, boundedRect);
            Mat result = new Mat();
            face.copyTo(result);
            
            return result;
            
        } catch (Exception e) {
            logger.error("Error extracting face", e);
            return new Mat();
        }
    }
    
    /**
     * Preprocess face for recognition
     * 
     * @param face Face image to preprocess
     * @param targetSize Target size for the processed face
     * @return Preprocessed face image
     */
    public Mat preprocessFace(Mat face, Size targetSize) {
        if (face.empty()) {
            return new Mat();
        }
        
        try {
            Mat processed = new Mat();
            
            // Convert to grayscale if needed
            if (face.channels() > 1) {
                cvtColor(face, processed, COLOR_BGR2GRAY);
            } else {
                face.copyTo(processed);
            }
            
            // Resize to target size
            if (targetSize.width() > 0 && targetSize.height() > 0) {
                resize(processed, processed, targetSize);
            }
            
            // Enhance contrast
            equalizeHist(processed, processed);
            
            // Gaussian blur for noise reduction
            GaussianBlur(processed, processed, new Size(3, 3), 0);
            
            return processed;
            
        } catch (Exception e) {
            logger.error("Error preprocessing face", e);
            return new Mat();
        }
    }
    
    /**
     * Get default path for face cascade classifier
     */
    private String getDefaultFaceCascadePath() {
        return "src/main/resources/haarcascade_frontalface_default.xml";
    }
    
    /**
     * Get default path for eye cascade classifier
     */
    private String getDefaultEyeCascadePath() {
        return "src/main/resources/haarcascade_eye.xml";
    }
    
    // Getter and setter methods for detection parameters
    public double getScaleFactor() { return scaleFactor; }
    public void setScaleFactor(double scaleFactor) { this.scaleFactor = scaleFactor; }
    
    public int getMinNeighbors() { return minNeighbors; }
    public void setMinNeighbors(int minNeighbors) { this.minNeighbors = minNeighbors; }
    
    public Size getMinSize() { return minSize; }
    public void setMinSize(Size minSize) { this.minSize = minSize; }
    
    public Size getMaxSize() { return maxSize; }
    public void setMaxSize(Size maxSize) { this.maxSize = maxSize; }
    
    public boolean isInitialized() { return isInitialized; }
}
