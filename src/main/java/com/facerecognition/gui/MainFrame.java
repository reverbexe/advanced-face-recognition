package com.facerecognition.gui;

import com.facerecognition.core.FaceDetector;
import com.facerecognition.core.FaceRecognizer;
import com.facerecognition.model.RecognitionResult;
import com.facerecognition.util.ImageUtils;
import org.bytedeco.opencv.opencv_core.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;

import static org.bytedeco.opencv.global.opencv_imgproc.*;

/**
 * Main GUI frame for the Face Recognition System
 */
public class MainFrame extends JFrame {
    
    private static final Logger logger = LoggerFactory.getLogger(MainFrame.class);
    
    // Core components
    private FaceDetector faceDetector;
    private FaceRecognizer faceRecognizer;
    
    // GUI components
    private JPanel mainPanel;
    private JPanel controlPanel;
    private JPanel imagePanel;
    private JLabel imageLabel;
    private JTextArea resultArea;
    private JProgressBar progressBar;
    
    // Buttons
    private JButton loadImageButton;
    private JButton detectFacesButton;
    private JButton recognizeFacesButton;
    private JButton trainModelButton;
    private JButton loadModelButton;
    private JButton saveModelButton;
    
    // Menu components
    private JMenuBar menuBar;
    private JMenu fileMenu;
    private JMenu toolsMenu;
    private JMenu helpMenu;
    
    // Current image
    private Mat currentImage;
    private List<Rect> detectedFaces;
    
    public MainFrame() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }
    
    private void initializeComponents() {
        // Initialize core components
        faceDetector = new FaceDetector();
        faceRecognizer = new FaceRecognizer();
        
        // Setup main frame
        setTitle("Advanced Face Recognition System v1.0.0");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        
        // Initialize GUI components
        mainPanel = new JPanel(new BorderLayout());
        controlPanel = new JPanel();
        imagePanel = new JPanel();
        imageLabel = new JLabel();
        resultArea = new JTextArea(10, 30);
        progressBar = new JProgressBar();
        
        // Initialize buttons
        loadImageButton = new JButton("Load Image");
        detectFacesButton = new JButton("Detect Faces");
        recognizeFacesButton = new JButton("Recognize Faces");
        trainModelButton = new JButton("Train Model");
        loadModelButton = new JButton("Load Model");
        saveModelButton = new JButton("Save Model");
        
        // Setup image display
        imageLabel.setHorizontalAlignment(JLabel.CENTER);
        imageLabel.setVerticalAlignment(JLabel.CENTER);
        imageLabel.setBorder(BorderFactory.createTitledBorder("Image Preview"));
        
        // Setup result area
        resultArea.setEditable(false);
        resultArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        
        // Setup progress bar
        progressBar.setStringPainted(true);
        progressBar.setVisible(false);
        
        // Create menu bar
        setupMenuBar();
        
        logger.info("GUI components initialized");
    }
    
    private void setupMenuBar() {
        menuBar = new JMenuBar();
        
        // File menu
        fileMenu = new JMenu("File");
        fileMenu.add(new JMenuItem("Open Image")).addActionListener(e -> loadImage());
        fileMenu.add(new JMenuItem("Save Results")).addActionListener(e -> saveResults());
        fileMenu.addSeparator();
        fileMenu.add(new JMenuItem("Exit")).addActionListener(e -> System.exit(0));
        
        // Tools menu
        toolsMenu = new JMenu("Tools");
        toolsMenu.add(new JMenuItem("Settings")).addActionListener(e -> showSettings());
        toolsMenu.add(new JMenuItem("Batch Process")).addActionListener(e -> showBatchProcessor());
        
        // Help menu
        helpMenu = new JMenu("Help");
        helpMenu.add(new JMenuItem("About")).addActionListener(e -> showAbout());
        helpMenu.add(new JMenuItem("User Guide")).addActionListener(e -> showUserGuide());
        
        menuBar.add(fileMenu);
        menuBar.add(toolsMenu);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
    }
    
    private void setupLayout() {
        // Control panel layout
        controlPanel.setLayout(new FlowLayout());
        controlPanel.add(loadImageButton);
        controlPanel.add(detectFacesButton);
        controlPanel.add(recognizeFacesButton);
        controlPanel.add(new JSeparator(SwingConstants.VERTICAL));
        controlPanel.add(trainModelButton);
        controlPanel.add(loadModelButton);
        controlPanel.add(saveModelButton);
        
        // Image panel with scroll
        JScrollPane imageScrollPane = new JScrollPane(imageLabel);
        imageScrollPane.setPreferredSize(new Dimension(600, 400));
        imagePanel.add(imageScrollPane);
        
        // Result panel with scroll
        JScrollPane resultScrollPane = new JScrollPane(resultArea);
        resultScrollPane.setPreferredSize(new Dimension(400, 400));
        
        // Main layout
        mainPanel.add(controlPanel, BorderLayout.NORTH);
        mainPanel.add(imagePanel, BorderLayout.CENTER);
        mainPanel.add(resultScrollPane, BorderLayout.EAST);
        mainPanel.add(progressBar, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void setupEventHandlers() {
        loadImageButton.addActionListener(e -> loadImage());
        detectFacesButton.addActionListener(e -> detectFaces());
        recognizeFacesButton.addActionListener(e -> recognizeFaces());
        trainModelButton.addActionListener(e -> trainModel());
        loadModelButton.addActionListener(e -> loadModel());
        saveModelButton.addActionListener(e -> saveModel());
        
        // Initially disable buttons that require an image
        detectFacesButton.setEnabled(false);
        recognizeFacesButton.setEnabled(false);
        saveModelButton.setEnabled(false);
    }
    
    private void loadImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter(
            "Image Files", "jpg", "jpeg", "png", "bmp", "gif"));
        
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            
            SwingUtilities.invokeLater(() -> {
                try {
                    currentImage = ImageUtils.loadImageAsColor(selectedFile.getAbsolutePath());
                    if (!currentImage.empty()) {
                        BufferedImage bufferedImage = ImageUtils.matToBufferedImage(currentImage);
                        ImageIcon icon = new ImageIcon(bufferedImage.getScaledInstance(500, 400, Image.SCALE_SMOOTH));
                        imageLabel.setIcon(icon);
                        
                        detectFacesButton.setEnabled(true);
                        appendToResults("Image loaded: " + selectedFile.getName());
                        appendToResults("Image size: " + currentImage.cols() + "x" + currentImage.rows());
                    } else {
                        JOptionPane.showMessageDialog(this, "Could not load image", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    logger.error("Error loading image", ex);
                    JOptionPane.showMessageDialog(this, "Error loading image: " + ex.getMessage(), 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
        }
    }
    
    private void detectFaces() {
        if (currentImage == null || currentImage.empty()) {
            return;
        }
        
        SwingWorker<List<Rect>, Void> worker = new SwingWorker<List<Rect>, Void>() {
            @Override
            protected List<Rect> doInBackground() throws Exception {
                showProgress("Detecting faces...");
                return faceDetector.detectFaces(currentImage);
            }
            
            @Override
            protected void done() {
                try {
                    detectedFaces = get();
                    hideProgress();
                    
                    appendToResults("\\n=== Face Detection Results ===");
                    appendToResults("Faces detected: " + detectedFaces.size());
                    
                    if (!detectedFaces.isEmpty()) {
                        // Draw rectangles around detected faces
                        Mat displayImage = currentImage.clone();
                        for (int i = 0; i < detectedFaces.size(); i++) {
                            Rect face = detectedFaces.get(i);
                            rectangle(displayImage, face, new Scalar(0, 255, 0, 0), 2, 8, 0);
                            
                            appendToResults(String.format("Face %d: x=%d, y=%d, w=%d, h=%d", 
                                i+1, face.x(), face.y(), face.width(), face.height()));
                        }
                        
                        BufferedImage bufferedImage = ImageUtils.matToBufferedImage(displayImage);
                        ImageIcon icon = new ImageIcon(bufferedImage.getScaledInstance(500, 400, Image.SCALE_SMOOTH));
                        imageLabel.setIcon(icon);
                        
                        recognizeFacesButton.setEnabled(true);
                    }
                    
                } catch (Exception ex) {
                    logger.error("Error during face detection", ex);
                    JOptionPane.showMessageDialog(MainFrame.this, "Error detecting faces: " + ex.getMessage(), 
                        "Error", JOptionPane.ERROR_MESSAGE);
                    hideProgress();
                }
            }
        };
        
        worker.execute();
    }
    
    private void recognizeFaces() {
        if (detectedFaces == null || detectedFaces.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No faces detected. Please detect faces first.", 
                "No Faces", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (!faceRecognizer.isTrained()) {
            JOptionPane.showMessageDialog(this, "Model not trained. Please train or load a model first.", 
                "Model Not Trained", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                showProgress("Recognizing faces...");
                
                appendToResults("\\n=== Face Recognition Results ===");
                
                for (int i = 0; i < detectedFaces.size(); i++) {
                    Rect faceRect = detectedFaces.get(i);
                    Mat face = faceDetector.extractFace(currentImage, faceRect);
                    
                    if (!face.empty()) {
                        Mat processedFace = faceDetector.preprocessFace(face, new Size(100, 100));
                        RecognitionResult result = faceRecognizer.recognize(processedFace);
                        
                        appendToResults(String.format("Face %d: %s (confidence: %.2f)", 
                            i+1, result.getPredictedName(), result.getConfidence()));
                    }
                }
                
                return null;
            }
            
            @Override
            protected void done() {
                hideProgress();
            }
        };
        
        worker.execute();
    }
    
    private void trainModel() {
        JFileChooser dirChooser = new JFileChooser();
        dirChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        dirChooser.setDialogTitle("Select Training Data Directory");
        
        if (dirChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File trainingDir = dirChooser.getSelectedFile();
            
            SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    showProgress("Training model...");
                    return faceRecognizer.trainFromDirectory(trainingDir.getAbsolutePath());
                }
                
                @Override
                protected void done() {
                    try {
                        boolean success = get();
                        hideProgress();
                        
                        if (success) {
                            saveModelButton.setEnabled(true);
                            appendToResults("\\n=== Training Completed Successfully ===");
                            appendToResults("Model ready for recognition");
                            JOptionPane.showMessageDialog(MainFrame.this, "Model training completed successfully!", 
                                "Training Complete", JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            appendToResults("\\n=== Training Failed ===");
                            JOptionPane.showMessageDialog(MainFrame.this, "Model training failed. Check the logs for details.", 
                                "Training Failed", JOptionPane.ERROR_MESSAGE);
                        }
                        
                    } catch (Exception ex) {
                        logger.error("Error during training", ex);
                        hideProgress();
                        JOptionPane.showMessageDialog(MainFrame.this, "Error during training: " + ex.getMessage(), 
                            "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            
            worker.execute();
        }
    }
    
    private void loadModel() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Model File");
        
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File modelFile = fileChooser.getSelectedFile();
            
            SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    showProgress("Loading model...");
                    return faceRecognizer.loadModel(modelFile.getAbsolutePath());
                }
                
                @Override
                protected void done() {
                    try {
                        boolean success = get();
                        hideProgress();
                        
                        if (success) {
                            saveModelButton.setEnabled(true);
                            appendToResults("\\n=== Model Loaded Successfully ===");
                            appendToResults("Model ready for recognition");
                        } else {
                            appendToResults("\\n=== Model Loading Failed ===");
                            JOptionPane.showMessageDialog(MainFrame.this, "Failed to load model", 
                                "Load Error", JOptionPane.ERROR_MESSAGE);
                        }
                        
                    } catch (Exception ex) {
                        logger.error("Error loading model", ex);
                        hideProgress();
                        JOptionPane.showMessageDialog(MainFrame.this, "Error loading model: " + ex.getMessage(), 
                            "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            
            worker.execute();
        }
    }
    
    private void saveModel() {
        if (!faceRecognizer.isTrained()) {
            JOptionPane.showMessageDialog(this, "No trained model to save", 
                "No Model", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Model As");
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File saveFile = fileChooser.getSelectedFile();
            
            SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    showProgress("Saving model...");
                    return faceRecognizer.saveModel(saveFile.getAbsolutePath());
                }
                
                @Override
                protected void done() {
                    try {
                        boolean success = get();
                        hideProgress();
                        
                        if (success) {
                            appendToResults("\\n=== Model Saved Successfully ===");
                            appendToResults("Saved to: " + saveFile.getAbsolutePath());
                        } else {
                            JOptionPane.showMessageDialog(MainFrame.this, "Failed to save model", 
                                "Save Error", JOptionPane.ERROR_MESSAGE);
                        }
                        
                    } catch (Exception ex) {
                        logger.error("Error saving model", ex);
                        hideProgress();
                        JOptionPane.showMessageDialog(MainFrame.this, "Error saving model: " + ex.getMessage(), 
                            "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            
            worker.execute();
        }
    }
    
    // Utility methods
    private void showProgress(String message) {
        SwingUtilities.invokeLater(() -> {
            progressBar.setString(message);
            progressBar.setIndeterminate(true);
            progressBar.setVisible(true);
        });
    }
    
    private void hideProgress() {
        SwingUtilities.invokeLater(() -> {
            progressBar.setVisible(false);
            progressBar.setIndeterminate(false);
        });
    }
    
    private void appendToResults(String text) {
        SwingUtilities.invokeLater(() -> {
            resultArea.append(text + "\n");
            resultArea.setCaretPosition(resultArea.getDocument().getLength());
        });
    }
    
    private void saveResults() {
        JOptionPane.showMessageDialog(this, "Save results functionality will be implemented", 
            "Info", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showSettings() {
        JOptionPane.showMessageDialog(this, "Settings dialog will be implemented", 
            "Info", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showBatchProcessor() {
        JOptionPane.showMessageDialog(this, "Batch processor will be implemented", 
            "Info", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showAbout() {
        String aboutText = "Advanced Face Recognition System v1.0.0\\n\\n" +
                          "Built with Java and OpenCV\\n" +
                          "Features:\\n" +
                          "• Face Detection using Haar Cascades\\n" +
                          "• Face Recognition with LBPH, Eigenfaces, Fisherfaces\\n" +
                          "• Model Training and Persistence\\n" +
                          "• Batch Processing\\n\\n" +
                          "© 2025 Face Recognition Team";
        
        JOptionPane.showMessageDialog(this, aboutText, "About", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showUserGuide() {
        String guideText = "User Guide - Quick Start:\\n\\n" +
                          "1. Load an image using 'Load Image' button\\n" +
                          "2. Click 'Detect Faces' to find faces in the image\\n" +
                          "3. Train a model using 'Train Model' with your dataset\\n" +
                          "4. Click 'Recognize Faces' to identify people\\n\\n" +
                          "Dataset Structure:\\n" +
                          "training_data/\\n" +
                          "  ├── person1/\\n" +
                          "  │   ├── image1.jpg\\n" +
                          "  │   └── image2.jpg\\n" +
                          "  └── person2/\\n" +
                          "      ├── image1.jpg\\n" +
                          "      └── image2.jpg";
        
        JOptionPane.showMessageDialog(this, guideText, "User Guide", JOptionPane.INFORMATION_MESSAGE);
    }
}