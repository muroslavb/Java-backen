package com.example.demo.messaging;

import com.example.common.dto.ModificationDto;
import com.example.demo.entity.Modification;
import com.example.demo.mapper.ModificationMapper;
import com.example.demo.repository.ModificationRepository;
import com.example.demo.service.ModificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringJUnitConfig(ModEventTransactionTest.Config.class)
class ModEventTransactionTest {

    private static final List<String> CALLS = new CopyOnWriteArrayList<>();

    @Configuration
    @EnableTransactionManagement
    static class Config {

        @Bean
        ModificationRepository modificationRepository() {
            return mock(ModificationRepository.class);
        }

        @Bean
        ModificationMapper modificationMapper() {
            return mock(ModificationMapper.class);
        }

        @Bean
        ModEventPublisher modEventPublisher() {
            return mock(ModEventPublisher.class);
        }

        @Bean
        ModEventRelay modEventRelay(ModEventPublisher publisher) {
            return new ModEventRelay(publisher);
        }

        @Bean
        PlatformTransactionManager transactionManager() {
            return new RecordingTransactionManager();
        }

        @Bean
        ModificationService modificationService(ModificationRepository repository,
                                                ModificationMapper mapper,
                                                ApplicationEventPublisher eventPublisher) {
            return new ModificationService(repository, mapper, eventPublisher);
        }
    }

    static class RecordingTransactionManager extends AbstractPlatformTransactionManager {

        @Override
        protected Object doGetTransaction() {
            return new Object();
        }

        @Override
        protected void doBegin(Object transaction, TransactionDefinition definition) {
        }

        @Override
        protected void doCommit(DefaultTransactionStatus status) {
            CALLS.add("commit");
        }

        @Override
        protected void doRollback(DefaultTransactionStatus status) {
            CALLS.add("rollback");
        }
    }

    @Autowired
    private ModificationService service;

    @Autowired
    private ModificationRepository repository;

    @Autowired
    private ModificationMapper mapper;

    @Autowired
    private ModEventPublisher publisher;

    @BeforeEach
    void setUp() {
        reset(repository, mapper, publisher);
        CALLS.clear();
        doAnswer(invocation -> {
            CALLS.add("publish:" + invocation.getArgument(0));
            return null;
        }).when(publisher).publish(anyString(), anyString(), any());
    }

    @Test
    void successfulCreate_publishesEventOnlyAfterCommit() {
        ModificationDto input = new ModificationDto();
        ModificationDto created = new ModificationDto();
        created.setId(1L);
        created.setName("Test mod");
        Modification entity = new Modification();
        when(mapper.toEntity(input)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(created);

        service.createMod(input);

        assertEquals(List.of("commit", "publish:mod.created"), CALLS);
    }

    @Test
    void failedCreate_rollsBackAndPublishesNothing() {
        ModificationDto input = new ModificationDto();
        Modification entity = new Modification();
        when(mapper.toEntity(input)).thenReturn(entity);
        when(repository.save(entity)).thenThrow(new IllegalStateException("db down"));

        assertThrows(IllegalStateException.class, () -> service.createMod(input));

        assertEquals(List.of("rollback"), CALLS);
        verify(publisher, never()).publish(anyString(), anyString(), any());
    }

    @Test
    void successfulDelete_publishesEventOnlyAfterCommit() {
        when(repository.existsById(4L)).thenReturn(true);

        service.deleteMod(4L);

        assertEquals(List.of("commit", "publish:mod.deleted"), CALLS);
    }

    @Test
    void failedDelete_publishesNothing() {
        when(repository.existsById(4L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> service.deleteMod(4L));

        assertEquals(List.of("rollback"), CALLS);
        verify(publisher, never()).publish(anyString(), anyString(), any());
    }

    @Test
    void reportRequest_publishesEventOnlyAfterCommit() {
        Modification mod = new Modification();
        mod.setId(2L);
        mod.setName("Some mod");
        when(repository.findById(2L)).thenReturn(Optional.of(mod));

        service.requestReport(2L, "author1");

        assertEquals(List.of("commit", "publish:mod.report.requested"), CALLS);
    }

    @Test
    void reportRequestForMissingMod_publishesNothing() {
        when(repository.findById(8L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.requestReport(8L, "author1"));

        assertEquals(List.of("rollback"), CALLS);
        verify(publisher, never()).publish(anyString(), anyString(), any());
    }
}
