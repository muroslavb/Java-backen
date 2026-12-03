package com.example.demo.controller;

import com.example.demo.annotation.CurrentAuthor;
import com.example.demo.importer.CatalogImportCoordinator;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.repository.explore.JobExplorer;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/imports")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class CatalogImportController {
    private final CatalogImportCoordinator coordinator;
    private final JobExplorer jobExplorer;

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<ImportLaunchResponse> start(
            @RequestPart("file") MultipartFile file,
            @RequestParam(defaultValue = "false") boolean force,
            @CurrentAuthor String requestedBy) {
        CatalogImportCoordinator.LaunchResult result = coordinator.launch(file, force, requestedBy);
        return ResponseEntity.accepted().body(new ImportLaunchResponse(result.executionId(), result.status()));
    }

    @GetMapping("/{executionId}")
    public ImportStatusResponse status(@PathVariable long executionId) {
        JobExecution execution = jobExplorer.getJobExecution(executionId);
        if (execution == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Import execution not found");
        long read = 0, written = 0, filtered = 0, skipped = 0;
        for (var step : execution.getStepExecutions()) {
            read += step.getReadCount();
            written += step.getWriteCount();
            filtered += step.getFilterCount();
            skipped += step.getSkipCount();
        }
        return new ImportStatusResponse(execution.getId(), execution.getStatus().name(), read, written,
                filtered, skipped, execution.getExitStatus().getExitDescription());
    }

    public record ImportLaunchResponse(Long executionId, String status) { }
    public record ImportStatusResponse(Long executionId, String status, long read, long write,
                                       long filter, long skip, String message) { }
}
