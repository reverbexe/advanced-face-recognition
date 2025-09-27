
# Advanced Face Recognition System 👤

An advanced face recognition software built with Java and OpenCV, featuring multiple detection and recognition algorithms with a user-friendly GUI interface.

![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=java&logoColor=white)
![OpenCV](https://img.shields.io/badge/OpenCV-4.6.0-5C3EE8?logo=opencv&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.6+-C71A36?logo=apache-maven&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-green)

## ✨ Features

- **Face Detection**: High-accuracy face detection using Haar cascade classifiers
- **Multiple Recognition Algorithms**:
  - LBPH (Local Binary Patterns Histograms) - Default
  - Eigenfaces (PCA-based)
  - Fisherfaces (LDA-based)
- **GUI Interface**: User-friendly Swing-based interface
- **Model Training**: Train custom models with your own datasets
- **Model Persistence**: Save and load trained models
- **Batch Processing**: Process multiple images at once
- **Real-time Processing**: Live face detection and recognition
- **Image Processing**: Advanced preprocessing and enhancement

## 🚀 Quick Start

### Prerequisites
- Java 17 or higher
- Maven 3.6+

### Installation & Running

```bash
# Clone the repository
git clone https://github.com/reverbexe/advanced-face-recognition.git
cd advanced-face-recognition

# Build the project
mvn clean compile

# Run the application
mvn exec:java -Dexec.mainClass="com.facerecognition.FaceRecognitionApp"
```

### Using JAR File
```bash
java -jar face-recognition-system-1.0.0.jar
```

## 📁 Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/
│   │       └── facerecognition/
│   │           ├── FaceRecognitionApp.java      # Main application
│   │           ├── detector/
│   │           │   └── FaceDetector.java        # Face detection logic
│   │           ├── recognizer/
│   │           │   └── FaceRecognizer.java      # Recognition algorithms
│   │           ├── gui/
│   │           │   └── MainFrame.java           # GUI components
│   │           └── util/
│   │               └── ImageUtils.java          # Image processing
│   └── resources/
│       └── haarcascades/                        # Haar cascade files
└── test/
    └── java/                                    # Unit tests
```

## 🎯 Usage Examples

### Basic Face Detection
```java
FaceDetector detector = new FaceDetector();
List<Rect> faces = detector.detectFaces("path/to/image.jpg");
```

### Training a Model
```java
FaceRecognizer recognizer = new FaceRecognizer();
recognizer.trainFromDirectory("training_data/");
recognizer.saveModel("my_model.yml");
```

### Face Recognition
```java
FaceRecognizer recognizer = new FaceRecognizer();
recognizer.loadModel("my_model.yml");
RecognitionResult result = recognizer.recognize(faceImage);
System.out.println("Recognized: " + result.getName());
```

## 📊 Training Data Structure

Organize your training data as follows:

```
training_data/
├── john_doe/
│   ├── john_1.jpg
│   ├── john_2.jpg
│   └── john_3.jpg
├── jane_smith/
│   ├── jane_1.jpg
│   └── jane_2.jpg
└── bob_johnson/
    ├── bob_1.jpg
    ├── bob_2.jpg
    └── bob_3.jpg
```

## ⚙️ Configuration

### Recognition Algorithms Comparison

| Algorithm | Best For | Threshold | Accuracy |
|-----------|----------|-----------|----------|
| **LBPH** | Varied lighting | 50.0 | High |
| **Eigenfaces** | Controlled environments | 4000.0 | Medium |
| **Fisherfaces** | Multiple people | 500.0 | High |

### Custom Parameters
```java
// Detection parameters
faceDetector.setScaleFactor(1.1);
faceDetector.setMinNeighbors(3);
faceDetector.setMinSize(new Size(30, 30));

// Recognition thresholds
faceRecognizer.setLbphThreshold(50.0);
```

## 🐛 Troubleshooting

### Common Issues

**"Could not load native library" error**
- Ensure Java and system architecture match
- Check OpenCV installation

**Poor recognition accuracy**
- Increase training dataset size (5-10 images per person)
- Improve image quality and variety
- Try different algorithms

**Out of memory errors**
```bash
java -Xmx4g -jar face-recognition-system-1.0.0.jar
```

## 🧪 Running Tests

```bash
mvn test
```

## 🤝 Contributing

We welcome contributions! Please see our [Contributing Guidelines](CONTRIBUTING.md).

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/amazing-feature`
3. Commit your changes: `git commit -m 'Add amazing feature'`
4. Push to the branch: `git push origin feature/amazing-feature`
5. Open a pull request

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- OpenCV community for computer vision libraries
- JavaCV project for Java bindings
- Contributors and testers

---

<div align="center">

**⭐ Star this repo if you find it helpful!**

[Report Bug](https://github.com/reverbexe/advanced-face-recognition/issues) • 
[Request Feature](https://github.com/reverbexe/advanced-face-recognition/issues) • 
[Contact](mailto:reverbcool@gmail.com)

</div>
```

## 🔧 **Additional Files You'll Need:**

### `pom.xml` (Maven Dependencies)
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.reverbexe</groupId>
    <artifactId>advanced-face-recognition</artifactId>
    <version>1.0.0</version>
    <packaging>jar</packaging>

    <properties>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.openpnp</groupId>
            <artifactId>opencv</artifactId>
            <version>4.6.0-0</version>
        </dependency>
        <dependency>
            <groupId>org.bytedeco</groupId>
            <artifactId>javacv-platform</artifactId>
            <version>1.5.8</version>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.11.0</version>
                <configuration>
                    <source>17</source>
                    <target>17</target>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

### `.gitignore`
```
# Maven
target/
pom.xml.tag
pom.xml.releaseBackup
pom.xml.versionsBackup
pom.xml.next

# IDE
.idea/
*.iml
*.ipr
*.iws

# OS
.DS_Store
Thumbs.db

# Logs
*.log
logs/

# Models
*.yml
*.xml

# Training data
training_data/
