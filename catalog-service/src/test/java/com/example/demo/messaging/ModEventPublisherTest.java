package com.example.demo.messaging;

import com.example.common.event.ModCreatedEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.AmqpConnectException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ModEventPublisherTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    private ModEventPublisher publisher;
    private ModCreatedEvent event;

    @BeforeEach
    void setUp() {
        publisher = new ModEventPublisher(rabbitTemplate, JsonMapper.builder().build());
        event = new ModCreatedEvent("evt-1", 1L, 2L, "Test mod", "1.0", "author1",
                Instant.parse("2026-11-09T10:00:00Z"));
    }

    @Test
    void publish_sendsJsonToExchangeWithRoutingKeyAndMessageId() throws Exception {
        publisher.publish("mod.created", "evt-1", event);

        ArgumentCaptor<Object> payload = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<MessagePostProcessor> postProcessor = ArgumentCaptor.forClass(MessagePostProcessor.class);
        verify(rabbitTemplate).convertAndSend(eq("mod.events"), eq("mod.created"), payload.capture(), postProcessor.capture());

        String json = (String) payload.getValue();
        assertTrue(json.contains("\"eventId\":\"evt-1\""));
        assertTrue(json.contains("\"modName\":\"Test mod\""));

        Message message = postProcessor.getValue().postProcessMessage(new Message(new byte[0], new MessageProperties()));
        assertEquals("evt-1", message.getMessageProperties().getMessageId());
        assertEquals(MessageProperties.CONTENT_TYPE_JSON, message.getMessageProperties().getContentType());
    }

    @Test
    void publish_brokerUnavailable_doesNotBreakCaller() {
        doThrow(new AmqpConnectException(new RuntimeException("connection refused")))
                .when(rabbitTemplate)
                .convertAndSend(anyString(), anyString(), any(Object.class), any(MessagePostProcessor.class));

        assertDoesNotThrow(() -> publisher.publish("mod.created", "evt-1", event));
    }
}
