package com.library.management.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.UUID;

@Component
public class FileUploadUtil {

    private static final Logger log = LoggerFactory.getLogger(FileUploadUtil.class);

    private final Path uploadPath;

    public FileUploadUtil(@Value("${app.upload.dir:./uploads}") String uploadDir) {
        this.uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadPath);
            Files.createDirectories(this.uploadPath.resolve("books"));
            Files.createDirectories(this.uploadPath.resolve("profiles"));
        } catch (IOException ex) {
            throw new RuntimeException("Could not create upload directories", ex);
        }
    }

    public String uploadFile(MultipartFile file, String subFolder) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        String originalFileName = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));

        try {
            if (originalFileName.contains("..")) {
                throw new RuntimeException("Invalid file path: " + originalFileName);
            }

            String fileExtension = "";
            int dotIndex = originalFileName.lastIndexOf('.');
            if (dotIndex > 0) {
                fileExtension = originalFileName.substring(dotIndex);
            }

            String newFileName = UUID.randomUUID() + fileExtension;

            Path targetPath = this.uploadPath.resolve(subFolder).resolve(newFileName);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            log.info("File uploaded successfully: {}", newFileName);
            return "/uploads/" + subFolder + "/" + newFileName;

        } catch (IOException ex) {
            log.error("Failed to upload file: {}", originalFileName, ex);
            throw new RuntimeException("Failed to upload file: " + originalFileName, ex);
        }
    }

    public void deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return;
        }

        try {
            String relativePath = fileUrl.replace("/uploads/", "");
            Path filePath = this.uploadPath.resolve(relativePath).normalize();

            if (filePath.startsWith(this.uploadPath)) {
                Files.deleteIfExists(filePath);
                log.info("File deleted successfully: {}", fileUrl);
            } else {
                log.warn("Attempted to delete file outside upload directory: {}", fileUrl);
            }
        } catch (IOException ex) {
            log.error("Failed to delete file: {}", fileUrl, ex);
        }
    }
}
