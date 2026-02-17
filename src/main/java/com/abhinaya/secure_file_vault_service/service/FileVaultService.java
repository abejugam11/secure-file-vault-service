package com.abhinaya.secure_file_vault_service.service;

import com.abhinaya.secure_file_vault_service.model.FileAsset;
import java.security.DigestInputStream;
import com.abhinaya.secure_file_vault_service.repo.FileAssetRepository;
import com.abhinaya.secure_file_vault_service.storage.StoragePort;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileVaultService {

    private final FileAssetRepository repo;
    private final StoragePort storage;

    public FileAsset upload(MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is required");
        }

        String original = safeName(file.getOriginalFilename());
        String contentType = file.getContentType() != null ? file.getContentType() : MediaType.APPLICATION_OCTET_STREAM_VALUE;

        // store using a random filename to avoid collisions + hide original name
        String stored = UUID.randomUUID() + ".bin";

        // compute sha256 while streaming to disk
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        try (InputStream in = new BufferedInputStream(file.getInputStream());
             DigestInputStream din = new DigestInputStream(in, sha)) {
            storage.save(stored, din);
        }

        String sha256 = HexFormat.of().formatHex(sha.digest());

        FileAsset asset = FileAsset.builder()
                .originalFilename(original)
                .storedFilename(stored)
                .contentType(contentType)
                .sizeBytes(file.getSize())
                .sha256(sha256)
                .createdAt(Instant.now())
                .build();

        return repo.save(asset);
    }

    public List<FileAsset> list() {
        return repo.findAll();
    }

    public FileAsset get(String id) {
        return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("File not found: " + id));
    }

    public Path downloadPath(String id) throws Exception {
        FileAsset asset = get(id);
        Path p = storage.resolve(asset.getStoredFilename());
        if (!Files.exists(p)) {
            throw new FileNotFoundException("Stored file missing for id=" + id);
        }
        return p;
    }

    public void delete(String id) throws Exception {
        FileAsset asset = get(id);
        storage.delete(asset.getStoredFilename());
        repo.deleteById(id);
    }

    private String safeName(String name) {
        if (name == null || name.isBlank()) return "file";
        // remove path separators if any
        return name.replace("\\", "_").replace("/", "_").trim();
    }
}
