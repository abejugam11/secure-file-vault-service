package com.abhinaya.secure_file_vault_service.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.file.*;

@Component
public class LocalStorage implements StoragePort {

    private final Path baseDir;

    public LocalStorage(@Value("${app.storage.base-dir}") String baseDir) throws Exception {
        this.baseDir = Paths.get(baseDir).toAbsolutePath().normalize();
        Files.createDirectories(this.baseDir);
    }

    @Override
    public Path save(String storedFilename, InputStream data) throws Exception {
        Path target = baseDir.resolve(storedFilename).normalize();
        // prevent path traversal
        if (!target.startsWith(baseDir)) {
            throw new IllegalArgumentException("Invalid filename");
        }
        Files.copy(data, target, StandardCopyOption.REPLACE_EXISTING);
        return target;
    }

    @Override
    public Path resolve(String storedFilename) {
        Path target = baseDir.resolve(storedFilename).normalize();
        if (!target.startsWith(baseDir)) {
            throw new IllegalArgumentException("Invalid filename");
        }
        return target;
    }

    @Override
    public void delete(String storedFilename) throws Exception {
        Path target = resolve(storedFilename);
        Files.deleteIfExists(target);
    }
}
