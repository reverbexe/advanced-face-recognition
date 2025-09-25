# Advanced Face Recognition System

An advanced face recognition software built with Java and OpenCV, featuring multiple detection and recognition algorithms with a user-friendly GUI interface.

## Features

- **Face Detection**: High-accuracy face detection using Haar cascade classifiers
- **Face Recognition**: Multiple algorithms support:
  - LBPH (Local Binary Patterns Histograms) - Default
  - Eigenfaces (PCA-based)
  - Fisherfaces (LDA-based)
- **GUI Interface**: User-friendly Swing-based interface
- **Model Training**: Train custom models with your own datasets
- **Model Persistence**: Save and load trained models
- **Batch Processing**: Process multiple images at once
- **Real-time Processing**: Live face detection and recognition
- **Image Processing**: Advanced preprocessing and enhancement

## Screenshots

![Main Interface](docs/images/main_interface.png)
*Main application interface with face detection results*

## Requirements

### System Requirements
- Java 8 or higher
- Windows 10/11, macOS 10.14+, or Linux Ubuntu 18.04+
- Minimum 4GB RAM (8GB recommended)
- 1GB free disk space

### Dependencies
- JavaCV 1.5.8
- OpenCV 4.6.0
- SLF4J for logging
- Jackson for JSON processing
- Maven for dependency management

## Installation

### Option 1: Using Maven (Recommended)

1. **Clone the repository**:
   ```bash
   git clone https://github.com/yourusername/face-recognition-system.git
   cd face-recognition-system
   ```

2. **Install Maven** (if not already installed):
   - Windows: Download from [Apache Maven](https://maven.apache.org/download.cgi)
   - macOS: `brew install maven`
   - Linux: `sudo apt install maven`

3. **Build the project**:
   ```bash
   mvn clean compile
   ```

4. **Run the application**:
   ```bash
   mvn exec:java -Dexec.mainClass="com.facerecognition.FaceRecognitionApp"
   ```

### Option 2: Using JAR file

1. Download the latest release JAR file from the [Releases](https://github.com/yourusername/face-recognition-system/releases) page.

2. Run the application:
   ```bash
   java -jar face-recognition-system-1.0.0.jar
   ```

## Quick Start Guide

### 1. Load an Image
- Click the **"Load Image"** button or use `File > Open Image`
- Select an image file (JPG, PNG, BMP, GIF supported)
- The image will be displayed in the preview panel

### 2. Detect Faces
- With an image loaded, click **"Detect Faces"**
- The system will identify and highlight all faces in the image
- Detection results will be shown in the results panel

### 3. Train a Model
- Organize your training data in the following structure:
  ```
  training_data/
  ├── person1/
  │   ├── image1.jpg
  │   ├── image2.jpg
  │   └── image3.jpg
  ├── person2/
  │   ├── image1.jpg
  │   └── image2.jpg
  └── person3/
      ├── image1.jpg
      ├── image2.jpg
      └── image3.jpg
  ```
- Click **"Train Model"** and select your training data directory
- Wait for training to complete (this may take several minutes)

### 4. Recognize Faces
- After training a model or loading a pre-trained model
- Load an image and detect faces
- Click **"Recognize Faces"** to identify people in the image

### 5. Save/Load Models
- **Save Model**: After training, click "Save Model" to store the trained model
- **Load Model**: Load a previously saved model using "Load Model"

## Dataset Preparation

### Training Data Structure
```
training_data/
├── john_doe/
│   ├── john_1.jpg
│   ├── john_2.jpg
│   ├── john_3.jpg
│   └── john_4.jpg
├── jane_smith/
│   ├── jane_1.jpg
│   ├── jane_2.jpg
│   └── jane_3.jpg
└── bob_johnson/
    ├── bob_1.jpg
    ├── bob_2.jpg
    ├── bob_3.jpg
    └── bob_4.jpg
```

### Best Practices for Training Data

1. **Multiple Images per Person**: Use 5-10 images per person for better accuracy
2. **Varied Conditions**: Include images with different:
   - Lighting conditions
   - Facial expressions
   - Angles (frontal, slight profile)
   - Backgrounds
3. **Image Quality**: Use high-quality images (minimum 100x100 pixels)
4. **Consistent Naming**: Use descriptive folder names (person names)

## Configuration

### Recognition Algorithms

The system supports three recognition algorithms:

1. **LBPH (Local Binary Patterns Histograms)** - Default
   - Best for varied lighting conditions
   - Threshold: 50.0 (lower = more strict)

2. **Eigenfaces (PCA-based)**
   - Good for controlled environments
   - Threshold: 4000.0

3. **Fisherfaces (LDA-based)**
   - Best for multiple people recognition
   - Threshold: 500.0

### Adjusting Parameters

You can modify detection and recognition parameters in the settings:

```java
// Face detection parameters
faceDetector.setScaleFactor(1.1);    // Detection scale factor
faceDetector.setMinNeighbors(3);     // Minimum neighbors
faceDetector.setMinSize(new Size(30, 30));  // Minimum face size

// Recognition thresholds
faceRecognizer.setLbphThreshold(50.0);
faceRecognizer.setEigenfacesThreshold(4000.0);
faceRecognizer.setFisherfacesThreshold(500.0);
```

## API Documentation

### Core Classes

#### FaceDetector
```java
FaceDetector detector = new FaceDetector();
List<Rect> faces = detector.detectFaces(imagePath);
Mat face = detector.extractFace(image, faceRect);
Mat processed = detector.preprocessFace(face, new Size(100, 100));
```

#### FaceRecognizer
```java
FaceRecognizer recognizer = new FaceRecognizer();
boolean success = recognizer.trainFromDirectory("path/to/training/data");
RecognitionResult result = recognizer.recognize(faceImage);
recognizer.saveModel("model.yml");
recognizer.loadModel("model.yml");
```

#### ImageUtils
```java
Mat image = ImageUtils.loadImageAsGrayscale("image.jpg");
BufferedImage buffered = ImageUtils.matToBufferedImage(mat);
boolean valid = ImageUtils.isValidImageFile("image.jpg");
```

## Troubleshooting

### Common Issues

1. **"Could not load native library" error**
   - Ensure Java and system architecture match (32-bit vs 64-bit)
   - Check JavaCV installation

2. **Face detection not working**
   - Verify image quality and lighting
   - Try adjusting detection parameters
   - Check if faces are large enough (minimum 30x30 pixels)

3. **Poor recognition accuracy**
   - Increase training dataset size
   - Improve training data quality
   - Adjust recognition thresholds
   - Try different algorithms

4. **Out of memory errors**
   - Increase JVM heap size: `java -Xmx4g -jar app.jar`
   - Reduce image sizes
   - Process images in batches

### Performance Optimization

1. **Image Preprocessing**:
   - Resize large images before processing
   - Use grayscale images when possible
   - Apply histogram equalization for better contrast

2. **Training Optimization**:
   - Use consistent image sizes in training data
   - Remove poor quality images
   - Balance the number of images per person

## Building from Source

### Prerequisites
- JDK 8 or higher
- Maven 3.6 or higher
- Git

### Build Steps
```bash
git clone https://github.com/yourusername/face-recognition-system.git
cd face-recognition-system
mvn clean compile
mvn package
```

### Running Tests
```bash
mvn test
```

### Creating Distribution
```bash
mvn clean package shade:shade
```

## Contributing

We welcome contributions! Please follow these steps:

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/new-feature`
3. Commit your changes: `git commit -am 'Add new feature'`
4. Push to the branch: `git push origin feature/new-feature`
5. Submit a pull request

### Development Guidelines
- Follow Java coding conventions
- Add unit tests for new functionality
- Update documentation for API changes
- Ensure all tests pass before submitting PR

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Acknowledgments

- OpenCV community for computer vision libraries
- JavaCV project for Java bindings
- SLF4J team for logging framework

## Support

- **Issues**: [GitHub Issues](https://github.com/yourusername/face-recognition-system/issues)
- **Documentation**: [Wiki](https://github.com/yourusername/face-recognition-system/wiki)
- **Email**: support@facerecognition.com

## Changelog

### Version 1.0.0 (2025-01-25)
- Initial release
- Face detection using Haar cascades
- Multiple recognition algorithms (LBPH, Eigenfaces, Fisherfaces)
- GUI interface with Swing
- Model training and persistence
- Batch processing support
- Comprehensive documentation

---

**Note**: This software is for educational and research purposes. For production use, consider additional security measures and compliance with privacy regulations.