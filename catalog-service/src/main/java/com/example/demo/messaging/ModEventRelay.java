package com.example.demo.messaging;

import com.example.common.event.ModCreatedEvent;
import com.example.common.event.ModDeletedEvent;
import com.example.common.event.ReportRequestedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class ModEventRelay {

    public static final String MOD_CREATED = "mod.created";
    public static final String MOD_DELETED = "mod.deleted";
    public static final String REPORT_REQUESTED = "mod.report.requested";

    private final ModEventPublisher publisher;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onModCreated(ModCreatedEvent event) {
        publisher.publish(MOD_CREATED, event.eventId(), event);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onModDeleted(ModDeletedEvent event) {
        publisher.publish(MOD_DELETED, event.eventId(), event);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onReportRequested(ReportRequestedEvent event) {
        publisher.publish(REPORT_REQUESTED, event.eventId(), event);
    }
}
