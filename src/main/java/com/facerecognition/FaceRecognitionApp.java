package com.facerecognition;

import com.facerecognition.gui.MainFrame;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;

/**
 * Main application class for the Advanced Face Recognition System
 * 
 * This application provides comprehensive face recognition capabilities including:
 * - Face detection using Haar cascades and DNN models
 * - Face recognition using multiple algorithms (LBPH, Eigenfaces, Fisherfaces)
 * - Training dataset management
 * - Real-time face recognition from camera
 * - Batch processing of images
 * 
 * @author Face Recognition Team
 * @version 1.0.0
 */
public class FaceRecognitionApp {
    
    private static final Logger logger = LoggerFactory.getLogger(FaceRecognitionApp.class);
    
    public static void main(String[] args) {
        logger.info("Starting Advanced Face Recognition System v1.0.0");
        
        try {
            // Set system look and feel
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeel());
            
            // Create and display the main application window
            SwingUtilities.invokeLater(() -> {
                try {
                    MainFrame mainFrame = new MainFrame();
                    mainFrame.setVisible(true);
                    logger.info("Application GUI initialized successfully");
                } catch (Exception e) {
                    logger.error("Failed to initialize application GUI", e);
                    JOptionPane.showMessageDialog(null, 
                        "Failed to start application: " + e.getMessage(),
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                    System.exit(1);
                }
            });
            
        } catch (Exception e) {
            logger.error("Failed to start application", e);
            JOptionPane.showMessageDialog(null, 
                "Failed to start application: " + e.getMessage(),
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
}
