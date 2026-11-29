package com.example.demo.service;

import com.example.common.event.ModCreatedEvent;
import com.example.common.event.ModDeletedEvent;
import com.example.common.event.ReportRequestedEvent;
import com.example.common.dto.ModificationDto;
import com.example.demo.entity.Modification;
import com.example.demo.mapper.ModificationMapper;
import com.example.demo.repository.ModificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModificationServiceTest {

    @Mock
    private ModificationRepository repository;

    @Mock
    private ModificationMapper mapper;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private ModificationService modificationService;

    // --- Тестування методу getAllMods() ---

    @Test
    void getAllMods_modsExist_returnsListOfDtos() {
        // Arrange (Given)
        Modification mod = new Modification();
        mod.setId(1L);
        ModificationDto dto = new ModificationDto();
        dto.setId(1L);

        when(repository.findAll()).thenReturn(List.of(mod));
        when(mapper.toDto(mod)).thenReturn(dto);

        // Act (When)
        List<ModificationDto> result = modificationService.getAllMods();

        // Assert (Then)
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
        verify(repository, times(1)).findAll();
    }

    // --- Тестування методу getModById() ---

    // AC 1: Очікувані вхідні дані, реальні твердження
    @Test
    void getModById_existingId_returnsDto() {
        // Arrange
        Long id = 1L;
        Modification mod = new Modification();
        mod.setId(id);
        ModificationDto dto = new ModificationDto();
        dto.setId(id);

        when(repository.findById(id)).thenReturn(Optional.of(mod));
        when(mapper.toDto(mod)).thenReturn(dto);

        // Act
        ModificationDto result = modificationService.getModById(id);

        // Assert
        assertNotNull(result);
        assertEquals(id, result.getId());
    }

    // AC 2: Обробка невалідних даних / винятків
    @Test
    void getModById_nonExistingId_throwsException() {
        // Arrange
        Long id = 999L;
        when(repository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            modificationService.getModById(id);
        });

        assertEquals("Mod not found", exception.getMessage());
        verify(repository, times(1)).findById(id);
    }

    // --- Тестування методу createMod() ---

    // AC 7: Перевірка факту виклику та параметрів через ArgumentCaptor
    @Test
    void createMod_validDto_savesAndReturnsDto() {
        // Arrange
        ModificationDto inputDto = new ModificationDto();
        inputDto.setName("New Mod");

        Modification modToSave = new Modification();
        modToSave.setName("New Mod");

        Modification savedMod = new Modification();
        savedMod.setId(1L);
        savedMod.setName("New Mod");

        ModificationDto outputDto = new ModificationDto();
        outputDto.setId(1L);
        outputDto.setName("New Mod");

        when(mapper.toEntity(inputDto)).thenReturn(modToSave);
        when(repository.save(modToSave)).thenReturn(savedMod);
        when(mapper.toDto(savedMod)).thenReturn(outputDto);

        // Act
        ModificationDto result = modificationService.createMod(inputDto);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());

        // AC 7: Захоплюємо аргумент, щоб перевірити, що саме пішло в БД
        ArgumentCaptor<Modification> captor = ArgumentCaptor.forClass(Modification.class);
        verify(repository).save(captor.capture());
        assertEquals("New Mod", captor.getValue().getName());
    }

    // --- Тестування методу deleteMod() ---

    @Test
    void deleteMod_existingId_callsRepositoryDelete() {
        // Arrange
        Long id = 1L;
        when(repository.existsById(id)).thenReturn(true);

        // Act
        modificationService.deleteMod(id);

        // Assert (AC 7: перевіряємо факт виклику побічного ефекту)
        verify(repository, times(1)).deleteById(id);
    }

    @Test
    void createMod_validDto_publishesModCreatedEvent() {
        ModificationDto inputDto = new ModificationDto();
        Modification entity = new Modification();
        Modification saved = new Modification();
        ModificationDto outputDto = new ModificationDto();
        outputDto.setId(1L);
        outputDto.setName("New Mod");

        when(mapper.toEntity(inputDto)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.toDto(saved)).thenReturn(outputDto);

        modificationService.createMod(inputDto);

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(eventPublisher, times(1)).publishEvent(captor.capture());
        ModCreatedEvent event = assertInstanceOf(ModCreatedEvent.class, captor.getValue());
        assertEquals(1L, event.modId());
        assertEquals("New Mod", event.modName());
        assertNotNull(event.eventId());
    }

    @Test
    void createMod_saveFails_publishesNoEvent() {
        ModificationDto inputDto = new ModificationDto();
        Modification entity = new Modification();

        when(mapper.toEntity(inputDto)).thenReturn(entity);
        when(repository.save(entity)).thenThrow(new IllegalStateException("db down"));

        assertThrows(IllegalStateException.class, () -> modificationService.createMod(inputDto));

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void deleteMod_existing_publishesModDeletedEvent() {
        when(repository.existsById(7L)).thenReturn(true);

        modificationService.deleteMod(7L);

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(eventPublisher).publishEvent(captor.capture());
        ModDeletedEvent event = assertInstanceOf(ModDeletedEvent.class, captor.getValue());
        assertEquals(7L, event.modId());
    }

    @Test
    void deleteMod_missing_throwsAndPublishesNoEvent() {
        when(repository.existsById(5L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> modificationService.deleteMod(5L));

        verify(repository, never()).deleteById(any());
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void requestReport_existing_publishesReportRequestedEvent() {
        Modification mod = new Modification();
        mod.setId(3L);
        mod.setName("Some Mod");
        when(repository.findById(3L)).thenReturn(Optional.of(mod));

        modificationService.requestReport(3L, "author1");

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(eventPublisher).publishEvent(captor.capture());
        ReportRequestedEvent event = assertInstanceOf(ReportRequestedEvent.class, captor.getValue());
        assertEquals(3L, event.modId());
        assertEquals("Some Mod", event.modName());
        assertEquals("author1", event.requestedBy());
    }

    @Test
    void requestReport_missingMod_throwsAndPublishesNoEvent() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> modificationService.requestReport(9L, "author1"));

        verifyNoInteractions(eventPublisher);
    }
}
