package com.example.demo.service;

import com.example.demo.annotation.MaskAuthor;
import com.example.demo.annotation.RateLimited;
import com.example.demo.annotation.RetryOnFailure;
import com.example.common.dto.ModificationDto;
import com.example.demo.client.ReportServiceClient;
import com.example.demo.entity.Modification;
import com.example.demo.mapper.ModificationMapper;
import com.example.demo.repository.ModificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ModificationService {

    private final ModificationRepository repository;
    private final ModificationMapper mapper;
    private final ReportServiceClient reportClient;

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
        notifyCreated(created);
        return created;
    }

    private void notifyCreated(ModificationDto created) {
        try {
            reportClient.notifyModCreated(created);
        } catch (RestClientException ex) {
            log.warn("Сповіщення про створення моду {} не надіслано: {}", created.getId(), ex.getMessage());
        }
    }

    public ModificationDto getModForExport(Long id) {
        return this.getModById(id);
    }

    @Transactional
    public void deleteMod(Long id) {

        repository.deleteById(id);
    }
}