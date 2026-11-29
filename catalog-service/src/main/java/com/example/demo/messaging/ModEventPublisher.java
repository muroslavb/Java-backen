package com.example.demo.messaging;

import com.example.demo.config.MessagingConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class ModEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final JsonMapper jsonMapper;

    public void publish(String routingKey, String eventId, Object event) {
        try {
            String payload = jsonMapper.writeValueAsString(event);
            rabbitTemplate.convertAndSend(MessagingConfig.EXCHANGE, routingKey, payload, message -> {
                message.getMessageProperties().setMessageId(eventId);
                message.getMessageProperties().setContentType(MessageProperties.CONTENT_TYPE_JSON);
                return message;
            });
            log.info("Подію {} ({}) опубліковано", routingKey, eventId);
        } catch (RuntimeException ex) {
            log.error("Не вдалося опублікувати подію {} ({}): {}", routingKey, eventId, ex.toString());
        }
    }
}
