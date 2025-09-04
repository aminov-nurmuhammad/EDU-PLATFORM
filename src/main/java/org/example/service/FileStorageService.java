package org.example.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Service
public class FileStorageService {

    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be null or empty");
        }
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String filename = UUID.randomUUID().toString() + extension;
        String mockUrl = "/uploads/" + filename;
        System.out.println("File stored: " + originalFilename + " -> " + mockUrl);
        return mockUrl;
    }

    public void delete(String fileUrl) {
        if (fileUrl != null && !fileUrl.isEmpty()) {
            System.out.println("File deleted: " + fileUrl);
        }
    }

    public boolean exists(String fileUrl) {
        return fileUrl != null && !fileUrl.isEmpty();
    }
}
