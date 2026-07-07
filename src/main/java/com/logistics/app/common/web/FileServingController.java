package com.logistics.app.common.web;

import com.logistics.app.common.storage.FileStorageProperties;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.util.UriUtils;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.MalformedURLException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Serves uploaded files (driver photos, document scans, receipts) that live outside the
 * webroot. All access requires authentication (see SecurityConfig); the requested path is
 * normalized and verified to stay within the configured upload directory before any read.
 */
@RestController
@RequiredArgsConstructor
public class FileServingController {

    private final FileStorageProperties properties;

    @GetMapping("/files/**")
    public ResponseEntity<Resource> serve(HttpServletRequest request) throws MalformedURLException {
        String fullPath = (String) request.getAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE);
        String relative = UriUtils.decode(fullPath.substring("/files/".length()), StandardCharsets.UTF_8);

        Path baseDir = Path.of(properties.getBaseDir()).normalize().toAbsolutePath();
        Path target = baseDir.resolve(relative).normalize();

        if (!target.startsWith(baseDir)) {
            return ResponseEntity.badRequest().build();
        }
        if (!Files.exists(target)) {
            return ResponseEntity.notFound().build();
        }

        try {
            Resource resource = new UrlResource(target.toUri());
            String contentType = Files.probeContentType(target);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_TYPE, contentType != null ? contentType : "application/octet-stream")
                    .body(resource);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
