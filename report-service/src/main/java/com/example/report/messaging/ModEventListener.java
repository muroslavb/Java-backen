package com.example.report.messaging;

import com.example.common.event.ModCreatedEvent;
import com.example.common.event.ModDeletedEvent;
import com.example.common.event.ReportRequestedEvent;
import com.example.report.config.MessagingConfig;
import com.example.report.service.ModEventHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class ModEventListener {

    private final JsonMapper jsonMapper;
    private final ModEventHandler handler;

    @RabbitListener(queues = MessagingConfig.REPORT_QUEUE)
    public void onMessage(Message message) {
        String routingKey = message.getMessageProperties().getReceivedRoutingKey();
        String body = new String(message.getBody(), StandardCharsets.UTF_8);

        switch (routingKey) {
            case "mod.created" -> handler.handle(jsonMapper.readValue(body, ModCreatedEvent.class));
            case "mod.deleted" -> handler.handle(jsonMapper.readValue(body, ModDeletedEvent.class));
            case "mod.report.requested" -> handler.handle(jsonMapper.readValue(body, ReportRequestedEvent.class));
            default -> throw new AmqpRejectAndDontRequeueException("Невідомий тип події: " + routingKey);
        }
    }
}
