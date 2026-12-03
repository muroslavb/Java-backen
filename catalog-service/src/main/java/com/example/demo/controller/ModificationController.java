package com.example.demo.controller;

import com.example.demo.annotation.CreateApiEndpoint;
import com.example.demo.annotation.CurrentAuthor;
import com.example.common.dto.ModificationDto;
import com.example.demo.service.ModificationService;
import com.example.demo.service.IdempotentModificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mods")
@RequiredArgsConstructor
public class ModificationController {

    private final ModificationService service;
    private final IdempotentModificationService idempotentService;

    @GetMapping
    public List<ModificationDto> getAll() {
        return service.getAllMods();
    }

    @GetMapping("/{id}")
    public ModificationDto getById(@PathVariable Long id) {
        return service.getModById(id);
    }

    @GetMapping("/{id}/export")
    public ModificationDto export(@PathVariable Long id) {
        return service.getModForExport(id);
    }

    @PostMapping("/{id}/report-requests")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void requestReport(@PathVariable Long id, @CurrentAuthor String author) {
        service.requestReport(id, author);
    }

    @CreateApiEndpoint
    @PreAuthorize("hasRole('AUTHOR')")
    public ResponseEntity<ModificationDto> create(
            @RequestBody @Valid ModificationDto dto,
            @RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey,
            @CurrentAuthor String author) {

        dto.setAuthorUsername(author);
        if (idempotencyKey == null) return ResponseEntity.status(HttpStatus.CREATED).body(service.createMod(dto));
        if (idempotencyKey.isBlank() || idempotencyKey.length() > 200) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Idempotency-Key must contain 1 to 200 characters");
        }
        var result = idempotentService.create(author, idempotencyKey, dto);
        return ResponseEntity.status(result.status())
                .header("Idempotency-Replayed", Boolean.toString(result.replayed()))
                .body(result.body());
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.deleteMod(id);
    }
}
