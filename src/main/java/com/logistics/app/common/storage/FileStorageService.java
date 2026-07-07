package com.logistics.app.common.storage;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

/**
 * Stores uploaded files (receipts, PODs, driver photos, document scans) on disk
 * outside the webroot, as required by the non-functional spec. Files are addressed
 * by an opaque generated name; the caller-supplied name is never trusted for paths.
 */
@Service
@RequiredArgsConstructor
public class FileStorageService {

    private static final long MAX_FILE_SIZE_BYTES = 10L * 1024 * 1024;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "pdf");

    private final FileStorageProperties properties;

    public String store(MultipartFile file, String subDir) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("No file provided");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("File exceeds maximum allowed size of 10MB");
        }

        String originalName = StringUtils.cleanPath(file.getOriginalFilename() == null ? "" : file.getOriginalFilename());
        String extension = getExtension(originalName);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("Unsupported file type: ." + extension);
        }

        try {
            Path targetDir = Paths.get(properties.getBaseDir(), subDir).normalize().toAbsolutePath();
            Files.createDirectories(targetDir);

            String storedName = UUID.randomUUID() + "." + extension;
            Path targetPath = targetDir.resolve(storedName);

            try (var in = file.getInputStream()) {
                Files.copy(in, targetPath, StandardCopyOption.REPLACE_EXISTING);
            }

            return subDir + "/" + storedName;
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to store file", e);
        }
    }

    private String getExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            throw new IllegalArgumentException("File has no extension: " + filename);
        }
        return filename.substring(dot + 1).toLowerCase();
    }
}
