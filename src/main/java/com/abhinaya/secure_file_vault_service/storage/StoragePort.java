package com.abhinaya.secure_file_vault_service.storage;

import java.io.InputStream;
import java.nio.file.Path;

public interface StoragePort {
    Path save(String storedFilename, InputStream data) throws Exception;
    Path resolve(String storedFilename);
    void delete(String storedFilename) throws Exception;
}
