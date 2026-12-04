package com.ducami.common.rabbitmq.publisher;

import com.ducami.contracts.event.EventSchema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

public class RabbitEventListener {

    private static final Logger log = LoggerFactory.getLogger(RabbitEventListener.class);

    private final RabbitEventPublisher publisher;

    public RabbitEventListener(RabbitEventPublisher publisher) {
        this.publisher = publisher;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publishAfterCommit(EventSchema event) {
        try {
            publisher.publish(event);
        } catch (AmqpException error) {
            log.error("Could not publish {}", event.eventType(), error);
        }
    }
}
