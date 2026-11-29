package com.example.report.service;

import com.example.common.dto.ModReportDto;
import com.example.common.dto.ModificationDto;
import com.example.common.event.ModCreatedEvent;
import com.example.common.event.ModDeletedEvent;
import com.example.common.event.ReportRequestedEvent;
import com.example.report.async.NotificationAsyncService;
import com.example.report.entity.ModReportRecord;
import com.example.report.entity.ProcessedEvent;
import com.example.report.entity.SentNotification;
import com.example.report.repository.ModReportRecordRepository;
import com.example.report.repository.ProcessedEventRepository;
import com.example.report.repository.SentNotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.task.TaskRejectedException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ModEventHandlerTest {

    @Mock
    private ProcessedEventRepository processedEvents;

    @Mock
    private SentNotificationRepository notifications;

    @Mock
    private ModReportRecordRepository reports;

    @Mock
    private NotificationAsyncService notificationService;

    @Mock
    private ModReportService reportService;

    private final Set<String> processedIds = new HashSet<>();
    private final List<SentNotification> notificationStore = new ArrayList<>();
    private final Map<Long, ModReportRecord> reportStore = new HashMap<>();

    private ModEventHandler handler;

    @BeforeEach
    void setUp() {
        lenient().when(processedEvents.existsById(any())).thenAnswer(invocation ->
                processedIds.contains(invocation.<String>getArgument(0)));
        lenient().when(processedEvents.save(any(ProcessedEvent.class))).thenAnswer(invocation -> {
            ProcessedEvent event = invocation.getArgument(0);
            processedIds.add(event.getEventId());
            return event;
        });
        lenient().when(notifications.save(any(SentNotification.class))).thenAnswer(invocation -> {
            SentNotification notification = invocation.getArgument(0);
            notificationStore.add(notification);
            return notification;
        });
        lenient().when(reports.findByModId(any())).thenAnswer(invocation ->
                Optional.ofNullable(reportStore.get(invocation.<Long>getArgument(0))));
        lenient().when(reports.save(any(ModReportRecord.class))).thenAnswer(invocation -> {
            ModReportRecord record = invocation.getArgument(0);
            reportStore.put(record.getModId(), record);
            return record;
        });
        lenient().when(reports.deleteByModId(any())).thenAnswer(invocation ->
                reportStore.remove(invocation.<Long>getArgument(0)) != null ? 1 : 0);
        lenient().when(reportService.buildReport(any(ModificationDto.class))).thenAnswer(invocation -> {
            ModificationDto mod = invocation.getArgument(0);
            return new ModReportDto(mod.getId(), mod.getName(), true, 10, 4.5, 7, false);
        });
        handler = new ModEventHandler(processedEvents, notifications, reports, notificationService, reportService);
    }

    private ModCreatedEvent created(String eventId, long modId) {
        return new ModCreatedEvent(eventId, modId, 1L, "Test mod", "1.0", "author1", Instant.now());
    }

    private ReportRequestedEvent reportRequested(String eventId, long modId) {
        return new ReportRequestedEvent(eventId, modId, "Test mod", "author1", Instant.now());
    }

    @Test
    void modCreated_firstDelivery_storesNotification() {
        boolean processed = handler.handle(created("evt-1", 1L));

        assertTrue(processed);
        assertEquals(1, notificationStore.size());
        assertEquals("author1", notificationStore.get(0).getRecipient());
        verify(notificationService, times(1)).sendModCreatedEmail(any());
    }

    @Test
    void modCreated_sameEventTwice_resultStaysTheSame() {
        boolean first = handler.handle(created("evt-1", 1L));
        List<SentNotification> afterFirst = List.copyOf(notificationStore);
        boolean second = handler.handle(created("evt-1", 1L));

        assertTrue(first);
        assertFalse(second);
        assertEquals(afterFirst, notificationStore);
        assertEquals(1, notificationStore.size());
        verify(notificationService, times(1)).sendModCreatedEmail(any());
    }

    @Test
    void modCreated_differentEvents_bothProcessed() {
        handler.handle(created("evt-1", 1L));
        handler.handle(created("evt-2", 2L));

        assertEquals(2, notificationStore.size());
    }

    @Test
    void modCreated_executorRejectsEmail_notificationIsStillStored() {
        doThrow(new TaskRejectedException("executor is full")).when(notificationService).sendModCreatedEmail(any());

        boolean processed = handler.handle(created("evt-1", 1L));

        assertTrue(processed);
        assertEquals(1, notificationStore.size());
    }

    @Test
    void reportRequested_sameEventTwice_generatesReportOnce() {
        boolean first = handler.handle(reportRequested("evt-1", 3L));
        ModReportRecord afterFirst = reportStore.get(3L);
        boolean second = handler.handle(reportRequested("evt-1", 3L));

        assertTrue(first);
        assertFalse(second);
        assertEquals(1, reportStore.size());
        assertEquals(afterFirst, reportStore.get(3L));
        verify(reportService, times(1)).buildReport(any(ModificationDto.class));
    }

    @Test
    void reportRequested_newEventForSameMod_updatesSingleReport() {
        handler.handle(reportRequested("evt-1", 3L));
        handler.handle(reportRequested("evt-2", 3L));

        assertEquals(1, reportStore.size());
        verify(reportService, times(2)).buildReport(any(ModificationDto.class));
    }

    @Test
    void modDeleted_removesStoredReportAndSecondDeliveryChangesNothing() {
        handler.handle(reportRequested("evt-1", 7L));
        ModDeletedEvent deleted = new ModDeletedEvent("evt-2", 7L, Instant.now());

        boolean first = handler.handle(deleted);
        boolean second = handler.handle(deleted);

        assertTrue(first);
        assertFalse(second);
        assertTrue(reportStore.isEmpty());
        verify(reports, times(1)).deleteByModId(7L);
    }
}
