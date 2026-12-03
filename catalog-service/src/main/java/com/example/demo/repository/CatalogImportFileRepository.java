package com.example.demo.repository;

import com.example.demo.entity.CatalogImportFile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CatalogImportFileRepository extends JpaRepository<CatalogImportFile, Long> {
    Optional<CatalogImportFile> findBySha256(String sha256);
}
