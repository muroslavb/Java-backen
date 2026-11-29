package com.example.report.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MessagingConfig {

    public static final String EXCHANGE = "mod.events";
    public static final String DEAD_LETTER_EXCHANGE = "mod.events.dlx";
    public static final String REPORT_QUEUE = "report-service.mod-events";
    public static final String REPORT_DEAD_LETTER_QUEUE = "report-service.mod-events.dlq";

    @Bean
    public TopicExchange modEventsExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public DirectExchange modEventsDeadLetterExchange() {
        return new DirectExchange(DEAD_LETTER_EXCHANGE, true, false);
    }

    @Bean
    public Queue reportServiceQueue() {
        return QueueBuilder.durable(REPORT_QUEUE)
                .withArgument("x-dead-letter-exchange", DEAD_LETTER_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", REPORT_DEAD_LETTER_QUEUE)
                .build();
    }

    @Bean
    public Queue reportServiceDeadLetterQueue() {
        return QueueBuilder.durable(REPORT_DEAD_LETTER_QUEUE).build();
    }

    @Bean
    public Binding reportServiceBinding() {
        return BindingBuilder.bind(reportServiceQueue()).to(modEventsExchange()).with("mod.#");
    }

    @Bean
    public Binding reportServiceDeadLetterBinding() {
        return BindingBuilder.bind(reportServiceDeadLetterQueue())
                .to(modEventsDeadLetterExchange())
                .with(REPORT_DEAD_LETTER_QUEUE);
    }
}
