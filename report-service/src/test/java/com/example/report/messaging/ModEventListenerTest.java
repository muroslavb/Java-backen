package com.example.report.messaging;

import com.example.common.event.ModCreatedEvent;
import com.example.common.event.ModDeletedEvent;
import com.example.common.event.ReportRequestedEvent;
import com.example.report.service.ModEventHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class ModEventListenerTest {

    @Mock
    private ModEventHandler handler;

    private ModEventListener listener;

    @BeforeEach
    void setUp() {
        listener = new ModEventListener(JsonMapper.builder().build(), handler);
    }

    private Message message(String routingKey, String json) {
        MessageProperties properties = new MessageProperties();
        properties.setReceivedRoutingKey(routingKey);
        return new Message(json.getBytes(StandardCharsets.UTF_8), properties);
    }

    @Test
    void modCreated_isDeserializedAndPassedToHandler() {
        listener.onMessage(message("mod.created",
                "{\"eventId\":\"evt-1\",\"modId\":1,\"gameId\":2,\"modName\":\"Test mod\",\"version\":\"1.0\","
                        + "\"authorUsername\":\"author1\",\"occurredAt\":\"2026-11-09T10:00:00Z\"}"));

        ArgumentCaptor<ModCreatedEvent> captor = ArgumentCaptor.forClass(ModCreatedEvent.class);
        verify(handler).handle(captor.capture());
        assertEquals("evt-1", captor.getValue().eventId());
        assertEquals(1L, captor.getValue().modId());
        assertEquals("Test mod", captor.getValue().modName());
        assertEquals("author1", captor.getValue().authorUsername());
    }

    @Test
    void modDeleted_isDeserializedAndPassedToHandler() {
        listener.onMessage(message("mod.deleted",
                "{\"eventId\":\"evt-2\",\"modId\":5,\"occurredAt\":\"2026-11-09T10:00:00Z\"}"));

        ArgumentCaptor<ModDeletedEvent> captor = ArgumentCaptor.forClass(ModDeletedEvent.class);
        verify(handler).handle(captor.capture());
        assertEquals(5L, captor.getValue().modId());
    }

    @Test
    void reportRequested_isDeserializedAndPassedToHandler() {
        listener.onMessage(message("mod.report.requested",
                "{\"eventId\":\"evt-3\",\"modId\":9,\"modName\":\"Some mod\",\"requestedBy\":\"author1\","
                        + "\"occurredAt\":\"2026-11-09T10:00:00Z\"}"));

        ArgumentCaptor<ReportRequestedEvent> captor = ArgumentCaptor.forClass(ReportRequestedEvent.class);
        verify(handler).handle(captor.capture());
        assertEquals(9L, captor.getValue().modId());
        assertEquals("author1", captor.getValue().requestedBy());
    }

    @Test
    void unknownRoutingKey_isRejectedWithoutRequeue() {
        assertThrows(AmqpRejectAndDontRequeueException.class,
                () -> listener.onMessage(message("mod.unknown", "{}")));

        verifyNoInteractions(handler);
    }

    @Test
    void malformedPayload_failsSoBrokerCanRouteItToDeadLetterQueue() {
        assertThrows(RuntimeException.class,
                () -> listener.onMessage(message("mod.created", "not a json")));

        verifyNoInteractions(handler);
    }
}
