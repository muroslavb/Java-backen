package com.example.demo.importer;

import com.example.demo.entity.CatalogImportFile;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
public class CatalogImportCoordinator {
    private final ImportRecordService records;
    private final JobLauncher jobLauncher;
    private final Job importJob;
    @Value("${app.import.storage-dir:./data/imports}") private String storageDirectory;

    public CatalogImportCoordinator(ImportRecordService records,
                                    @Qualifier("catalogImportJobLauncher") JobLauncher jobLauncher,
                                    @Qualifier("catalogModificationImportJob") Job importJob) {
        this.records = records;
        this.jobLauncher = jobLauncher;
        this.importJob = importJob;
    }

    public LaunchResult launch(MultipartFile upload, boolean force, String requestedBy) {
        if (upload == null || upload.isEmpty()) throw new ResponseStatusException(BAD_REQUEST, "CSV file is empty");
        String filename = validateFilename(upload.getOriginalFilename());
        StoredUpload stored = store(upload);
        CatalogImportFile record;
        try {
            record = records.prepare(stored.sha256(), filename, stored.path().toString(), force);
        } catch (RuntimeException exception) {
            deleteQuietly(stored.path());
            throw exception;
        }

        try {
            JobParameters parameters = new JobParametersBuilder()
                    .addString("filePath", stored.path().toString(), false)
                    .addString("fileHash", stored.sha256(), true)
                    .addLong("importRecordId", record.getId(), false)
                    .addString("requestedBy", requestedBy, false)
                    .addLong("requestTime", System.currentTimeMillis(), true)
                    .toJobParameters();
            JobExecution execution = jobLauncher.run(importJob, parameters);
            records.attachExecution(record.getId(), execution.getId());
            return new LaunchResult(execution.getId(), execution.getStatus().name());
        } catch (Exception exception) {
            records.markFailed(record.getId());
            throw new IllegalStateException("Could not start the CSV import job", exception);
        }
    }

    private String validateFilename(String submitted) {
        if (!StringUtils.hasText(submitted) || submitted.length() > 255
                || submitted.contains("/") || submitted.contains("\\") || submitted.contains("..")) {
            throw new ResponseStatusException(BAD_REQUEST, "Invalid CSV filename");
        }
        try {
            Path parsed = Path.of(submitted);
            if (parsed.isAbsolute() || parsed.getNameCount() != 1 || !submitted.toLowerCase().endsWith(".csv")) {
                throw new ResponseStatusException(BAD_REQUEST, "Only a plain .csv filename is accepted");
            }
        } catch (InvalidPathException exception) {
            throw new ResponseStatusException(BAD_REQUEST, "Invalid CSV filename");
        }
        return submitted;
    }

    private StoredUpload store(MultipartFile upload) {
        Path directory = Path.of(storageDirectory).toAbsolutePath().normalize();
        Path target = directory.resolve(UUID.randomUUID() + ".csv").normalize();
        if (!target.startsWith(directory)) throw new ResponseStatusException(BAD_REQUEST, "Invalid upload destination");
        try {
            Files.createDirectories(directory);
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            try (InputStream input = new DigestInputStream(upload.getInputStream(), digest)) {
                Files.copy(input, target);
            }
            return new StoredUpload(target, HexFormat.of().formatHex(digest.digest()));
        } catch (IOException | NoSuchAlgorithmException exception) {
            deleteQuietly(target);
            throw new IllegalStateException("Could not store uploaded CSV", exception);
        }
    }

    private static void deleteQuietly(Path path) {
        try { Files.deleteIfExists(path); }
        catch (IOException ignored) { }
    }

    public record LaunchResult(Long executionId, String status) { }
    private record StoredUpload(Path path, String sha256) { }
}
