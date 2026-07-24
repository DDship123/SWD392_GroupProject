package com.sportbike.marketplace.service.impl;

import com.sportbike.marketplace.service.FileStorageService;


import com.sportbike.marketplace.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageServiceImpl implements FileStorageService {
    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg", "image/png", "image/webp", "video/mp4", "application/pdf");
    private final Path root;

    public FileStorageServiceImpl(@Value("${app.storage.upload-dir}") String uploadDir) {
        try {
            this.root = Path.of(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(root);
        } catch (IOException ex) {
            throw new IllegalStateException("Không thể tạo thư mục upload", ex);
        }
    }

    public String store(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException("File upload rỗng");
        }
        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw new BusinessException("Định dạng file không được hỗ trợ");
        }
        String original = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
        String extension = extension(original);
        String fileName = UUID.randomUUID() + extension;
        Path target = root.resolve(fileName).normalize();
        if (!target.startsWith(root)) {
            throw new BusinessException("Tên file không hợp lệ");
        }
        try (var input = file.getInputStream()) {
            Files.copy(input, target, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + fileName;
        } catch (IOException ex) {
            throw new BusinessException("Không thể lưu file");
        }
    }

    private String extension(String fileName) {
        int index = fileName.lastIndexOf('.');
        if (index < 0) {
            return "";
        }
        return fileName.substring(index).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9.]", "");
    }
}
