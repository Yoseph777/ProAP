package edu.university.compass.fileprocessing;

import edu.university.compass.models.Complaint;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class PhotoUploadHandler {
    private static final Path UPLOAD_DIR = Paths.get("uploads/photos");
    private static final int MAX_WIDTH = 1920;
    private static final int MAX_HEIGHT = 1080;
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10 MB

    public PhotoUploadHandler() {
        try {
            Files.createDirectories(UPLOAD_DIR);
        } catch (IOException e) {
            System.err.println("Cannot create upload directory: " + e.getMessage());
        }
    }

    public boolean uploadPhoto(String complaintId, File sourceFile, Complaint complaint) {
        try {
            // Validate file
            if (!validateFile(sourceFile)) {
                return false;
            }

            // Create complaint-specific directory
            Path complaintDir = UPLOAD_DIR.resolve(complaintId);
            Files.createDirectories(complaintDir);

            // Generate unique filename
            String extension = getFileExtension(sourceFile.getName());
            String fileName = "photo_" + System.currentTimeMillis() + "." + extension;
            Path destination = complaintDir.resolve(fileName);

            // Resize and compress image
            BufferedImage originalImage = ImageIO.read(sourceFile);
            if (originalImage == null) {
                throw new IOException("Cannot read image file");
            }

            BufferedImage resizedImage = resizeImage(originalImage);
            ImageIO.write(resizedImage, extension, destination.toFile());

            // Update complaint with photo path
            complaint.setPhotoPath(destination.toString());

            // Clean up old photos (keep last 5)
            cleanupOldPhotos(complaintDir, 5);

            return true;

        } catch (IOException e) {
            System.err.println("Photo upload failed: " + e.getMessage());
            return false;
        }
    }

    private boolean validateFile(File file) {
        if (!file.exists() || !file.isFile()) {
            return false;
        }
        if (file.length() > MAX_FILE_SIZE) {
            System.err.println("File too large: " + file.length());
            return false;
        }
        String ext = getFileExtension(file.getName()).toLowerCase();
        return ext.equals("jpg") || ext.equals("jpeg") || ext.equals("png");
    }

    private BufferedImage resizeImage(BufferedImage original) {
        int width = original.getWidth();
        int height = original.getHeight();

        if (width <= MAX_WIDTH && height <= MAX_HEIGHT) {
            return original;
        }

        double scale = Math.min(
                (double) MAX_WIDTH / width,
                (double) MAX_HEIGHT / height
        );

        int newWidth = (int) (width * scale);
        int newHeight = (int) (height * scale);

        // Use TYPE_INT_ARGB to support both PNG (with alpha) and JPEG
        int imageType = original.getType() == BufferedImage.TYPE_CUSTOM
                ? BufferedImage.TYPE_INT_ARGB : original.getType();
        BufferedImage resized = new BufferedImage(newWidth, newHeight, imageType);
        Graphics2D g = resized.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(original, 0, 0, newWidth, newHeight, null);
        g.dispose();

        return resized;
    }

    private void cleanupOldPhotos(Path directory, int keepCount) throws IOException {
        if (!Files.exists(directory)) return;

        try (var files = Files.list(directory)) {
            List<Path> sortedFiles = files
                    .sorted(Comparator.comparingLong((Path p) -> {
                        try {
                            return Files.getLastModifiedTime(p).toMillis();
                        } catch (IOException e) {
                            return 0;
                        }
                    }).reversed())
                    .toList();

            for (int i = keepCount; i < sortedFiles.size(); i++) {
                Files.deleteIfExists(sortedFiles.get(i));
            }
        }
    }

    private String getFileExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        return dotIndex == -1 ? "jpg" : fileName.substring(dotIndex + 1);
    }
}