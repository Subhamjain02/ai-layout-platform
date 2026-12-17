package com.ailayout.asset_service.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
@ConditionalOnProperty(name = "asset.storage.provider", havingValue = "filesystem", matchIfMissing = true)
public class FileSystemStorage implements ObjectStorage {
    private final Path root;

    public FileSystemStorage(@Value("${asset.storage.path}") String storagePath) throws IOException {
        this.root = Path.of(storagePath).toAbsolutePath().normalize();
        Files.createDirectories(root);
    }

    public void store(String objectKey, MultipartFile file) throws IOException {
        Path destination = resolve(objectKey);
        Files.createDirectories(destination.getParent());
        file.transferTo(destination);
    }

    public Resource load(String objectKey) throws IOException {
        return new UrlResource(resolve(objectKey).toUri());
    }

    public void delete(String objectKey) throws IOException {
        Files.deleteIfExists(resolve(objectKey));
    }

    private Path resolve(String objectKey) {
        Path destination = root.resolve(objectKey).normalize();
        if (!destination.startsWith(root)) {
            throw new IllegalArgumentException("Invalid object key");
        }
        return destination;
    }
}
