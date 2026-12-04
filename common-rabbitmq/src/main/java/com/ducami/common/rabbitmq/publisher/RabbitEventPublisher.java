package com.ducami.common.rabbitmq.publisher;

import com.ducami.contracts.event.EventEnvelope;
import com.ducami.contracts.event.EventSchema;
import java.time.Clock;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

public class RabbitEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final Clock clock;

    public RabbitEventPublisher(RabbitTemplate rabbitTemplate, String exchange, Clock clock) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.clock = clock;
    }

    public void publish(EventSchema event) {
        var envelope = EventEnvelope.of(event, clock.instant());
        rabbitTemplate.convertAndSend(exchange, envelope.eventType(), envelope);
    }
}
