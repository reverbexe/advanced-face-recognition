package com.facerecognition.util;

import org.bytedeco.opencv.opencv_core.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;
import java.io.File;
import java.io.IOException;

import static org.bytedeco.opencv.global.opencv_core.*;
import static org.bytedeco.opencv.global.opencv_imgcodecs.*;
import static org.bytedeco.opencv.global.opencv_imgproc.*;

/**
 * Utility class for image processing operations
 */
public class ImageUtils {
    
    private static final Logger logger = LoggerFactory.getLogger(ImageUtils.class);
    
    /**
     * Load an image as grayscale Mat
     */
    public static Mat loadImageAsGrayscale(String imagePath) {
        Mat image = imread(imagePath, IMREAD_GRAYSCALE);
        if (image.empty()) {
            logger.warn("Could not load image: " + imagePath);
        }
        return image;
    }
    
    /**
     * Load an image as color Mat
     */
    public static Mat loadImageAsColor(String imagePath) {
        Mat image = imread(imagePath, IMREAD_COLOR);
        if (image.empty()) {
            logger.warn("Could not load image: " + imagePath);
        }
        return image;
    }
    
    /**
     * Convert color image to grayscale
     */
    public static void convertToGrayscale(Mat colorImage, Mat grayImage) {
        if (colorImage.channels() > 1) {
            cvtColor(colorImage, grayImage, COLOR_BGR2GRAY);
        } else {
            colorImage.copyTo(grayImage);
        }
    }
    
    /**
     * Resize image to specified dimensions
     */
    public static Mat resizeImage(Mat image, int width, int height) {
        Mat resized = new Mat();
        resize(image, resized, new Size(width, height));
        return resized;
    }
    
    /**
     * Normalize image for better recognition
     */
    public static Mat normalizeImage(Mat image) {
        Mat normalized = new Mat();
        normalize(image, normalized, 0, 255, NORM_MINMAX, CV_8UC1, new Mat());
        return normalized;
    }
    
    /**
     * Apply histogram equalization
     */
    public static Mat equalizeHistogram(Mat image) {
        Mat equalized = new Mat();
        equalizeHist(image, equalized);
        return equalized;
    }
    
    /**
     * Save Mat as image file
     */
    public static boolean saveImage(Mat image, String filePath) {
        return imwrite(filePath, image);
    }
    
    /**
     * Convert Mat to BufferedImage for Swing display
     */
    public static BufferedImage matToBufferedImage(Mat mat) {
        int type = BufferedImage.TYPE_BYTE_GRAY;
        if (mat.channels() > 1) {
            type = BufferedImage.TYPE_3BYTE_BGR;
        }
        
        int bufferSize = mat.channels() * mat.cols() * mat.rows();
        byte[] buffer = new byte[bufferSize];
        mat.data().get(buffer); // Get all pixels
        
        BufferedImage image = new BufferedImage(mat.cols(), mat.rows(), type);
        final byte[] targetPixels = ((DataBufferByte) image.getRaster().getDataBuffer()).getData();
        System.arraycopy(buffer, 0, targetPixels, 0, buffer.length);
        
        return image;
    }
    
    /**
     * Convert BufferedImage to Mat
     */
    public static Mat bufferedImageToMat(BufferedImage image) {
        byte[] pixels = new byte[image.getWidth() * image.getHeight() * image.getColorModel().getNumComponents()];
        image.getRaster().getDataElements(0, 0, image.getWidth(), image.getHeight(), pixels);
        
        Mat mat = new Mat(image.getHeight(), image.getWidth(), CV_8UC3);
        mat.data().put(pixels);
        
        return mat;
    }
    
    /**
     * Check if image file is valid
     */
    public static boolean isValidImageFile(String filePath) {
        try {
            File file = new File(filePath);
            if (!file.exists() || !file.isFile()) {
                return false;
            }
            
            BufferedImage image = ImageIO.read(file);
            return image != null;
            
        } catch (IOException e) {
            return false;
        }
    }
    
    /**
     * Get image dimensions
     */
    public static Size getImageSize(String imagePath) {
        Mat image = imread(imagePath, IMREAD_UNCHANGED);
        if (image.empty()) {
            return new Size(0, 0);
        }
        return new Size(image.cols(), image.rows());
    }
    
    /**
     * Apply Gaussian blur to reduce noise
     */
    public static Mat applyGaussianBlur(Mat image, Size kernelSize, double sigmaX) {
        Mat blurred = new Mat();
        GaussianBlur(image, blurred, kernelSize, sigmaX);
        return blurred;
    }
    
    /**
     * Crop image to specified rectangle
     */
    public static Mat cropImage(Mat image, Rect cropRect) {
        // Ensure crop rectangle is within image bounds
        Rect boundedRect = new Rect(
            Math.max(0, cropRect.x()),
            Math.max(0, cropRect.y()),
            Math.min(cropRect.width(), image.cols() - cropRect.x()),
            Math.min(cropRect.height(), image.rows() - cropRect.y())
        );
        
        Mat cropped = new Mat(image, boundedRect);
        Mat result = new Mat();
        cropped.copyTo(result);
        return result;
    }
    
    /**
     * Rotate image by specified angle
     */
    public static Mat rotateImage(Mat image, double angle) {
        Point2f center = new Point2f(image.cols() / 2.0f, image.rows() / 2.0f);
        Mat rotationMatrix = getRotationMatrix2D(center, angle, 1.0);
        
        Mat rotated = new Mat();
        warpAffine(image, rotated, rotationMatrix, new Size(image.cols(), image.rows()));
        
        return rotated;
    }
}