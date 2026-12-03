package com.example.demo.importer;

import com.example.demo.entity.CatalogImportFile;
import com.example.demo.repository.CatalogImportFileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ImportRecordService {
    private final CatalogImportFileRepository repository;

    @Transactional
    public CatalogImportFile prepare(String hash, String filename, String storagePath, boolean force) {
        CatalogImportFile record = repository.findBySha256(hash).orElse(null);
        if (record != null && !force) {
            throw new DuplicateImportFileException("This CSV file was already imported; pass force=true to run it again");
        }
        if (record == null) {
            record = new CatalogImportFile();
            record.setSha256(hash);
        }
        record.setOriginalFilename(filename);
        record.setStoragePath(storagePath);
        record.setStatus("QUEUED");
        record.setLastJobExecutionId(null);
        return repository.saveAndFlush(record);
    }

    @Transactional
    public void attachExecution(long recordId, long executionId) {
        repository.findById(recordId).ifPresent(record -> {
            record.setLastJobExecutionId(executionId);
            if ("QUEUED".equals(record.getStatus())) record.setStatus("RUNNING");
        });
    }

    @Transactional
    public void finish(long recordId, long executionId, String status) {
        repository.findById(recordId).ifPresent(record -> {
            record.setLastJobExecutionId(executionId);
            record.setStatus(status);
            repository.save(record);
        });
    }

    @Transactional
    public void markFailed(long recordId) {
        repository.findById(recordId).ifPresent(record -> {
            record.setStatus("FAILED");
            repository.save(record);
        });
    }
}
