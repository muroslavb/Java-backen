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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ModEventHandler {

    private final ProcessedEventRepository processedEvents;
    private final SentNotificationRepository notifications;
    private final ModReportRecordRepository reports;
    private final NotificationAsyncService notificationService;
    private final ModReportService reportService;

    @Transactional
    public boolean handle(ModCreatedEvent event) {
        if (!markProcessed(event.eventId(), "mod.created")) {
            return false;
        }

        SentNotification notification = new SentNotification();
        notification.setModId(event.modId());
        notification.setRecipient(event.authorUsername());
        notification.setSubject("Мод '" + event.modName() + "' створено");
        notification.setSentAt(LocalDateTime.now());
        notifications.save(notification);

        ModificationDto mod = new ModificationDto();
        mod.setId(event.modId());
        mod.setName(event.modName());
        mod.setAuthorUsername(event.authorUsername());
        try {
            notificationService.sendModCreatedEmail(mod);
        } catch (TaskRejectedException ex) {
            log.warn("Лист про мод {} не поставлено в чергу виконавця: {}", event.modId(), ex.getMessage());
        }
        return true;
    }

    @Transactional
    public boolean handle(ModDeletedEvent event) {
        if (!markProcessed(event.eventId(), "mod.deleted")) {
            return false;
        }
        int removed = reports.deleteByModId(event.modId());
        log.info("Мод {} видалено, прибрано збережених звітів: {}", event.modId(), removed);
        return true;
    }

    @Transactional
    public boolean handle(ReportRequestedEvent event) {
        if (!markProcessed(event.eventId(), "mod.report.requested")) {
            return false;
        }

        ModificationDto mod = new ModificationDto();
        mod.setId(event.modId());
        mod.setName(event.modName());
        ModReportDto report = reportService.buildReport(mod);

        ModReportRecord record = reports.findByModId(event.modId()).orElseGet(ModReportRecord::new);
        record.apply(report);
        record.setCreatedAt(LocalDateTime.now());
        reports.save(record);
        return true;
    }

    private boolean markProcessed(String eventId, String eventType) {
        if (processedEvents.existsById(eventId)) {
            log.info("Подію {} ({}) уже оброблено, пропускаємо", eventType, eventId);
            return false;
        }
        ProcessedEvent processed = new ProcessedEvent();
        processed.setEventId(eventId);
        processed.setEventType(eventType);
        processed.setProcessedAt(LocalDateTime.now());
        processedEvents.save(processed);
        return true;
    }
}
