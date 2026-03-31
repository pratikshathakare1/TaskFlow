package com.infy.taskmsystem.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.*;
import java.util.UUID;

@Service
public class FileStorageService {

    @Value("${app.upload-dir}")
    private String uploadDir;

    public String store(MultipartFile file) throws Exception {
        Files.createDirectories(Path.of(uploadDir));

        String ext = file.getOriginalFilename()
                .substring(file.getOriginalFilename().lastIndexOf('.'));
        String stored = UUID.randomUUID() + ext;

        Path target = Path.of(uploadDir, stored);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        return stored;
    }
}