package com.nguyenduchoc.bt8.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ImageStorageService {
    private final Path uploadDir;

    public ImageStorageService(@Value("${app.upload-dir:uploads/products}") String uploadDir) {
        this.uploadDir = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    public String save(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        if (file.getSize() > 5L * 1024 * 1024) {
            throw new IllegalArgumentException("Ảnh không được vượt quá 5 MB");
        }
        try {
            byte[] header;
            try (InputStream stream = file.getInputStream()) {
                header = stream.readNBytes(12);
            }
            String extension = detectExtension(header);
            if (extension == null) {
                throw new IllegalArgumentException("Chỉ chấp nhận ảnh JPG, PNG hoặc WEBP");
            }
            Files.createDirectories(uploadDir);
            String fileName = UUID.randomUUID() + extension;
            Path destination = uploadDir.resolve(fileName);
            try (InputStream stream = file.getInputStream()) {
                Files.copy(stream, destination);
            }
            return fileName;
        } catch (IOException e) {
            throw new UncheckedIOException("Không thể lưu ảnh", e);
        }
    }

    public void delete(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return;
        }
        // Only UUID filenames created by this service can be deleted.
        if (!fileName.matches("[0-9a-fA-F-]{36}\\.(jpg|png|webp)")) {
            return;
        }
        try {
            Files.deleteIfExists(uploadDir.resolve(fileName));
        } catch (IOException e) {
            throw new UncheckedIOException("Không thể xóa ảnh", e);
        }
    }

    private String detectExtension(byte[] header) {
        if (header.length >= 3 && (header[0] & 0xff) == 0xff && (header[1] & 0xff) == 0xd8 && (header[2] & 0xff) == 0xff) {
            return ".jpg";
        }
        if (header.length >= 8 && (header[0] & 0xff) == 0x89 && header[1] == 'P' && header[2] == 'N' && header[3] == 'G'
                && (header[4] & 0xff) == 0x0d && (header[5] & 0xff) == 0x0a && (header[6] & 0xff) == 0x1a && (header[7] & 0xff) == 0x0a) {
            return ".png";
        }
        if (header.length >= 12 && header[0] == 'R' && header[1] == 'I' && header[2] == 'F' && header[3] == 'F'
                && header[8] == 'W' && header[9] == 'E' && header[10] == 'B' && header[11] == 'P') {
            return ".webp";
        }
        return null;
    }
}
