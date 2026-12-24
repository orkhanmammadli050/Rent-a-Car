package com.rentacar.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import java.util.List;

@Service
public class FileStorageService {

    @Value("${file.upload-dir}")
    private String uploadDir;


    public String storeFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Fayl boş ola bilməz");
        }

        // Maksimum 5 MB
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "Şəklin ölçüsü 5 MB-dan çox ola bilməz");
        }

        String contentType = file.getContentType();

        if (contentType == null ||
                !List.of("image/jpeg", "image/png", "image/webp")
                        .contains(contentType)) {
            throw new IllegalArgumentException(
                    "Yalnız JPG, PNG və WEBP şəkilləri yükləmək olar");
        }

        String extension = switch (contentType) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> throw new IllegalArgumentException(
                    "Yanlış fayl formatı");
        };

        String newFileName = UUID.randomUUID() + extension;

        try {
            Path uploadPath = Paths.get(uploadDir)
                    .toAbsolutePath()
                    .normalize();

            Files.createDirectories(uploadPath);

            Path targetLocation = uploadPath
                    .resolve(newFileName)
                    .normalize();

            if (!targetLocation.startsWith(uploadPath)) {
                throw new IllegalArgumentException(
                        "Yanlış fayl yolu");
            }

            Files.copy(file.getInputStream(), targetLocation);

            return "/uploads/cars/" + newFileName;

        } catch (IOException e) {
            throw new RuntimeException(
                    "Fayl saxlanıla bilmədi", e);
        }
    }

}
