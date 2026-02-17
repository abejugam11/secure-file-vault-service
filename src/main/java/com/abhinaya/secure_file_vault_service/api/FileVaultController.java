package com.abhinaya.secure_file_vault_service.api;

import com.abhinaya.secure_file_vault_service.model.FileAsset;
import com.abhinaya.secure_file_vault_service.service.FileVaultService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
public class FileVaultController {

    private final FileVaultService service;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public FileAsset upload(@RequestPart("file") MultipartFile file) throws Exception {
        return service.upload(file);
    }

    @GetMapping
    public List<FileAsset> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resource> download(@PathVariable String id) throws Exception {
        FileAsset asset = service.get(id);
        Path filePath = service.downloadPath(id);

        Resource resource = new FileSystemResource(filePath.toFile());

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(asset.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + asset.getOriginalFilename() + "\"")
                .body(resource);
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable String id) throws Exception {
        service.delete(id);
        return Map.of("deleted", true, "id", id);
    }
}
