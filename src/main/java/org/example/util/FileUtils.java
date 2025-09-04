package org.example.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
public class FileUtils {

    private static final List<String> ALLOWED_IMAGE_EXTENSIONS = Arrays.asList("jpg", "jpeg", "png", "gif");
    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024;

    public static String getFileExtension(String filename) {
        if (filename == null || filename.isEmpty()) return "";
        int lastDotIndex = filename.lastIndexOf('.');
        return lastDotIndex == -1 ? "" : filename.substring(lastDotIndex + 1).toLowerCase();
    }

    public static boolean isImageFile(String filename) {
        return ALLOWED_IMAGE_EXTENSIONS.contains(getFileExtension(filename));
    }

    public static boolean isValidImageFile(MultipartFile file) {
        if (file == null || file.isEmpty() || file.getOriginalFilename() == null) return false;
        return isImageFile(file.getOriginalFilename()) && file.getSize() <= MAX_IMAGE_SIZE;
    }

    public static String generateUniqueFilename(String originalFilename) {
        String extension = getFileExtension(originalFilename);
        return extension.isEmpty() ? UUID.randomUUID().toString() : UUID.randomUUID() + "." + extension;
    }

    public static boolean createDirectoryIfNotExists(String directoryPath) {
        try {
            Path path = Paths.get(directoryPath);
            if (!Files.exists(path)) Files.createDirectories(path);
            return true;
        } catch (IOException e) {
            log.error("Failed to create directory: {}", directoryPath, e);
            return false;
        }
    }

    public static boolean deleteFileIfExists(String filePath) {
        try {
            Path path = Paths.get(filePath);
            return Files.exists(path) && Files.deleteIfExists(path);
        } catch (IOException e) {
            log.error("Failed to delete file: {}", filePath, e);
            return false;
        }
    }
}