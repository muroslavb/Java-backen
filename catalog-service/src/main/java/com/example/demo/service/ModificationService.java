package com.example.demo.service;

import com.example.common.dto.ModificationDto;
import com.example.common.event.ModCreatedEvent;
import com.example.common.event.ModDeletedEvent;
import com.example.common.event.ReportRequestedEvent;
import com.example.demo.annotation.MaskAuthor;
import com.example.demo.annotation.RateLimited;
import com.example.demo.annotation.RetryOnFailure;
import com.example.demo.entity.Modification;
import com.example.demo.mapper.ModificationMapper;
import com.example.demo.repository.ModificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ModificationService {

    private final ModificationRepository repository;
    private final ModificationMapper mapper;
    private final ApplicationEventPublisher eventPublisher;

    @MaskAuthor
    @RetryOnFailure
    public List<ModificationDto> getAllMods() {
        return repository.findAll().stream()
                .map(mapper::toDto)
                .toList();
    }

    @MaskAuthor
    @RetryOnFailure
    public ModificationDto getModById(Long id) {
        return repository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new RuntimeException("Mod not found"));
    }

    @RateLimited(maxCalls = 5, windowSeconds = 60)
    @Transactional
    public ModificationDto createMod(ModificationDto dto) {
        Modification mod = mapper.toEntity(dto);
        ModificationDto created = mapper.toDto(repository.save(mod));
        eventPublisher.publishEvent(new ModCreatedEvent(
                UUID.randomUUID().toString(),
                created.getId(),
                created.getGameId(),
                created.getName(),
                created.getVersion(),
                created.getAuthorUsername(),
                Instant.now()));
        return created;
    }

    public ModificationDto getModForExport(Long id) {
        return this.getModById(id);
    }

    @Transactional
    public void deleteMod(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Mod not found");
        }
        repository.deleteById(id);
        eventPublisher.publishEvent(new ModDeletedEvent(UUID.randomUUID().toString(), id, Instant.now()));
    }

    @Transactional
    public void requestReport(Long id, String requestedBy) {
        Modification mod = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mod not found"));
        eventPublisher.publishEvent(new ReportRequestedEvent(
                UUID.randomUUID().toString(), mod.getId(), mod.getName(), requestedBy, Instant.now()));
    }
}
