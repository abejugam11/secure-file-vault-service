package com.abhinaya.secure_file_vault_service.repo;

import com.abhinaya.secure_file_vault_service.model.FileAsset;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FileAssetRepository extends JpaRepository<FileAsset, String> {}
